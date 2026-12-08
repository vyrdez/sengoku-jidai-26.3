package com.shioh.sengoku.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrapDoorBlock.class)
public abstract class TrapDoorStiffStateMixin extends HorizontalDirectionalBlock {
   protected TrapDoorStiffStateMixin(Properties properties) {
      super(properties);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void onConstruct(CallbackInfo ci) {
      try {
         this.registerDefaultState((BlockState)this.defaultBlockState().setValue(com.shioh.sengoku.util.TrapdoorStiffProperties.STIFF, false));
      } catch (Exception var3) {
      }
   }

   @Inject(method = "createBlockStateDefinition", at = @At("HEAD"))
   private void onCreateBlockStateDefinition(Builder<Block, BlockState> builder, CallbackInfo ci) {
      builder.add(new Property[]{com.shioh.sengoku.util.TrapdoorStiffProperties.STIFF});
   }
}
