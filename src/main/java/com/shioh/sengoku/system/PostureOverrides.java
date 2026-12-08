package com.shioh.sengoku.system;

import com.shioh.sengoku.entity.SarugamiEntity;
import com.shioh.sengoku.entity.UmiNyoboEntity;
import com.shioh.sengoku.entity.WarlordEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;

public final class PostureOverrides {
   private PostureOverrides() {
   }

   public static int apply(Mob mob, int base) {
      if (mob instanceof WarlordEntity) {
         return clampLocal(Math.round(base * 4.0F), 48, 80);
      } else if (mob instanceof UmiNyoboEntity) {
         return clampLocal(Math.round(base * 3.6F), base, 64);
      } else if (mob instanceof AbstractSkeleton) {
         return Math.min(base, 16);
      } else {
         return mob instanceof SarugamiEntity ? clampLocal(Math.round(base * 0.75F), 6, 14) : base;
      }
   }

   private static int clampLocal(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }
}
