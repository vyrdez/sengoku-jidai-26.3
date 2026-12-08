package com.shioh.sengoku.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class IkuchiEndEntity extends IkuchiPartEntity {
   public IkuchiEndEntity(EntityType<? extends IkuchiPartEntity> type, Level level) {
      super(type, level);
   }

   public IkuchiEndEntity(EntityType<? extends IkuchiPartEntity> type, Level level, IkuchiEntity parent, int partNumber) {
      super(type, level, parent, partNumber);
   }
}
