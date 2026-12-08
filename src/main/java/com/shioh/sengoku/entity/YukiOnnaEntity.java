package com.shioh.sengoku.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.shioh.sengoku.Constants;
import com.shioh.sengoku.entity.ai.StalkPlayerGoal;
import com.shioh.sengoku.entity.ai.YukiOnnaChargeAttackGoal;
import com.shioh.sengoku.entity.ai.YukiOnnaPatrolSpawner;
import com.shioh.sengoku.registry.SoundRegistry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class YukiOnnaEntity extends Monster {
   private static final EntityDataAccessor<Boolean> DATA_CREEPY = SynchedEntityData.defineId(YukiOnnaEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_STARED_AT = SynchedEntityData.defineId(YukiOnnaEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<String> DATA_STALKING_TARGET = SynchedEntityData.defineId(
      YukiOnnaEntity.class, EntityDataSerializers.STRING
   );
   private int targetChangeTime;
   private static final int STARE_ATTACK_COOLDOWN = 100;
   private static final int ICE_BREATH_DURATION = 20;
   private static final int ICE_BREATH_COOLDOWN_TICKS = 80;
   private int iceBreathTicks;
   private int iceBreathCooldown;
   private boolean wasAggro = false;
   private int teleportCooldownAfterBreath = 0;

   public YukiOnnaEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level);
      this.xpReward = 10;
      this.moveControl = new FlyingMoveControl(this, 20, true);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new YukiOnnaChargeAttackGoal(this));
      this.goalSelector.addGoal(2, new StalkPlayerGoal(this, 0.25));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.5));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 48.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, (player, serverLevel) -> {
         if (player instanceof Player p) {
            return !p.isCreative() && !p.isSpectator() ? this.distanceToSqr(p) < 64.0 : false;
         } else {
            return false;
         }
      }));
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 70.0)
         .add(Attributes.MOVEMENT_SPEED, 0.36)
         .add(Attributes.ATTACK_DAMAGE, 11.0)
         .add(Attributes.FOLLOW_RANGE, 64.0)
         .add(Attributes.ARMOR, 6.0)
         .add(Attributes.ARMOR_TOUGHNESS, 2.0)
         .add(Attributes.FLYING_SPEED, 0.85);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_CREEPY, false);
      builder.define(DATA_STARED_AT, false);
      builder.define(DATA_STALKING_TARGET, "");
   }

   public void tick() {
      LivingEntity target = this.getTarget();
      boolean isAggro = target != null;
      if (!this.level().isClientSide() && target != null && this.getStalkingTargetUuid().isPresent()) {
         this.clearStalkingTarget();
      }

      if (!this.level().isClientSide() && isAggro != this.wasAggro) {
         if (isAggro) {
            this.playMusicForNearbyPlayers();
         } else {
            this.stopMusicForNearbyPlayers();
         }

         this.wasAggro = isAggro;
      }

      if (target != null) {
         this.setNoGravity(true);
      } else {
         this.setNoGravity(false);
      }

      if (this.level().isClientSide()) {
         if (this.random.nextInt(10) == 0) {
            this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, -0.1, 0.0);
         }
      } else {
         if (target == null) {
            Player staringPlayer = this.getPlayerStaringAtMe();
            if (staringPlayer != null) {
               this.setTarget(staringPlayer);
               this.playSound(SoundRegistry.YUKI_ONNA_STARE, 1.0F, 1.0F);
               target = staringPlayer;
            }
         }

         if (target != null) {
            this.handleIceBreathAttack(target);
         } else {
            this.resetIceBreath();
         }
      }

      if (!this.level().isClientSide() && this.teleportCooldownAfterBreath > 0) {
         this.teleportCooldownAfterBreath--;
      }

      super.tick();
   }

   private void playMusicForNearbyPlayers() {
      if (this.level() instanceof ServerLevel serverLevel) {
         for (ServerPlayer player : serverLevel.players()) {
            if (!player.isSpectator() && player.distanceToSqr(this) <= 4096.0) {
               serverLevel.playSound(null, player.blockPosition(), SoundRegistry.YUKI_ONNA_MUSIC, SoundSource.MUSIC, 1.0F, 1.0F);
            }
         }
      }
   }

   private void stopMusicForNearbyPlayers() {
      if (this.level() instanceof ServerLevel serverLevel) {
         Identifier musicId = Constants.ID("yuki_onna_music");

         for (ServerPlayer serverPlayer : serverLevel.players()) {
            if (!serverPlayer.isSpectator() && serverPlayer.distanceToSqr(this) <= 4096.0) {
               ClientboundStopSoundPacket pkt = new ClientboundStopSoundPacket(musicId, SoundSource.MUSIC);
               serverPlayer.connection.send(pkt);
            }
         }
      }
   }

   public void die(DamageSource damageSource) {
      super.die(damageSource);
      if (!this.level().isClientSide()) {
         this.stopMusicForNearbyPlayers();
         if (this.level() instanceof ServerLevel serverLevel) {
            YukiOnnaPatrolSpawner.recordDeath(serverLevel, serverLevel.getGameTime());
         }
      }
   }

   public boolean isCreepy() {
      return (Boolean)this.entityData.get(DATA_CREEPY);
   }

   public void setCreepy(boolean creepy) {
      this.entityData.set(DATA_CREEPY, creepy);
   }

   public Optional<UUID> getStalkingTargetUuid() {
      String s = (String)this.entityData.get(DATA_STALKING_TARGET);
      if (s != null && !s.isEmpty()) {
         try {
            return Optional.of(UUID.fromString(s));
         } catch (Throwable t) {
         }
      }
      return Optional.empty();
   }

   public void setStalkingTarget(@Nullable UUID uuid) {
      this.entityData.set(DATA_STALKING_TARGET, uuid != null ? uuid.toString() : "");
   }

   public void setStalkingTarget(@Nullable Player player) {
      this.setStalkingTarget(player != null ? player.getUUID() : null);
   }

   public void clearStalkingTarget() {
      this.entityData.set(DATA_STALKING_TARGET, "");
   }

   public boolean isBeingStaredAt() {
      return (Boolean)this.entityData.get(DATA_STARED_AT);
   }

   private Player getPlayerStaringAtMe() {
      if (this.level() instanceof ServerLevel serverLevel) {
         for (ServerPlayer player : serverLevel.players()) {
            if (!player.isSpectator() && !player.isCreative() && player.distanceToSqr(this) <= 4096.0 && this.isLookingAtMe(player)) {
               return player;
            }
         }
      }

      return null;
   }

   private boolean isLookingAtMe(Player player) {
      Vec3 playerLook = player.getViewVector(1.0F).normalize();
      Vec3 eyePos = player.getEyePosition(1.0F);
      Vec3 toEntity = new Vec3(this.getX() - player.getX(), this.getEyeY() - player.getEyeY(), this.getZ() - player.getZ());
      double distance = toEntity.length();
      toEntity = toEntity.normalize();
      double dotProduct = playerLook.dot(toEntity);
      if (dotProduct <= 0.992) {
         return false;
      }

      if (distance >= 48.0) {
         return false;
      }

      if (!player.hasLineOfSight(this)) {
         return false;
      }

      Vec3 reach = eyePos.add(playerLook.scale(distance + 1.0));
      AABB targetBox = this.getBoundingBox().inflate(0.25);
      return targetBox.clip(eyePos, reach).isPresent();
   }

   private void handleIceBreathAttack(LivingEntity target) {
      if (this.iceBreathCooldown > 0) {
         this.iceBreathCooldown--;
      }

      double distanceSq = this.distanceToSqr(target);
      boolean inReach = distanceSq <= 16.0;
      if (inReach && this.hasLineOfSight(target)) {
         if (this.iceBreathTicks == 0 && this.iceBreathCooldown <= 0) {
            this.iceBreathTicks = 20;
            this.playSound(SoundRegistry.YUKI_ONNA_BREATH, 1.1F, 0.9F + this.getRandom().nextFloat() * 0.2F);
         }

         if (this.iceBreathTicks > 0) {
            this.performIceBreathAttack(target);
            this.iceBreathTicks--;
            if (this.iceBreathTicks == 0) {
               this.iceBreathCooldown = 80;
               this.teleportCooldownAfterBreath = 60;
            }
         }
      } else {
         if (this.iceBreathTicks > 0) {
            this.iceBreathTicks = 0;
            this.iceBreathCooldown = Math.max(this.iceBreathCooldown, 20);
         }
      }
   }

   private void resetIceBreath() {
      this.iceBreathTicks = 0;
      if (this.iceBreathCooldown > 0) {
         this.iceBreathCooldown = Math.max(this.iceBreathCooldown - 1, 0);
      }
   }

   public static boolean checkYukiOnnaSpawnRules(EntityType<YukiOnnaEntity> type, ServerLevel level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
      if (spawnType != EntitySpawnReason.SPAWNER && spawnType != EntitySpawnReason.COMMAND && spawnType != EntitySpawnReason.EVENT) {
         if (pos.getY() < level.getSeaLevel() - 6) {
            return false;
         } else {
            Holder<Biome> biome = level.getBiome(pos);
            if (!((Biome)biome.value()).coldEnoughToSnow(pos, level.getSeaLevel())) {
               return false;
            } else {
               return level.getBrightness(LightLayer.BLOCK, pos) > 7 ? false : Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
            }
         }
      } else {
         return true;
      }
   }

   private void performIceBreathAttack(LivingEntity target) {
      this.getLookControl().setLookAt(target, 45.0F, 30.0F);
      Vec3 origin = this.position().add(0.0, this.getEyeHeight(), 0.0);
      Vec3 targetPos = target.getEyePosition(1.0F);
      Vec3 direction = targetPos.subtract(origin);
      if (!(direction.lengthSqr() < 1.0E-4)) {
         direction = direction.normalize();
         Vec3 breathEnd = origin.add(direction.scale(4.5));
         if (this.level() instanceof ServerLevel serverLevel) {
            for (int i = 1; i <= 8; i++) {
               Vec3 particlePos = origin.add(direction.scale(0.6 * i));
               serverLevel.sendParticles(
                  ParticleTypes.SNOWFLAKE, particlePos.x, particlePos.y, particlePos.z, 3, direction.x * 0.05, direction.y * 0.02, direction.z * 0.05, 0.0
               );
            }
         } else {
            for (int i = 1; i <= 8; i++) {
               Vec3 particlePos = origin.add(direction.scale(0.6 * i));
               this.level()
                  .addParticle(ParticleTypes.SNOWFLAKE, particlePos.x, particlePos.y, particlePos.z, direction.x * 0.02, direction.y * 0.01, direction.z * 0.02);
            }
         }

         if (!this.level().isClientSide() && this.iceBreathTicks % 4 == 0) {
            AABB breathZone = new AABB(origin, breathEnd).inflate(0.6);
            if (target.getBoundingBox().inflate(0.3).intersects(breathZone)) {
               target.hurt(this.damageSources().mobAttack(this), 3.5F);
               boolean blockedByPlayer = target instanceof Player p && p.isBlocking();
               if (!blockedByPlayer) {
                  target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 120, 2));
                  target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze(), target.getTicksFrozen() + 60));
               }
            }
         }
      }
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      if (this.isInvulnerableTo(serverLevel, source)) {
         return false;
      }

      if (source.getEntity() != null && this.random.nextFloat() < 0.08F) {
         this.teleportRandomly();
      }

      return super.hurtServer(serverLevel, source, amount);
   }

   protected boolean teleportRandomly() {
      if (!this.level().isClientSide() && this.isAlive()) {
         double x = this.getX() + (this.random.nextDouble() - 0.5) * 16.0;
         double y = this.getY() + (this.random.nextInt(16) - 8);
         double z = this.getZ() + (this.random.nextDouble() - 0.5) * 16.0;
         return this.teleportToLocation(x, y, z);
      } else {
         return false;
      }
   }

   public boolean teleportNearTarget(LivingEntity target) {
      if (this.level().isClientSide() || !this.isAlive() || target == null) {
         return false;
      }

      if (this.teleportCooldownAfterBreath > 0) {
         return false;
      }

      double angle = this.random.nextDouble() * Math.PI * 2.0;
      double distance = 8.0 + this.random.nextDouble() * 4.0;
      double x = target.getX() + Math.cos(angle) * distance;
      double y = target.getY() + 2.0;
      double z = target.getZ() + Math.sin(angle) * distance;
      return this.teleportToLocation(x, y, z);
   }

   private boolean teleportToLocation(double x, double y, double z) {
      MutableBlockPos pos = new MutableBlockPos(x, y, z);

      while (pos.getY() > this.level().getMinY() && !this.level().getBlockState(pos).isSolid()) {
         pos.move(0, -1, 0);
      }

      BlockState blockState = this.level().getBlockState(pos);
      boolean canTeleport = blockState.isSolid();
      boolean hasSpace = this.level().noCollision(this, this.getBoundingBox().move(pos));
      if (canTeleport && hasSpace && !this.level().isClientSide()) {
         double prevX = this.getX();
         double prevY = this.getY();
         double prevZ = this.getZ();
         this.teleportTo(x, y, z);
         boolean success = true;
         if (success && this.level() instanceof ServerLevel serverLevel) {
            this.spawnTeleportParticles(serverLevel, prevX, prevY, prevZ);
            this.spawnTeleportParticles(serverLevel, this.getX(), this.getY(), this.getZ());
            this.playSound(SoundRegistry.YUKI_ONNA_AMBIENT, 1.0F, 1.0F);
         }

         return success;
      } else {
         return false;
      }
   }

   private void spawnTeleportParticles(ServerLevel level, double x, double y, double z) {
      level.sendParticles(ParticleTypes.SNOWFLAKE, x, y + 0.6, z, 40, 0.6, 0.8, 0.6, 0.02);
      level.sendParticles(ParticleTypes.CLOUD, x, y + 0.2, z, 6, 0.3, 0.3, 0.3, 0.0);
   }

   public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
      boolean hurt = super.doHurtTarget(serverLevel, target);
      if (hurt && target instanceof LivingEntity livingTarget) {
         livingTarget.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 2));
         livingTarget.setTicksFrozen(livingTarget.getTicksFrozen() + 80);
      }

      return hurt;
   }

   protected SoundEvent getAmbientSound() {
      return this.getTarget() != null ? SoundRegistry.YUKI_ONNA_AMBIENT_AGGRO : SoundRegistry.YUKI_ONNA_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundRegistry.YUKI_ONNA_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundRegistry.YUKI_ONNA_DEATH;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundRegistry.YUKI_ONNA_AMBIENT, 0.15F, 1.0F);
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      tag.putBoolean("Creepy", this.isCreepy());
   }

   protected void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      this.setCreepy(tag.getBooleanOr("Creepy", false));
   }

   public boolean canFreeze() {
      return false;
   }

   public boolean isSensitiveToWater() {
      return false;
   }

   public boolean canWalkOnPowderedSnow() {
      return true;
   }

   @Override
   public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
   }
}
