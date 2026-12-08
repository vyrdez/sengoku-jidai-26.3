package com.shioh.sengoku.client.animation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MacaqueAnimations {
   public static final float IDLE_STANDING_PERIOD = 1.75F;
   public static final float WALKING_PERIOD = 1.5F;
   public static final float RUNNING_PERIOD = 0.4167F;
   public static final float IDLE_SITTING_PERIOD = 1.75F;

   private MacaqueAnimations() {
   }
}
