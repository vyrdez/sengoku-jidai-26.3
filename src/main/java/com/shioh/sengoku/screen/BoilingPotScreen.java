package com.shioh.sengoku.screen;

import com.shioh.sengoku.Constants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

@Environment(EnvType.CLIENT)
public class BoilingPotScreen extends AbstractContainerScreen<BoilingPotMenu> {
   private static final Identifier BACKGROUND = Constants.ID("textures/gui/boiling_pot.png");

   public BoilingPotScreen(BoilingPotMenu menu, Inventory inv, Component title) {
      super(menu, inv, title, 176, 166);
   }

   @Override
   public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
      super.extractBackground(graphics, mouseX, mouseY, a);
      int xo = (this.width - this.imageWidth) / 2;
      int yo = (this.height - this.imageHeight) / 2;
      graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, xo, yo, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
      BoilingPotMenu m = (BoilingPotMenu)this.menu;
      if (m != null) {
         int litTime = m.getLitTime();
         int litDuration = m.getLitDuration();
         if (litTime > 0 && litDuration > 0) {
            int full = 14;
            int remaining = (int)((float)litTime / litDuration * full);
            if (remaining > 0) {
               graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, xo + 56, yo + 36 + (full - remaining), 176.0F, (float)(full - remaining), 14, remaining, 256, 256);
            }
         }

         int cook = m.getCookTime();
         int total = m.getCookTimeTotal();
         if (cook > 0 && total > 0) {
            int width = (int)((float)cook / total * 24.0F);
            if (width > 0) {
               graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, xo + 79, yo + 35, 176.0F, 14.0F, width, 17, 256, 256);
            }
         }
      }
   }
}
