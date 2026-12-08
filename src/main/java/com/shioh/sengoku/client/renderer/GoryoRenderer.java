package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.GoryoModel;
import com.shioh.sengoku.entity.GoryoEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

@Environment(EnvType.CLIENT)
public class GoryoRenderer extends SengokuMobRenderer<GoryoEntity, GoryoModel> {
   private static final Identifier GORYO_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/goryo.png");
   private static final Identifier GORYO_ELITE_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/goryo_elite.png");
   private static final double SENGOKU_ELITE_HEALTH_THRESHOLD = 49.9;

   public GoryoRenderer(Context context) {
      super(context, new GoryoModel(context.bakeLayer(GoryoModel.LAYER_LOCATION)), 0.5F);
      this.addLayer(new ItemInHandLayer(this));
      this.addLayer(new GoryoTranslucentLayer(this, context.getModelSet()));
   }

   public Identifier getTextureLocation(GoryoEntity entity) {
      return entity.getAttributeValue(Attributes.MAX_HEALTH) >= 49.9 ? GORYO_ELITE_TEXTURE : GORYO_TEXTURE;
   }

   @Override
   protected void scale(GoryoEntity entity, PoseStack poseStack, float partialTickTime) {
      if (entity.getAttributeValue(Attributes.MAX_HEALTH) >= 49.9) {
         poseStack.scale(1.08F, 1.08F, 1.08F);
      }
   }

   @Override
   protected RenderType getRenderType(SengokuRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
      Identifier texture = this.getTextureLocation(state);
      return RenderTypes.entityTranslucent(texture);
   }
}
