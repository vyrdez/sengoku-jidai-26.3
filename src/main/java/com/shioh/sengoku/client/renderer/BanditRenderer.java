package com.shioh.sengoku.client.renderer;

import com.shioh.sengoku.entity.BanditEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class BanditRenderer extends SengokuIllagerRenderer<BanditEntity> {
   private static final Identifier BANDIT_BASE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/bandit.png");

   public BanditRenderer(Context context) {
      super(context, new IllagerModel<>(context.bakeLayer(ModelLayers.VINDICATOR)), 0.5F);
      this.addLayer(new ItemInHandLayer<>(this));
   }

   @Override
   public Identifier getTextureLocation(BanditEntity entity) {
      return BANDIT_BASE;
   }

   @Override
   protected boolean shouldShowName(BanditEntity entity, double d) {
      return entity.hasCustomName() && this.entityRenderDispatcher.crosshairPickEntity == entity;
   }
}
