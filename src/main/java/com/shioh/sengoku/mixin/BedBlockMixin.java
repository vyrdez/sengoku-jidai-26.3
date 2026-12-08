package com.shioh.sengoku.mixin;

import com.shioh.sengoku.block.GrassBedBlock;
import com.shioh.sengoku.util.BedShapeState;
import com.shioh.sengoku.util.IBedShape;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BedBlock.class)
public abstract class BedBlockMixin extends AbstractBedBlock implements IBedShape {
   protected BedBlockMixin(Properties properties) {
      super(properties);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void injectedConstructorAtTail(DyeColor color, Properties properties, CallbackInfo ci) {
      if (shouldApply(this.getClass())) {
         this.registerDefaultState(
            (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any())
                              .setValue(PART, BedPart.FOOT))
                           .setValue(OCCUPIED, false))
                        .setValue(mBedV$NORTH, false))
                     .setValue(mBedV$EAST, false))
                  .setValue(mBedV$SOUTH, false))
               .setValue(mBedV$WEST, false)
         );
      }
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return shouldApply(this.getClass()) ? RenderShape.MODEL : super.getRenderShape(state);
   }

   public boolean skipRendering(BlockState state, BlockState neighborState, Direction face) {
      if (!shouldApply(this.getClass())) {
         return super.skipRendering(state, neighborState, face);
      }

      boolean isBoundBamboo = state.getBlock() instanceof GrassBedBlock block && block.bedWoodType.contains("grass");
      boolean isNeighbourBoundBamboo = neighborState.getBlock() instanceof GrassBedBlock neighbor && neighbor.bedWoodType.contains("grass");
      boolean isHeightMatch;
      if (neighborState.getBlock() instanceof BedBlock) {
         if ((BedShapeState.isPillowedPackActive || BedShapeState.isPillowedConnectedPackActive) && isBoundBamboo == isNeighbourBoundBamboo) {
            if (state.getValue(PART) == BedPart.FOOT) {
               isHeightMatch = true;
            } else {
               isHeightMatch = neighborState.getValue(PART) == BedPart.HEAD && state.getValue(FACING) == neighborState.getValue(FACING);
            }
         } else {
            isHeightMatch = isBoundBamboo == isNeighbourBoundBamboo;
         }
      } else {
         isHeightMatch = false;
      }

      return face.getAxis() != Axis.Y && isHeightMatch;
   }

   public void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      if (shouldApply(this.getClass())) {
         builder.add(new Property[]{FACING, PART, OCCUPIED, mBedV$NORTH, mBedV$EAST, mBedV$SOUTH, mBedV$WEST});
      } else {
         builder.add(new Property[]{FACING, PART, OCCUPIED});
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState state,
      LevelReader level,
      ScheduledTickAccess scheduledTickAccess,
      BlockPos pos,
      Direction direction,
      BlockPos neighborPos,
      BlockState neighborState,
      RandomSource random
   ) {
      BlockState bed = super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
      if (shouldApply(this.getClass()) && bed.getBlock() instanceof BedBlock) {
         BlockState north = level.getBlockState(pos.north(1));
         BlockState east = level.getBlockState(pos.east(1));
         BlockState south = level.getBlockState(pos.south(1));
         BlockState west = level.getBlockState(pos.west(1));
         String bedWood;
         if (bed.getBlock() instanceof GrassBedBlock) {
            bedWood = ((GrassBedBlock)bed.getBlock()).bedWoodType;
         } else {
            bedWood = "oak";
         }

         if (north.getBlock() instanceof BedBlock
            && north.getValue(PART) == bed.getValue(PART)
            && north.getValue(FACING) == bed.getValue(FACING)) {
            String nWood;
            if (north.getBlock() instanceof GrassBedBlock) {
               nWood = ((GrassBedBlock)north.getBlock()).bedWoodType;
            } else {
               nWood = "oak";
            }

            bed = (BlockState)bed.setValue(mBedV$NORTH, bedWood.equals(nWood));
         } else {
            bed = (BlockState)bed.setValue(mBedV$NORTH, false);
         }

         if (east.getBlock() instanceof BedBlock && east.getValue(PART) == bed.getValue(PART) && east.getValue(FACING) == bed.getValue(FACING)) {
            String eWood;
            if (east.getBlock() instanceof GrassBedBlock) {
               eWood = ((GrassBedBlock)east.getBlock()).bedWoodType;
            } else {
               eWood = "oak";
            }

            bed = (BlockState)bed.setValue(mBedV$EAST, bedWood.equals(eWood));
         } else {
            bed = (BlockState)bed.setValue(mBedV$EAST, false);
         }

         if (south.getBlock() instanceof BedBlock
            && south.getValue(PART) == bed.getValue(PART)
            && south.getValue(FACING) == bed.getValue(FACING)) {
            String sWood;
            if (south.getBlock() instanceof GrassBedBlock) {
               sWood = ((GrassBedBlock)south.getBlock()).bedWoodType;
            } else {
               sWood = "oak";
            }

            bed = (BlockState)bed.setValue(mBedV$SOUTH, bedWood.equals(sWood));
         } else {
            bed = (BlockState)bed.setValue(mBedV$SOUTH, false);
         }

         if (west.getBlock() instanceof BedBlock && west.getValue(PART) == bed.getValue(PART) && west.getValue(FACING) == bed.getValue(FACING)) {
            String wWood;
            if (west.getBlock() instanceof GrassBedBlock) {
               wWood = ((GrassBedBlock)west.getBlock()).bedWoodType;
            } else {
               wWood = "oak";
            }

            bed = (BlockState)bed.setValue(mBedV$WEST, bedWood.equals(wWood));
         } else {
            bed = (BlockState)bed.setValue(mBedV$WEST, false);
         }
      }

      return bed;
   }

   @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
   void getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
      if (shouldApply(this.getClass())) {
         if (BedShapeState.needsToBeChecked && FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            BedShapeState.checkClientResourcepacks();
         }

         Direction direction = BedBlock.getConnectedDirection(state).getOpposite();
         if (!BedShapeState.isPillowedConnectedPackActive) {
            switch (direction) {
               case NORTH:
                  cir.setReturnValue(
                     BedShapeState.isPillowedPackActive && state.getValue(PART) == BedPart.HEAD ? NORTH_SHAPE_PILLOWED : NORTH_SHAPE
                  );
                  break;
               case EAST:
                  cir.setReturnValue(
                     BedShapeState.isPillowedPackActive && state.getValue(PART) == BedPart.HEAD ? EAST_SHAPE_PILLOWED : EAST_SHAPE
                  );
                  break;
               case SOUTH:
                  cir.setReturnValue(
                     BedShapeState.isPillowedPackActive && state.getValue(PART) == BedPart.HEAD ? SOUTH_SHAPE_PILLOWED : SOUTH_SHAPE
                  );
                  break;
               default:
                  cir.setReturnValue(
                     BedShapeState.isPillowedPackActive && state.getValue(PART) == BedPart.HEAD ? WEST_SHAPE_PILLOWED : WEST_SHAPE
                  );
            }
         } else {
            boolean n = (Boolean)state.getValue(mBedV$NORTH);
            boolean e = (Boolean)state.getValue(mBedV$EAST);
            boolean s = (Boolean)state.getValue(mBedV$SOUTH);
            boolean w = (Boolean)state.getValue(mBedV$WEST);
            if (state.getValue(PART) == BedPart.HEAD) {
               switch (direction) {
                  case NORTH:
                     cir.setReturnValue(e && w ? NORTH_SHAPE_PILLOWED_EW : (e ? NORTH_SHAPE_PILLOWED_E : (w ? NORTH_SHAPE_PILLOWED_W : NORTH_SHAPE_PILLOWED)));
                     break;
                  case EAST:
                     cir.setReturnValue(n && s ? EAST_SHAPE_PILLOWED_NS : (n ? EAST_SHAPE_PILLOWED_N : (s ? EAST_SHAPE_PILLOWED_S : EAST_SHAPE_PILLOWED)));
                     break;
                  case SOUTH:
                     cir.setReturnValue(e && w ? SOUTH_SHAPE_PILLOWED_EW : (e ? SOUTH_SHAPE_PILLOWED_E : (w ? SOUTH_SHAPE_PILLOWED_W : SOUTH_SHAPE_PILLOWED)));
                     break;
                  default:
                     cir.setReturnValue(n && s ? WEST_SHAPE_PILLOWED_NS : (n ? WEST_SHAPE_PILLOWED_N : (s ? WEST_SHAPE_PILLOWED_S : WEST_SHAPE_PILLOWED)));
               }
            } else {
               switch (direction) {
                  case NORTH:
                     cir.setReturnValue(e && w ? BASE : (e ? FLAT_SHAPE_LEG_NW : (w ? FLAT_SHAPE_LEG_NE : NORTH_SHAPE)));
                     break;
                  case EAST:
                     cir.setReturnValue(n && s ? BASE : (n ? FLAT_SHAPE_LEG_SE : (s ? FLAT_SHAPE_LEG_NE : EAST_SHAPE)));
                     break;
                  case SOUTH:
                     cir.setReturnValue(e && w ? BASE : (e ? FLAT_SHAPE_LEG_SW : (w ? FLAT_SHAPE_LEG_SE : SOUTH_SHAPE)));
                     break;
                  default:
                     cir.setReturnValue(n && s ? BASE : (n ? FLAT_SHAPE_LEG_SW : (s ? FLAT_SHAPE_LEG_NW : WEST_SHAPE)));
               }
            }
         }
      }
   }

   @NotNull
   public SoundType getSoundType(BlockState state) {
      if (shouldApply(this.getClass())) {
         return state.getValue(PART) == BedPart.HEAD ? SoundType.WOOL : this.soundType;
      } else {
         return super.getSoundType(state);
      }
   }

   @Unique
   private static boolean shouldApply(Object thisClass) {
      return thisClass.equals(BedBlock.class) || thisClass.equals(GrassBedBlock.class);
   }
}
