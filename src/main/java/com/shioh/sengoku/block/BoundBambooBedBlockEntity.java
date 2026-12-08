package com.shioh.sengoku.block;

import com.shioh.sengoku.init.GrassBedBlockReg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class BoundBambooBedBlockEntity extends BlockEntity {
   public String woodType;
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

   public BoundBambooBedBlockEntity(BlockPos pos, BlockState blockState) {
      super(GrassBedBlockReg.BOUND_BAMBOO_BED_BLOCK_ENTITY, pos, blockState);
      this.woodType = ((GrassBedBlock)blockState.getBlock()).bedWoodType;
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
