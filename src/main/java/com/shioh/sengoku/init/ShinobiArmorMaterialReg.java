package com.shioh.sengoku.init;

import net.minecraft.core.Holder;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;

public final class ShinobiArmorMaterialReg {
   public static Holder<ArmorMaterial> SHINOBI = Holder.direct(ArmorMaterials.CHAINMAIL);

   private ShinobiArmorMaterialReg() {
   }

   public static void register() {
      SHINOBI = Holder.direct(ArmorMaterials.CHAINMAIL);
   }
}
