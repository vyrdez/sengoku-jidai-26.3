package com.shioh.sengoku.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class ModDataComponents {
   public static final DataComponentType<Integer> POSTURE = (DataComponentType<Integer>)Registry.register(
      BuiltInRegistries.DATA_COMPONENT_TYPE,
      Identifier.fromNamespaceAndPath("sengoku", "posture"),
      DataComponentType.<Integer>builder().persistent(Codec.INT).build()
   );
   public static final DataComponentType<Integer> WEAPON_POSTURE_DAMAGE = (DataComponentType<Integer>)Registry.register(
      BuiltInRegistries.DATA_COMPONENT_TYPE,
      Identifier.fromNamespaceAndPath("sengoku", "weapon_posture_damage"),
      DataComponentType.<Integer>builder().persistent(Codec.INT).build()
   );

   public static void register() {
   }
}
