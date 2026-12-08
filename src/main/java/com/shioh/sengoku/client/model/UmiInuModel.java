package com.shioh.sengoku.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shioh.sengoku.entity.UmiInuEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class UmiInuModel extends HierarchicalModel<UmiInuEntity> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("sengoku", "umi_inu"), "main");
   private final ModelPart head;
   private final ModelPart body;
   private final ModelPart leftFin;
   private final ModelPart rightFin;
   private final ModelPart tail;

   public UmiInuModel(ModelPart root) {
      super(root);
      this.head = root.getChild("head");
      this.body = root.getChild("body");
      this.leftFin = root.getChild("left_fin");
      this.rightFin = root.getChild("right_fin");
      this.tail = root.getChild("tail");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -6.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 20).addBox(-6.0F, 0.0F, -3.0F, 12.0F, 10.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
      root.addOrReplaceChild("left_fin", CubeListBuilder.create().texOffs(48, 0).addBox(0.0F, 0.0F, -1.0F, 8.0F, 1.0F, 6.0F), PartPose.offset(6.0F, 2.0F, 0.0F));
      root.addOrReplaceChild(
         "right_fin", CubeListBuilder.create().texOffs(48, 0).mirror().addBox(-8.0F, 0.0F, -1.0F, 8.0F, 1.0F, 6.0F), PartPose.offset(-6.0F, 2.0F, 0.0F)
      );
      root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(48, 8).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 8.0F, 2.0F), PartPose.offset(0.0F, 8.0F, 3.0F));
      return LayerDefinition.create(mesh, 64, 64);
   }

   public void setupAnim(UmiInuEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
      this.head.xRot = headPitch * (float) (Math.PI / 180.0);
      float swim = ageInTicks * 0.1F;
      this.leftFin.zRot = (float)Math.sin(swim) * 0.2F;
      this.rightFin.zRot = -((float)Math.sin(swim)) * 0.2F;
      this.tail.xRot = (float)Math.sin(swim) * 0.15F;
   }

   
}
