package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.illager.IllagerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin(IllagerModel.class)
public interface IllagerModelAccessor {
   @Accessor("rightArm")
   ModelPart getRightArm();

   @Accessor("leftArm")
   ModelPart getLeftArm();
}
