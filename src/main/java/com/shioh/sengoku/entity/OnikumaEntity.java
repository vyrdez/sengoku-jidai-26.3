package com.shioh.sengoku.entity;

import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.cow.Cow;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class OnikumaEntity extends Monster {
   private int stepHeightApplyTimer = 0;

   public OnikumaEntity(EntityType<? extends OnikumaEntity> type, Level level) {
      super(type, level);
      this.xpReward = 10;
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnData) {
      spawnData = super.finalizeSpawn(level, difficulty, spawnType, spawnData);
      if (spawnType == EntitySpawnReason.NATURAL || spawnType == EntitySpawnReason.CHUNK_GENERATION || spawnType == EntitySpawnReason.STRUCTURE) {
         MutableBlockPos cursor = this.blockPosition().mutable().move(0, -1, 0);

         for (int steps = 0; steps < 12 && level.getBlockState(cursor).isAir(); steps++) {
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
         .add(Attributes.MAX_HEALTH, 30.0)
         .add(Attributes.MOVEMENT_SPEED, 0.23)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
         .add(Attributes.ATTACK_DAMAGE, 7.0)
         .add(Attributes.FOLLOW_RANGE, 24.0)
         .add(Attributes.ARMOR, 2.0)
         .add(Attributes.STEP_HEIGHT, 1.5);
   }

   public void aiStep() {
      super.aiStep();
   }

   private void maintainStepHeight() {
      if (this.stepHeightApplyTimer <= 0) {
         try {
            Field stepHeightField = Mob.class.getDeclaredField("stepHeight");
            stepHeightField.setAccessible(true);
            float current = stepHeightField.getFloat(this);
            if (Float.compare(current, 1.5F) != 0) {
               stepHeightField.setFloat(this, 1.5F);
            }
         } catch (Exception var3) {
         }

         this.stepHeightApplyTimer = 40;
      } else {
         this.stepHeightApplyTimer--;
      }
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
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
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, Cow.class, true));
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.POLAR_BEAR_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.POLAR_BEAR_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.POLAR_BEAR_DEATH;
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.ZOMBIE_STEP, 0.5F, 1.0F);
   }

   public static boolean checkOnikumaSpawnRules(EntityType<OnikumaEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         return false;
      }

      try {
         int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
         if (blockLight > 7) {
            return false;
         }
      } catch (Exception var8) {
      }

      BlockPos groundPos = pos.below();
      BlockState groundState = level.getBlockState(groundPos);
      if (groundState.isAir()) {
         return false;
      }

      if (!groundState.getFluidState().isEmpty()) {
         return false;
      }

      if (groundState.getCollisionShape(level, groundPos).isEmpty()) {
         return false;
      }

      TagKey<Block> requiredTag = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "onikuma_spawnable_on"));
      return !groundState.is(requiredTag) ? false : checkMobSpawnRules(type, level, spawnType, pos, random);
   }
}
