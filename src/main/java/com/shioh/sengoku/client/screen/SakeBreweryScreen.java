package com.shioh.sengoku.client.screen;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.screen.SakeBreweryMenu;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

@Environment(EnvType.CLIENT)
public class SakeBreweryScreen extends AbstractContainerScreen<SakeBreweryMenu> {
   private static final Identifier BACKGROUND = Constants.ID("textures/gui/sake_brewery.png");

   public SakeBreweryScreen(SakeBreweryMenu menu, Inventory inv, Component c) {
      super(menu, inv, c, 176, 166);
   }

   @Override
   public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
      super.extractBackground(graphics, mouseX, mouseY, a);
      int xo = (this.width - this.imageWidth) / 2;
      int yo = (this.height - this.imageHeight) / 2;
      graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, xo, yo, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
      SakeBreweryMenu menu = (SakeBreweryMenu)this.menu;
      if (menu != null) {
         int brewTime = menu.getBrewTime();
         int brewMax = 400;
         int maxBrewHeight = 24;
         int brewHeight = (int)((float)brewTime / brewMax * maxBrewHeight);
         if (brewHeight > 0) {
            int barX = xo + 112;
            int barTopY = yo + 16;
            int fullHeight = 54;
            int drawHeight = (int)((float)brewTime / brewMax * fullHeight);
            int srcY = 0 + (fullHeight - drawHeight);
            int destY = barTopY + (fullHeight - drawHeight);
            graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, barX, destY, 176.0F, (float)srcY, 16, drawHeight, 256, 256);
         }

         int fuelUses = menu.getFuelUses();
         int fuelMax = menu.getFuelMax();
         if (fuelMax > 0 && fuelUses > 0) {
            int barX = xo + 17;
            int barTopY = yo + 35;
            int fullFuelH = 16;
            int drawH = (int)((float)fuelUses / fuelMax * fullFuelH);
            if (drawH > 0) {
               int srcY = 0 + (fullFuelH - drawH);
               int destY = barTopY + (fullFuelH - drawH);
               graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, barX, destY, 192.0F, (float)srcY, 16, drawH, 256, 256);
            }
         }
      }
   }
}
