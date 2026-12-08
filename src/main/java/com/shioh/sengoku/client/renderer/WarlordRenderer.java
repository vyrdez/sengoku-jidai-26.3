package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.client.model.WarlordModel;
import com.shioh.sengoku.entity.WarlordEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class WarlordRenderer extends SengokuMobRenderer<WarlordEntity, WarlordModel> {
   private static final Identifier WARLORD_BASE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/warlord.png");
   private static final Identifier WARLORD_ENRAGED = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/warlord_enraged.png");

   public WarlordRenderer(Context context) {
      super(context, new WarlordModel(context.bakeLayer(WarlordModel.LAYER_LOCATION)), 0.5F);
      this.addLayer(new WarlordItemLayer(this));
   }

   public Identifier getTextureLocation(WarlordEntity entity) {
      try {
         if (entity.isPhaseTwo()) {
            return WARLORD_ENRAGED;
         }
      } catch (Throwable var3) {
      }

      return WARLORD_BASE;
   }
}
