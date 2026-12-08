package com.shioh.sengoku.mixin.client;

import com.shioh.sengoku.client.model.SengokuTwoHandBlockPose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(IllagerModel.class)
public abstract class IllagerModelTwoHandMixin {
   @Shadow
   private ModelPart rightArm;
   @Shadow
   private ModelPart leftArm;

   @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/IllagerRenderState;)V", at = @At("TAIL"))
   private void sengoku$applyCombatTelegraphPose(IllagerRenderState state, CallbackInfo ci) {
      if (state != null && state.armPose == IllagerArmPose.ATTACKING) {
         SengokuTwoHandBlockPose.apply(this.rightArm, this.leftArm, state.mainArm);
      }
   }
}
