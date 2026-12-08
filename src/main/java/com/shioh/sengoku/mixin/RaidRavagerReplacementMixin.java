package com.shioh.sengoku.mixin;

import com.shioh.sengoku.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Variant;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Raid.class)
public abstract class RaidRavagerReplacementMixin {
   @Inject(method = "joinRaid", at = @At("HEAD"), cancellable = true)
   private void replaceWithMountedRaider(ServerLevel level, int wave, Raider raider, BlockPos pos, boolean placeRaider, CallbackInfo ci) {
      if (raider == null
         || raider.getType() != ModEntities.KOBAYAKAWA_ASHIGARU
            && raider.getType() != ModEntities.KOBAYAKAWA_SAMURAI
            && raider.getType() != ModEntities.KOBAYAKAWA_SOHEI
            && raider.getType() != ModEntities.TAKEDA_ASHIGARU
            && raider.getType() != ModEntities.TAKEDA_SAMURAI
            && raider.getType() != ModEntities.TAKEDA_SOHEI
            && raider.getType() != ModEntities.SATOMI_ASHIGARU
            && raider.getType() != ModEntities.SATOMI_SAMURAI
            && raider.getType() != ModEntities.SATOMI_SOHEI) {
         if (raider != null
            && (raider.getType() == EntityTypes.RAVAGER || raider.getType() == EntityTypes.WITCH)
            && raider.level() instanceof ServerLevel serverLevel
            && pos != null) {
            raider.discard();
            EntityType<? extends Raider> riderType = serverLevel.random.nextBoolean() ? ModEntities.BANDIT : ModEntities.RONIN;
            Raider newRaider = (Raider)riderType.create(serverLevel, EntitySpawnReason.EVENT);
            if (newRaider != null) {
               newRaider.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, serverLevel.random.nextFloat() * 360.0F, 0.0F);
               newRaider.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
               Horse horse = (Horse)EntityTypes.HORSE.create(serverLevel, EntitySpawnReason.EVENT);
               if (horse != null) {
                  horse.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, serverLevel.random.nextFloat() * 360.0F, 0.0F);
                  horse.setTamed(true);
                  horse.setAge(0);
                  int variant = serverLevel.random.nextInt(35);
                  horse.setVariant(Variant.byId(variant));
                  double speed;
                  if (riderType == ModEntities.RONIN) {
                     speed = 0.35 + serverLevel.random.nextDouble() * 0.05;
                  } else {
                     speed = 0.25 + serverLevel.random.nextDouble() * 0.05;
                  }

                  horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
                  horse.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
                  if (serverLevel.random.nextFloat() < 0.7F) {
                     horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.IRON_HORSE_ARMOR));
                  } else {
                     horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.LEATHER_HORSE_ARMOR));
                  }

                  serverLevel.addFreshEntity(horse);
                  newRaider.startRiding(horse, true, false);
               }

               serverLevel.addFreshEntity(newRaider);
               ((Raid)(Object)this).joinRaid(serverLevel, wave, newRaider, pos, true);
            }

            ci.cancel();
         }
      } else {
         ci.cancel();
      }
   }
}
