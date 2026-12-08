package com.shioh.sengoku.init;

import net.minecraft.core.Holder;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;

public final class DaimyoNetheriteArmorMaterialReg {
   public static Holder<ArmorMaterial> DAIMYO_NETHERITE = Holder.direct(ArmorMaterials.NETHERITE);

   private DaimyoNetheriteArmorMaterialReg() {
   }

   public static void register() {
      DAIMYO_NETHERITE = Holder.direct(ArmorMaterials.NETHERITE);
   }
}
