package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.WarlordModel;
import com.shioh.sengoku.entity.WarlordEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;

@Environment(EnvType.CLIENT)
public class WarlordItemLayer extends ItemInHandLayer<SengokuRenderState, WarlordModel> {
   public WarlordItemLayer(RenderLayerParent<SengokuRenderState, WarlordModel> parent) {
      super(parent);
   }

   @Override
   public void submit(
      PoseStack poseStack,
      SubmitNodeCollector collector,
      int light,
      SengokuRenderState state,
      float netHeadYaw,
      float headPitch
   ) {
      try {
         if (state != null && state.entity instanceof WarlordEntity warlord && !warlord.isActive()) {
            return;
         }
      } catch (Throwable ignored) {}

      super.submit(poseStack, collector, light, state, netHeadYaw, headPitch);
   }
}
