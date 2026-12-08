package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.GoryoModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

@Environment(EnvType.CLIENT)
public class GoryoTranslucentLayer extends RenderLayer<SengokuRenderState, GoryoModel> {
   private static final Identifier GORYO_OUTER_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/goryo_outer.png");
   private static final Identifier GORYO_OUTER_ELITE_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/goryo_outer_elite.png");
   private final GoryoModel model;

   public GoryoTranslucentLayer(RenderLayerParent<SengokuRenderState, GoryoModel> parent, EntityModelSet modelSet) {
      super(parent);
      this.model = new GoryoModel(modelSet.bakeLayer(GoryoModel.LAYER_LOCATION));
   }

   @Override
   public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, SengokuRenderState state, float netHeadYaw, float headPitch) {
      if (state != null && state.entity != null && !state.isInvisible) {
         boolean isElite = state.entity.getAttributeValue(Attributes.MAX_HEALTH) >= 47.9 || state.entity.entityTags().contains("sengoku_elite");
         Identifier outerTexture = isElite ? GORYO_OUTER_ELITE_TEXTURE : GORYO_OUTER_TEXTURE;
         int color = (102 << 24) | 0x00FFFFFF;
         collector.order(1).submitModel(
            this.model,
            state,
            poseStack,
            net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucent(outerTexture),
            packedLight,
            net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(state, 0.0F),
            color,
            null,
            state.outlineColor
         );
      }
   }
}
