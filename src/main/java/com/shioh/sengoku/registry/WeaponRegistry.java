package com.shioh.sengoku.registry;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.config.PostureValues;
import com.shioh.sengoku.material.ConditionalToolMaterials;
import com.shioh.sengoku.materialpack.MaterialPackLoader;
import com.shioh.sengoku.struct.WeaponType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.Item.Properties;

public class WeaponRegistry {
   private static final Map<String, Supplier<Item>> ITEMS = new LinkedHashMap<>();
   private static final Map<WeaponType, List<Supplier<Item>>> ITEMS_BY_TYPE = new EnumMap<>(WeaponType.class);
   private static final Map<Tier, List<Supplier<Item>>> ITEMS_BY_MATERIAL = new HashMap<>();
   private static final List<WeaponRegistry.PendingExternal> PENDING_EXTERNALS = new ArrayList<>();
   private static boolean initialized = false;
   public static final List<WeaponRegistry.MaterialEntry> VANILLA_MATERIALS = Arrays.asList(
      new WeaponRegistry.MaterialEntry(Tiers.WOOD, "wooden"),
      new WeaponRegistry.MaterialEntry(Tiers.STONE, "stone"),
      new WeaponRegistry.MaterialEntry(Tiers.IRON, "iron"),
      new WeaponRegistry.MaterialEntry(Tiers.GOLD, "golden"),
      new WeaponRegistry.MaterialEntry(Tiers.DIAMOND, "diamond"),
      new WeaponRegistry.MaterialEntry(Tiers.NETHERITE, "netherite", Properties::fireResistant)
   );
   public static final WeaponRegistry.MaterialEntry BRONZE_MATERIAL_ENTRY = new WeaponRegistry.MaterialEntry(ConditionalToolMaterials.BRONZE, "bronze");

   public static void init() {
      for (WeaponRegistry.MaterialEntry material : VANILLA_MATERIALS) {
         registerAllWeaponsForMaterial(material);
      }

      if (sengokuFabric.bronze_mod_loaded) {
         registerAllWeaponsForMaterial(BRONZE_MATERIAL_ENTRY);
      }

      for (WeaponRegistry.PendingExternal ext : PENDING_EXTERNALS) {
         ITEMS_BY_TYPE.computeIfAbsent(ext.type(), k -> new ArrayList<>()).add(ext.supplier());
      }

      PENDING_EXTERNALS.clear();
      initialized = true;
   }

   public static void registerAllWeaponsForMaterial(WeaponRegistry.MaterialEntry material) {
      for (WeaponType type : WeaponType.values()) {
         String itemId = material.prefix() + "_" + type.getId();
         Properties baseSettings = material.settingsModifier().apply(
            new Properties().setId(ResourceKey.create(Registries.ITEM, Constants.ID(itemId)))
         );
         Properties itemSettings = baseSettings.component(
            ModDataComponents.WEAPON_POSTURE_DAMAGE, PostureValues.getScaledPosture(type.getBasePoise(), material.material())
         );
         float damageModifier = WeaponType.getDamageModifier(type, material.material());
         float speedModifier = WeaponType.getSpeedModifier(type, material.material());
         float reachModifier = WeaponType.getReachModifier(type, material.material());
         Supplier<Item> itemSupplier = sengokuFabric.ITEM_REGISTRAR
            .register(itemId, () -> type.create(material.material, damageModifier, speedModifier, reachModifier, itemSettings));
         ITEMS.put(itemId, itemSupplier);
         ITEMS_BY_TYPE.computeIfAbsent(type, k -> new ArrayList<>()).add(itemSupplier);
         ITEMS_BY_MATERIAL.computeIfAbsent(material.material(), k -> new ArrayList<>()).add(itemSupplier);
      }
   }

   public static void registerAllWeaponsForMaterial(String materialName) {
      Tier material = MaterialPackLoader.getMaterial(materialName);
      registerAllWeaponsForMaterial(new WeaponRegistry.MaterialEntry(material, materialName));
   }

   public static List<Item> getItemsByType(WeaponType type) {
      return ITEMS_BY_TYPE.getOrDefault(type, Collections.emptyList()).stream().map(Supplier::get).filter(Objects::nonNull).toList();
   }

   public static List<Item> getItemsByMaterial(Tier material) {
      return ITEMS_BY_MATERIAL.getOrDefault(material, Collections.emptyList()).stream().map(Supplier::get).filter(Objects::nonNull).toList();
   }

   public static void registerExternalItem(String itemId, WeaponType type, Supplier<Item> supplier) {
      ITEMS.put(itemId, supplier);
      if (initialized) {
         ITEMS_BY_TYPE.computeIfAbsent(type, k -> new ArrayList<>()).add(supplier);
      } else {
         PENDING_EXTERNALS.add(new WeaponRegistry.PendingExternal(itemId, type, supplier));
      }
   }

   public record MaterialEntry(Tier material, String prefix, Function<Properties, Properties> settingsModifier) {
      public MaterialEntry(Tier material, String prefix) {
         this(material, prefix, settings -> settings);
      }
   }

   private record PendingExternal(String id, WeaponType type, Supplier<Item> supplier) {
   }
}
