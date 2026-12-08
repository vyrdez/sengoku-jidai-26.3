package com.shioh.sengoku.mixin;

import com.shioh.sengoku.block.ShideBlock;
import com.shioh.sengoku.registry.SengokuBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class RabbitFootPlacementMixin {
   @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
   private void onUseOnBlock(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
      Item thisItem = (Item)(Object)this;
      if (thisItem == Items.RABBIT_FOOT || thisItem == Items.WHEAT) {
         ItemStack stack = context.getItemInHand();
         Level level = context.getLevel();
         BlockPos clickedPos = context.getClickedPos();
         Direction clickedFace = context.getClickedFace();
         Player player = context.getPlayer();
         if (clickedFace.getAxis().isHorizontal()) {
            BlockState clickedState = level.getBlockState(clickedPos);
            boolean canAttach = clickedState.isFaceSturdy(level, clickedPos, clickedFace) || !clickedState.isAir() && clickedState.isSolid();
            if (canAttach) {
               BlockPos placePos = clickedPos.relative(clickedFace);
               BlockState placeState = level.getBlockState(placePos);
               if (placeState.isAir() || placeState.canBeReplaced()) {
                  Block shideBlock = thisItem == Items.RABBIT_FOOT ? SengokuBlocks.SHIDE : SengokuBlocks.STRAW_ORNAMENT;
                  if (shideBlock != null) {
                     BlockState shideState = (BlockState)shideBlock.defaultBlockState().setValue(ShideBlock.FACING, clickedFace);
                     if (shideState.canSurvive(level, placePos)) {
                        if (!level.isClientSide()) {
                           level.setBlock(placePos, shideState, 3);
                           level.playSound(null, placePos, SoundEvents.PAINTING_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                           if (player != null && !player.isCreative()) {
                              stack.shrink(1);
                           }
                        }

                        cir.setReturnValue(InteractionResult.SUCCESS);
                     }
                  }
               }
            }
         }
      }
   }
}
