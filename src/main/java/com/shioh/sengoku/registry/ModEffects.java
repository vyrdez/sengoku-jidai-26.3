package com.shioh.sengoku.registry;

import com.shioh.sengoku.effect.MistEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public class ModEffects {
   public static final Holder<MobEffect> MIST = register("mist", new MistEffect());

   private static Holder<MobEffect> register(String name, MobEffect effect) {
      ResourceKey<MobEffect> key = ResourceKey.create(Registries.MOB_EFFECT, Identifier.fromNamespaceAndPath("sengoku", name));
      return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, key, effect);
   }

   public static void initialize() {
   }
}
