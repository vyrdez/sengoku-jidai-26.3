package com.shioh.sengoku.block;

import com.shioh.sengoku.util.ShojiProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class ShojiFrameVariantBlock extends ShojiFrameBlock {
   private final boolean placeAsMaxDamaged;

   public ShojiFrameVariantBlock(Properties settings) {
      this(settings, false);
   }

   public ShojiFrameVariantBlock(Properties settings, boolean placeAsMaxDamaged) {
      super(settings);
      this.placeAsMaxDamaged = placeAsMaxDamaged;
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(ShojiProperties.DAMAGED, 1)).setValue(ShojiProperties.AGED, false));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState placementState = super.getStateForPlacement(context);
      if (placementState == null) {
         return null;
      } else {
         return this.placeAsMaxDamaged ? (BlockState)placementState.setValue(ShojiProperties.DAMAGED, 3) : placementState;
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{ShojiProperties.DAMAGED, ShojiProperties.AGED});
   }

   protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (stack.getItem() == Items.SHEARS) {
         int current = (Integer)state.getValue(ShojiProperties.DAMAGED);
         if (current < 3) {
            if (!world.isClientSide()) {
               world.setBlock(pos, (BlockState)state.setValue(ShojiProperties.DAMAGED, current + 1), 3);
               stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
               world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PAINTING_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            return InteractionResult.SUCCESS;
         } else {
            return InteractionResult.PASS;
         }
      } else if (stack.getItem() == Items.PAPER) {
         int current = (Integer)state.getValue(ShojiProperties.DAMAGED);
         if (current > 1) {
            if (!world.isClientSide()) {
               world.setBlock(pos, (BlockState)state.setValue(ShojiProperties.DAMAGED, current - 1), 3);
               if (!player.isCreative()) {
                  stack.shrink(1);
               }

               world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PAINTING_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            return InteractionResult.SUCCESS;
         } else {
            return InteractionResult.PASS;
         }
      } else if (stack.getItem() == Items.DYE.yellow()) {
         if (!(Boolean)state.getValue(ShojiProperties.AGED) && !world.isClientSide()) {
            world.setBlock(pos, (BlockState)state.setValue(ShojiProperties.AGED, true), 3);
            if (!player.isCreative()) {
               stack.shrink(1);
            }

            world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PAINTING_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
         }

         return InteractionResult.SUCCESS;
      } else if (stack.getItem() == Items.DYE.white()) {
         if ((Boolean)state.getValue(ShojiProperties.AGED) && !world.isClientSide()) {
            world.setBlock(pos, (BlockState)state.setValue(ShojiProperties.AGED, false), 3);
            if (!player.isCreative()) {
               stack.shrink(1);
            }

            world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PAINTING_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }
}
