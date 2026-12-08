package com.shioh.sengoku.block.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;

public interface TansuEntityInterface {
   void recheckOpen();

   void updateBlockState(BlockState var1, boolean var2);

   void playSound(BlockState var1, SoundEvent var2);
}
