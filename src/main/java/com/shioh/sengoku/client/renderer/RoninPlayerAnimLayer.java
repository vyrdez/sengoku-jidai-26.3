package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.RoninModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

@Environment(EnvType.CLIENT)
public class RoninPlayerAnimLayer extends RenderLayer<SengokuRenderState, RoninModel> {
   public RoninPlayerAnimLayer(RenderLayerParent<SengokuRenderState, RoninModel> parent) {
      super(parent);
   }

   @Override
   public void submit(
      PoseStack poseStack,
      SubmitNodeCollector collector,
      int packedLight,
      SengokuRenderState state,
      float netHeadYaw,
      float headPitch
   ) {
   }
}
