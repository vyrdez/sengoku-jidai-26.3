package com.shioh.sengoku.entity;

import net.minecraft.server.level.ServerLevel;
import com.shioh.sengoku.registry.SoundRegistry;
import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class HitotsumeNyudoEntity extends Monster {
   private int stepHeightApplyTimer = 0;

   public HitotsumeNyudoEntity(EntityType<? extends HitotsumeNyudoEntity> type, Level level) {
      super(type, level);
      this.xpReward = 15;

      try {
         Field stepHeightField = Mob.class.getDeclaredField("stepHeight");
         stepHeightField.setAccessible(true);
         stepHeightField.setFloat(this, 2.0F);
      } catch (Exception var4) {
      }
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnData) {
      spawnData = super.finalizeSpawn(level, difficulty, spawnType, spawnData);
      if (spawnType == EntitySpawnReason.NATURAL || spawnType == EntitySpawnReason.CHUNK_GENERATION || spawnType == EntitySpawnReason.STRUCTURE) {
         MutableBlockPos cursor = this.blockPosition().mutable().move(0, -1, 0);

         for (int steps = 0; steps < 16 && level.getBlockState(cursor).isAir(); steps++) {
            cursor.move(0, -1, 0);
         }

         BlockState ground = level.getBlockState(cursor);
         if (ground.isSolid() && !ground.getFluidState().is(FluidTags.LAVA)) {
            this.teleportTo(cursor.getX() + 0.5, cursor.getY() + 1, cursor.getZ() + 0.5);
         }
      }

      return spawnData;
   }

   public static Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 60.0)
         .add(Attributes.MOVEMENT_SPEED, 0.24)
         .add(Attributes.ATTACK_DAMAGE, 9.0)
         .add(Attributes.ATTACK_KNOCKBACK, 1.0)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.STEP_HEIGHT, 2.0);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05, false));
      this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0));
      this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.7));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Pillager.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Vindicator.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Evoker.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, KobayakawaAshigaruEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, KobayakawaSamuraiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, KobayakawaSoheiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, TakedaAshigaruEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, TakedaSamuraiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, TakedaSoheiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, SatomiAshigaruEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, SatomiSamuraiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, SatomiSoheiEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, BanditEntity.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, RoninEntity.class, true));
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return null;
   }

   protected SoundEvent getDeathSound() {
      return null;
   }

   public void aiStep() {
      if (!this.level().isClientSide() && this.isAlive() && this.level().isBrightOutside() && this.level().canSeeSky(this.blockPosition()) && !this.level().isRaining()) {
         this.igniteForSeconds(8.0F);
      }

      super.aiStep();

      try {
         if (this.random.nextInt(300) == 0) {
            SoundEvent ambient = SoundRegistry.HITOTSUME_NYUDO_AMBIENT;
            if (ambient != null) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ambient, SoundSource.HOSTILE, 3.0F, 1.0F);
            }
         }
      } catch (Throwable var2) {
      }
   }

   private void maintainStepHeight() {
      if (this.stepHeightApplyTimer <= 0) {
         try {
            Field stepHeightField = Mob.class.getDeclaredField("stepHeight");
            stepHeightField.setAccessible(true);
            float current = stepHeightField.getFloat(this);
            if (Float.compare(current, 2.0F) != 0) {
               stepHeightField.setFloat(this, 2.0F);
            }
         } catch (Exception var3) {
         }

         this.stepHeightApplyTimer = 40;
      } else {
         this.stepHeightApplyTimer--;
      }
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
      boolean r = super.hurtServer(serverLevel, source, amount);

      try {
         if (r && !this.level().isClientSide()) {
            SoundEvent hurt = SoundRegistry.HITOTSUME_NYUDO_HURT;
            if (hurt != null) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), hurt, SoundSource.HOSTILE, 3.0F, 1.0F);
            }
         }
      } catch (Throwable var5) {
      }

      return r;
   }

   public void die(DamageSource source) {
      try {
         if (!this.level().isClientSide()) {
            SoundEvent death = SoundRegistry.HITOTSUME_NYUDO_DEATH;
            if (death != null) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), death, SoundSource.HOSTILE, 3.0F, 1.0F);
            }
         }
      } catch (Throwable var3) {
      }

      super.die(source);
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.ZOMBIE_STEP, 0.5F, 1.0F);
   }

   public static boolean checkHitotsumeNyudoSpawnRules(
      EntityType<HitotsumeNyudoEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random
   ) {
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         return false;
      }

      try {
         int totalLight = level.getMaxLocalRawBrightness(pos);
         if (totalLight > 7) {
            return false;
         }

         int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
         if (blockLight > 0) {
            return false;
         }
      } catch (Exception var9) {
      }

      if (level instanceof ServerLevelAccessor serverLevel) {
         try {
            PoiManager poiManager = serverLevel.getLevel().getPoiManager();
            boolean nearVillage = poiManager.getInRange(poiType -> poiType.is(PoiTypes.MEETING), pos, 64, Occupancy.ANY).findAny().isPresent();
            if (nearVillage) {
               return false;
            }
         } catch (Exception var8) {
         }
      }

      return checkMobSpawnRules(type, level, spawnType, pos, random);
   }
}
