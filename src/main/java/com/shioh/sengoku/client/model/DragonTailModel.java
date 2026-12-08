package com.shioh.sengoku.client.model;

import com.shioh.sengoku.entity.DragonTailEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class DragonTailModel extends HierarchicalModel<DragonTailEntity> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("sengoku", "dragon_tail"), "main");
   private final ModelPart root;

   public DragonTailModel(ModelPart root) {
      super(root);
      this.root = root;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshDefinition = new MeshDefinition();
      PartDefinition root = meshDefinition.getRoot();
      root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.5F, -12.0F, 6.0F, 5.0F, 12.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
      return LayerDefinition.create(meshDefinition, 64, 32);
   }

   

   public void setupAnim(DragonTailEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.root().xRot = entity.getXRot() * (float) (Math.PI / 180.0);
      this.root().yRot = 0.0F;
      this.root().zRot = 0.0F;
   }
}
