package com.shioh.sengoku.init;

import net.minecraft.core.Holder;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;

public final class DaimyoArmorMaterialReg {
   public static Holder<ArmorMaterial> DAIMYO = Holder.direct(ArmorMaterials.DIAMOND);

   private DaimyoArmorMaterialReg() {
   }

   public static void register() {
      DAIMYO = Holder.direct(ArmorMaterials.DIAMOND);
   }
}
