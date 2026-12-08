package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.DragonArmsEntity;
import com.shioh.sengoku.entity.DragonHeadEntity;
import com.shioh.sengoku.entity.DragonNeckEntity;
import com.shioh.sengoku.entity.DragonPartEndEntity;
import com.shioh.sengoku.entity.DragonPartEntity;
import com.shioh.sengoku.entity.DragonPartThinEntity;
import com.shioh.sengoku.entity.DragonTailEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.Arrays;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragon.class)
public abstract class EnderDragonJapaneseTailMixin extends Mob {
   @Unique
   private static final int SENGOKU_DRAGON_PART_COUNT = 22;
   @Unique
   private static final double SENGOKU_DRAGON_SEGMENT_SPACING = 2.0;
   @Unique
   private static final double SENGOKU_HEAD_ANCHOR_Y_ADJUST = 0.0;
   @Unique
   private static final float SENGOKU_MAX_TURN_DEG_PER_TICK = 3.5F;
   @Unique
   private final int[] sengoku$dragonPartIds = new int[22];
   @Unique
   private boolean sengoku$partsSpawned = false;
   @Unique
   private float sengoku$yawBeforeTick = 0.0F;

   protected EnderDragonJapaneseTailMixin(EntityType<? extends Mob> type, Level level) {
      super(type, level);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void sengoku$initTailParts(EntityType<? extends EnderDragon> type, Level level, CallbackInfo ci) {
      Arrays.fill(this.sengoku$dragonPartIds, -1);
   }

   @Inject(method = "aiStep", at = @At("HEAD"))
   private void sengoku$captureYawBeforeTick(CallbackInfo ci) {
      this.sengoku$yawBeforeTick = this.getYRot();
   }

   @Inject(method = "aiStep", at = @At("TAIL"))
   private void sengoku$aiStepDragonParts(CallbackInfo ci) {
      float delta = Mth.wrapDegrees(this.getYRot() - this.sengoku$yawBeforeTick);
      if (Math.abs(delta) > 3.5F) {
         float clamped = this.sengoku$yawBeforeTick + Mth.clamp(delta, -3.5F, 3.5F);
         this.setYRot(clamped);
         this.yBodyRot = clamped;
         this.yHeadRot = clamped;
      }
      this.sengoku$updateDragonParts();
   }

   @Unique
   private void sengoku$updateDragonParts() {
      if (this.level() instanceof ServerLevel serverLevel) {
         if (!this.isAlive()) {
            this.sengoku$discardAllParts(serverLevel);
         } else {
            if (!this.sengoku$partsSpawned || this.tickCount <= 2 || this.tickCount % 20 == 0) {
               this.sengoku$ensureParts(serverLevel);
            }
         }
      }
   }

   @Unique
   private void sengoku$ensureParts(ServerLevel serverLevel) {
      for (int i = 0; i < 22; i++) {
         DragonPartEntity part = this.sengoku$getPartById(serverLevel, this.sengoku$dragonPartIds[i]);
         if (part == null || !part.isAlive()) {
            this.sengoku$respawnParts(serverLevel);
            return;
         }
      }

      this.sengoku$partsSpawned = true;
   }

   @Unique
   private EntityType<? extends DragonPartEntity> sengoku$getTypeForIndex(int index) {
      if (index == 0) {
         return ModEntities.DRAGON_HEAD;
      } else if (index == 1) {
         return ModEntities.DRAGON_NECK;
      } else if (index == 2) {
         return ModEntities.DRAGON_ARMS;
      } else if (index >= 3 && index <= 10) {
         return ModEntities.DRAGON_PART;
      } else if (index == 11) {
         return ModEntities.DRAGON_ARMS;
      } else if (index >= 12 && index <= 17) {
         return ModEntities.DRAGON_PART_THIN;
      } else if (index == 18) {
         return ModEntities.DRAGON_PART_END;
      } else {
         return index >= 19 && index <= 21 ? ModEntities.DRAGON_TAIL : ModEntities.DRAGON_PART;
      }
   }

   @Unique
   private DragonPartEntity sengoku$createPartForIndex(int index, EnderDragon dragon, int partNumber) {
      EntityType<? extends DragonPartEntity> type = this.sengoku$getTypeForIndex(index);
      if (type == ModEntities.DRAGON_HEAD) {
         return new DragonHeadEntity(ModEntities.DRAGON_HEAD, this.level(), dragon, partNumber);
      } else if (type == ModEntities.DRAGON_NECK) {
         return new DragonNeckEntity(ModEntities.DRAGON_NECK, this.level(), dragon, partNumber);
      } else if (type == ModEntities.DRAGON_ARMS) {
         return new DragonArmsEntity(ModEntities.DRAGON_ARMS, this.level(), dragon, partNumber);
      } else if (type == ModEntities.DRAGON_PART_THIN) {
         return new DragonPartThinEntity(ModEntities.DRAGON_PART_THIN, this.level(), dragon, partNumber);
      } else if (type == ModEntities.DRAGON_PART_END) {
         return new DragonPartEndEntity(ModEntities.DRAGON_PART_END, this.level(), dragon, partNumber);
      } else {
         return type == ModEntities.DRAGON_TAIL
            ? new DragonTailEntity(ModEntities.DRAGON_TAIL, this.level(), dragon, partNumber)
            : new DragonPartEntity(ModEntities.DRAGON_PART, this.level(), dragon, partNumber);
      }
   }

   @Unique
   private void sengoku$respawnParts(ServerLevel serverLevel) {
      EnderDragon dragon = (EnderDragon)(Object)this;
      this.sengoku$discardAllOwnedParts(serverLevel, dragon);
      this.sengoku$discardAllParts(serverLevel);
      Vec3 anchor = this.sengoku$getHeadAnchor();
      Vec3 look = dragon.getLookAngle().normalize();
      if (look.lengthSqr() < 1.0E-4) {
         look = Vec3.directionFromRotation(0.0F, dragon.getYRot());
      }

      DragonPartEntity previous = null;

      for (int i = 0; i < 22; i++) {
         int partNumber = i + 1;
         DragonPartEntity part = this.sengoku$createPartForIndex(i, dragon, partNumber);
         double spacing = previous == null ? 0.0 : part.getPreferredDistanceToLead(previous);
         Vec3 pos = previous == null ? anchor : previous.position().subtract(look.scale(spacing));
         part.setPos(pos.x, pos.y, pos.z);
         part.setYRot(dragon.getYRot());
         part.yBodyRot = dragon.getYRot();
         part.setYHeadRot(dragon.getYRot());
         serverLevel.addFreshEntity(part);
         this.sengoku$dragonPartIds[i] = part.getId();
         previous = part;
      }

      this.sengoku$partsSpawned = true;
   }

   @Unique
   private void sengoku$discardAllOwnedParts(ServerLevel serverLevel, EnderDragon dragon) {
      for (DragonPartEntity part : serverLevel.getEntitiesOfClass(DragonPartEntity.class, dragon.getBoundingBox().inflate(256.0))) {
         if (part.isOwnedBy(dragon)) {
            part.discard();
         }
      }
   }

   @Unique
   private void sengoku$discardAllParts(ServerLevel serverLevel) {
      for (int i = 0; i < this.sengoku$dragonPartIds.length; i++) {
         int id = this.sengoku$dragonPartIds[i];
         if (id >= 0) {
            Entity e = serverLevel.getEntity(id);
            if (e instanceof DragonPartEntity) {
               e.discard();
            }
         }

         this.sengoku$dragonPartIds[i] = -1;
      }

      this.sengoku$partsSpawned = false;
   }

   @Unique
   private DragonPartEntity sengoku$getPartById(ServerLevel level, int id) {
      if (id < 0) {
         return null;
      } else {
         return level.getEntity(id) instanceof DragonPartEntity part ? part : null;
      }
   }

   @Unique
   private Vec3 sengoku$getHeadAnchor() {
      EnderDragon dragon = (EnderDragon)(Object)this;
      Vec3 look = dragon.getLookAngle().normalize();
      if (look.lengthSqr() < 1.0E-4) {
         look = Vec3.directionFromRotation(0.0F, dragon.getYRot());
      }

      Vec3 headPos = new Vec3(dragon.getX(), dragon.getY(), dragon.getZ());
      return headPos.subtract(look.scale(6.0)).add(0.0, 0.0, 0.0);
   }
}
