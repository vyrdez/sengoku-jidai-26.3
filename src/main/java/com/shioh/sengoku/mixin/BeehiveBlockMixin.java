package com.shioh.sengoku.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BeehiveBlock.class)
public class BeehiveBlockMixin {
   @Inject(
      method = "use(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void onUse(
      BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir
   ) {
      try {
         ItemStack stack = player.getItemInHand(hand);
         if (stack == null) {
            return;
         }

         if (stack.getItem() == Items.GLASS_BOTTLE) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
         }

         if (stack.getItem() == Items.SHEARS) {
            int honey = 0;

            try {
               honey = (Integer)state.getValue(BeehiveBlock.HONEY_LEVEL);
            } catch (Exception e) {
               return;
            }

            if (honey >= 5) {
               if (!world.isClientSide()) {
                  ItemStack drop = new ItemStack(Items.PAPER, 3);
                  ItemEntity ent = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
                  world.addFreshEntity(ent);
                  stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                  world.setBlock(pos, (BlockState)state.setValue(BeehiveBlock.HONEY_LEVEL, 0), 3);
               }

               cir.setReturnValue(InteractionResult.SUCCESS);
               return;
            }
         }
      } catch (Throwable var13) {
      }
   }
}
