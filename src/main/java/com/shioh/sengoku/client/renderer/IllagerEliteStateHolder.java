package com.shioh.sengoku.client.renderer;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;

@Environment(EnvType.CLIENT)
public final class IllagerEliteStateHolder {
   public static final Set<IllagerRenderState> ELITE_STATES = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

   private IllagerEliteStateHolder() {
   }
}
