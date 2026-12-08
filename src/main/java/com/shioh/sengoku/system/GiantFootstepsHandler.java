package com.shioh.sengoku.system;

import com.shioh.sengoku.registry.SoundRegistry;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Giant;

public class GiantFootstepsHandler {
   public static void tickFootsteps(Giant giant) {
      if (giant.level().random.nextFloat() < 0.2F) {
         giant.level().playSound(null, giant.blockPosition(), SoundRegistry.GIANT_FOOTSTEPS, SoundSource.HOSTILE, 1.0F, 1.0F);
      }
   }
}
