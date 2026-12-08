package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.entity.ShinobiLordEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class ShinobiLordRenderer extends IllagerRenderer<ShinobiLordEntity, ShinobiLordRenderer.ShinobiLordRenderState> {
   private static final Identifier SHINOBI_LORD_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/shinobi_lord.png");
   private static final Identifier SHINOBI_LORD_ENRAGED_TEXTURE = Identifier.fromNamespaceAndPath(
      "sengoku", "textures/entity/shinobi_lord_enraged.png"
   );

   public static class ShinobiLordRenderState extends IllagerRenderState {
      public boolean isPhaseTwo;
   }

   public ShinobiLordRenderer(Context context) {
      super(context, new IllagerModel<>(context.bakeLayer(ModelLayers.VINDICATOR)), 0.5F);
      this.addLayer(new ItemInHandLayer<>(this));
   }

   @Override
   public ShinobiLordRenderState createRenderState() {
      return new ShinobiLordRenderState();
   }

   @Override
   public void extractRenderState(ShinobiLordEntity entity, ShinobiLordRenderState state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.isPhaseTwo = entity.isPhaseTwo();
   }

   @Override
   protected void scale(ShinobiLordRenderState state, PoseStack poseStack) {
      super.scale(state, poseStack);
      poseStack.scale(1.2F, 1.2F, 1.2F);
   }

   @Override
   public Identifier getTextureLocation(ShinobiLordRenderState state) {
      return state.isPhaseTwo ? SHINOBI_LORD_ENRAGED_TEXTURE : SHINOBI_LORD_TEXTURE;
   }
}
