package com.shioh.sengoku.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.level.Level;

public class CustomGiant extends Giant {
   public CustomGiant(EntityType<? extends Giant> type, Level world) {
      super(type, world);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8.0);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.23);
   }

   public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
      boolean hit = super.doHurtTarget(serverLevel, target);
      if (hit) {
         double dx = target.getX() - this.getX();
         double dz = target.getZ() - this.getZ();
         target.push(dx * 0.3, 0.1, dz * 0.3);
      }

      return hit;
   }
}
