package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shioh.sengoku.client.model.MaikubiModel;
import com.shioh.sengoku.entity.MaikubiEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class MaikubiRenderer extends SengokuMobRenderer<MaikubiEntity, MaikubiModel> {
   private static final Identifier MAIKUBI_TEXTURE = Identifier.fromNamespaceAndPath("sengoku", "textures/entity/maikubi.png");

   public MaikubiRenderer(Context context) {
      super(context, new MaikubiModel(context.bakeLayer(MaikubiModel.LAYER_LOCATION)), 1.0F);
   }

   public Identifier getTextureLocation(MaikubiEntity entity) {
      return MAIKUBI_TEXTURE;
   }

   protected int getBlockLightLevel(MaikubiEntity entity, BlockPos pos) {
      return 15;
   }

   protected void scale(MaikubiEntity entity, PoseStack poseStack, float partialTickTime) {
      float scale = 0.75F;
      poseStack.scale(scale, scale, scale);
   }

   
}
