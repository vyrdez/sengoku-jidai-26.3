package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shioh.sengoku.client.model.KunaiModel;
import com.shioh.sengoku.entity.KunaiEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class KunaiRenderer extends EntityRenderer<KunaiEntity, ArrowRenderState> {
   private static final Identifier KUNAI_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/projectiles/kunai.png");
   private final KunaiModel model;

   public KunaiRenderer(Context context) {
      super(context);
      this.model = new KunaiModel(context.bakeLayer(KunaiModel.LAYER_LOCATION));
   }

   @Override
   public ArrowRenderState createRenderState() {
      return new ArrowRenderState();
   }

   @Override
   public void extractRenderState(KunaiEntity entity, ArrowRenderState state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.xRot = entity.getXRot(partialTick);
      state.yRot = entity.getYRot(partialTick);
   }

   @Override
   public void submit(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
      poseStack.pushPose();
      poseStack.rotate(Axis.YP.rotationDegrees(Mth.lerp(1.0F, state.yRot, state.yRot)));
      poseStack.rotate(Axis.XP.rotationDegrees(-Mth.lerp(1.0F, state.xRot, state.xRot)));
      poseStack.translate(0.0F, -1.25F, 0.0F);
      collector.submitModel(this.model, state, poseStack, KUNAI_TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
      poseStack.popPose();
      super.submit(state, poseStack, collector, camera);
   }
}
