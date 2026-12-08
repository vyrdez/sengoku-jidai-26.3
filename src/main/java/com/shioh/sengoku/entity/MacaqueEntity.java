package com.shioh.sengoku.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.shioh.sengoku.entity.ai.GroomGoal;
import com.shioh.sengoku.entity.ai.MountLlamaGoal;
import com.shioh.sengoku.entity.ai.PackFollowGoal;
import com.shioh.sengoku.entity.ai.PackFreeRoamGoal;
import com.shioh.sengoku.entity.ai.PackWanderGoal;
import com.shioh.sengoku.entity.ai.PlayWithPackGoal;
import com.shioh.sengoku.entity.ai.WarmWaterAttractGoal;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.registry.SoundRegistry;
import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class MacaqueEntity extends Animal {
   private static final Ingredient BREED_FOOD = Ingredient.of(new ItemLike[]{Items.APPLE});
   private static final EntityDataAccessor<Boolean> DATA_SITTING = SynchedEntityData.defineId(MacaqueEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_GROOMING = SynchedEntityData.defineId(MacaqueEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_PLAYING = SynchedEntityData.defineId(MacaqueEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_BEING_GROOMED = SynchedEntityData.defineId(MacaqueEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_PACK_STATE = SynchedEntityData.defineId(MacaqueEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_GROOM_COOLDOWN = SynchedEntityData.defineId(MacaqueEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_GROOM_REQUEST = SynchedEntityData.defineId(MacaqueEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_FORCE_SITTING = SynchedEntityData.defineId(MacaqueEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_PACK_ROLE_SITTING = SynchedEntityData.defineId(MacaqueEntity.class, EntityDataSerializers.BOOLEAN);
   public static final int PACK_STATE_WANDER = 0;
   public static final int PACK_STATE_SIT = 1;

   public MacaqueEntity(EntityType<? extends Animal> type, Level world) {
      super(type, world);
   }

   public static Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 10.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.FOLLOW_RANGE, 16.0)
         .add(Attributes.TEMPT_RANGE, 10.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_SITTING, false);
      builder.define(DATA_GROOMING, false);
      builder.define(DATA_PLAYING, false);
      builder.define(DATA_BEING_GROOMED, false);
      builder.define(DATA_PACK_STATE, 1);
      builder.define(DATA_GROOM_COOLDOWN, 0);
      builder.define(DATA_GROOM_REQUEST, 0);
      builder.define(DATA_FORCE_SITTING, false);
      builder.define(DATA_PACK_ROLE_SITTING, false);
   }

   protected PathNavigation createNavigation(Level level) {
      return new GroundPathNavigation(this, level);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Wolf.class, 12.0F, 1.0, 1.6));
      this.goalSelector.addGoal(2, new PanicGoal(this, 1.5));
      this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(4, new TemptGoal(this, 1.0, BREED_FOOD, false));
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
      this.goalSelector.addGoal(6, new PackFollowGoal(this, 0.8, 10));
      this.goalSelector.addGoal(11, new PackFreeRoamGoal(this, 0.9, 12));
      this.goalSelector.addGoal(16, new PackWanderGoal(this, 0.9, 12));
      this.goalSelector.addGoal(7, new MountLlamaGoal(this, 1.0, 10.0, 120, 0.15));
      this.goalSelector.addGoal(8, new GroomGoal(this, 6));
      this.goalSelector.addGoal(9, new PlayWithPackGoal(this, 1.2, 8));
      this.goalSelector.addGoal(10, new WarmWaterAttractGoal(this));
      this.goalSelector.addGoal(12, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(13, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(14, new RandomLookAroundGoal(this));
   }

   public boolean isFood(ItemStack stack) {
      return BREED_FOOD.test(stack);
   }

   @Nullable
   public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
      try {
         return (AgeableMob)ModEntities.MACAQUE.create(level, net.minecraft.world.entity.EntitySpawnReason.BREEDING);
      } catch (Throwable ignored) {
         return null;
      }
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);

      try {
         tag.putBoolean("Sitting", (Boolean)this.entityData.get(DATA_SITTING));
      } catch (Throwable var4) {
      }

      try {
         tag.putInt("PackState", (Integer)this.entityData.get(DATA_PACK_STATE));
      } catch (Throwable var3) {
      }
   }

   protected void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);

      try {
         this.entityData.set(DATA_SITTING, tag.getBooleanOr("Sitting", false));
      } catch (Throwable var4) {
      }

      try {
         this.entityData.set(DATA_PACK_STATE, tag.getIntOr("PackState", 0));
      } catch (Throwable var3) {
      }
   }

   public boolean isSitting() {
      try {
         return (Boolean)this.entityData.get(DATA_SITTING);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void setSitting(boolean sitting) {
      try {
         this.entityData.set(DATA_SITTING, sitting);
      } catch (Throwable var3) {
      }
   }

   public int getPackState() {
      try {
         return (Integer)this.entityData.get(DATA_PACK_STATE);
      } catch (Throwable ignored) {
         return 1;
      }
   }

   public void setPackState(int state) {
      try {
         int prev = (Integer)this.entityData.get(DATA_PACK_STATE);
         this.entityData.set(DATA_PACK_STATE, state);
         if (prev != state) {
            if (state == 1) {
               this.assignPackRolesForSettle();
            } else {
               this.assignClearPackRoles();
            }
         }
      } catch (Throwable var3) {
      }
   }

   private void assignPackRolesForSettle() {
      try {
         int radius = 10;
         AABB bbox = this.getBoundingBox().inflate(radius, 2.0, radius);

         for (MacaqueEntity m : this.level().getEntitiesOfClass(MacaqueEntity.class, bbox)) {
            try {
               boolean sitRole = (m.getUUID().hashCode() & 1) == 0;
               m.setPackRoleSitting(sitRole);
               if (sitRole) {
                  m.setSitting(true);
                  m.setForceSitting(true);
               } else {
                  m.setSitting(false);
                  m.setForceSitting(false);
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }
   }

   private void assignClearPackRoles() {
      try {
         int radius = 12;
         AABB bbox = this.getBoundingBox().inflate(radius, 2.0, radius);

         for (MacaqueEntity m : this.level().getEntitiesOfClass(MacaqueEntity.class, bbox)) {
            try {
               m.setPackRoleSitting(false);
               m.setForceSitting(false);
               m.setSitting(false);
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }
   }

   public boolean isPackSitting() {
      return this.getPackState() == 1;
   }

   public void setPackSitting(boolean sitting) {
      this.setPackState(sitting ? 1 : 0);
   }

   public boolean isGrooming() {
      try {
         return (Boolean)this.entityData.get(DATA_GROOMING);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void setGrooming(boolean grooming) {
      try {
         this.entityData.set(DATA_GROOMING, grooming);
      } catch (Throwable var3) {
      }
   }

   public boolean isBeingGroomed() {
      try {
         return (Boolean)this.entityData.get(DATA_BEING_GROOMED);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void setBeingGroomed(boolean being) {
      try {
         this.entityData.set(DATA_BEING_GROOMED, being);
      } catch (Throwable var3) {
      }
   }

   public boolean isPlaying() {
      try {
         return (Boolean)this.entityData.get(DATA_PLAYING);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void setPlaying(boolean playing) {
      try {
         this.entityData.set(DATA_PLAYING, playing);
      } catch (Throwable var3) {
      }
   }

   public int getGroomCooldown() {
      try {
         return (Integer)this.entityData.get(DATA_GROOM_COOLDOWN);
      } catch (Throwable ignored) {
         return 0;
      }
   }

   public void setGroomCooldown(int ticks) {
      try {
         this.entityData.set(DATA_GROOM_COOLDOWN, Math.max(0, ticks));
      } catch (Throwable var3) {
      }
   }

   public boolean isForceSitting() {
      try {
         return (Boolean)this.entityData.get(DATA_FORCE_SITTING);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void setForceSitting(boolean force) {
      try {
         this.entityData.set(DATA_FORCE_SITTING, force);
      } catch (Throwable var3) {
      }
   }

   public boolean isPackRoleSitting() {
      try {
         return (Boolean)this.entityData.get(DATA_PACK_ROLE_SITTING);
      } catch (Throwable ignored) {
         return false;
      }
   }

   public void setPackRoleSitting(boolean sit) {
      try {
         this.entityData.set(DATA_PACK_ROLE_SITTING, sit);
      } catch (Throwable var3) {
      }
   }

   public void tick() {
      super.tick();

      try {
         try {
            if (this.isPackSitting()) {
               boolean sitRole = (this.getUUID().hashCode() & 1) == 0;
               this.setPackRoleSitting(sitRole);
               if (sitRole) {
                  if (!this.isSitting()) {
                     this.setSitting(true);
                  }

                  if (!this.isForceSitting()) {
                     this.setForceSitting(true);
                  }
               } else {
                  if (this.isSitting() && !this.isBeingGroomed()) {
                     this.setSitting(false);
                  }

                  if (this.isForceSitting()) {
                     this.setForceSitting(false);
                  }
               }
            } else if (this.isPackRoleSitting()) {
               this.setPackRoleSitting(false);
               this.setForceSitting(false);
               this.setSitting(false);
            }
         } catch (Throwable var10) {
         }

         if (this.isSitting()) {
            Vec3 delta = this.getDeltaMovement();
            double dx = delta.x;
            double dy = delta.y;
            double dz = delta.z;
            boolean wouldClear = dx * dx + dy * dy + dz * dz > 1.0E-6 || !this.onGround();
            if (wouldClear && !this.isBeingGroomed() && !this.isForceSitting()) {
               this.setSitting(false);
            }
         }

         try {
            int cd = (Integer)this.entityData.get(DATA_GROOM_COOLDOWN);
            if (cd > 0) {
               this.entityData.set(DATA_GROOM_COOLDOWN, cd - 1);
            }
         } catch (Throwable var9) {
         }

         try {
            if (this.isPackSitting() && !this.isSitting() && !this.isGrooming() && !this.isBeingGroomed()) {
               for (MacaqueEntity m : this.level().getEntitiesOfClass(MacaqueEntity.class, this.getBoundingBox().inflate(1.0, 1.0, 1.0))) {
                  if (m != this) {
                     try {
                        if (m.isSitting() && !m.isGrooming() && !m.isBeingGroomed() && m.getGroomRequest() == 0 && m.getGroomCooldown() == 0) {
                           m.setGroomRequest(this.getId());
                           this.setBeingGroomed(true);
                           break;
                        }
                     } catch (Throwable var11) {
                     }
                  }
               }
            }
         } catch (Throwable var12) {
         }
      } catch (Throwable var13) {
      }
   }

   public int getGroomRequest() {
      try {
         return (Integer)this.entityData.get(DATA_GROOM_REQUEST);
      } catch (Throwable ignored) {
         return 0;
      }
   }

   public void setGroomRequest(int id) {
      try {
         this.entityData.set(DATA_GROOM_REQUEST, id);
      } catch (Throwable var3) {
      }
   }

   public static boolean checkMacaqueSpawnRules(EntityType<MacaqueEntity> type, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
      try {
         if (level.getBlockState(pos.below()).getFluidState().is(FluidTags.WATER)) {
            return false;
         }

         if (spawnType == EntitySpawnReason.SPAWN_ITEM_USE) {
            return checkMobSpawnRules(type, level, spawnType, pos, random);
         }

         int maxLook = 8;
         boolean foundSolidNearby = false;

         for (int dx = -1; dx <= 1 && !foundSolidNearby; dx++) {
            for (int dz = -1; dz <= 1 && !foundSolidNearby; dz++) {
               BlockPos base = pos.offset(dx, 0, dz);

               for (int i = 1; i <= maxLook; i++) {
                  BlockPos check = base.below(i);
                  BlockState bs = level.getBlockState(check);
                  if (!bs.isAir()) {
                     if (!bs.getFluidState().is(FluidTags.WATER)) {
                        foundSolidNearby = true;
                     }
                     break;
                  }
               }
            }
         }

         if (!foundSolidNearby) {
            return false;
         }
      } catch (Throwable var13) {
      }

      return checkMobSpawnRules(type, level, spawnType, pos, random);
   }

   protected SoundEvent getAmbientSound() {
      try {
         return SoundRegistry.MACAQUE_AMBIENT;
      } catch (Throwable ignored) {
         return null;
      }
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      try {
         return SoundRegistry.MACAQUE_HURT;
      } catch (Throwable ignored) {
         return null;
      }
   }

   protected SoundEvent getDeathSound() {
      try {
         return SoundRegistry.MACAQUE_DEATH;
      } catch (Throwable ignored) {
         return null;
      }
   }
}
