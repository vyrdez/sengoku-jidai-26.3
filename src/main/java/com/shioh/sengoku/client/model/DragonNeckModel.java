package com.shioh.sengoku.client.model;

import com.shioh.sengoku.entity.DragonNeckEntity;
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
public class DragonNeckModel extends HierarchicalModel<DragonNeckEntity> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("sengoku", "dragon_neck"), "main");
   private final ModelPart root;

   public DragonNeckModel(ModelPart root) {
      super(root);
      this.root = root;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshDefinition = new MeshDefinition();
      PartDefinition root = meshDefinition.getRoot();
      root.addOrReplaceChild(
         "neck", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -4.0F, 16.0F, 16.0F, 48.0F), PartPose.offset(0.0F, 20.0F, 0.0F)
      );
      return LayerDefinition.create(meshDefinition, 64, 32);
   }

   

   public void setupAnim(DragonNeckEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.root().xRot = entity.getXRot() * (float) (Math.PI / 180.0);
      this.root().yRot = 0.0F;
      this.root().zRot = 0.0F;
   }
}
