package com.shioh.sengoku.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

@Environment(EnvType.CLIENT)
public class BoilingPotScreenFallback extends AbstractContainerScreen<BoilingPotMenu> {
   public BoilingPotScreenFallback(BoilingPotMenu menu, Inventory inv, Component title) {
      super(menu, inv, title, 176, 166);
   }

   @Override
   public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
      super.extractBackground(graphics, mouseX, mouseY, a);
   }
}
