package com.shioh.sengoku.block;

import com.mojang.serialization.MapCodec;
import com.shioh.sengoku.block.entity.SakeBreweryEntity;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.screen.SakeBreweryMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SakeBreweryBlock extends BaseEntityBlock {
   public static final BooleanProperty[] HAS_BOTTLE = new BooleanProperty[]{
      BlockStateProperties.HAS_BOTTLE_0, BlockStateProperties.HAS_BOTTLE_1, BlockStateProperties.HAS_BOTTLE_2
   };
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   protected static final VoxelShape SHAPE = Shapes.or(Block.box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0), new VoxelShape[0]);

   public SakeBreweryBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(HAS_BOTTLE[0], false))
                  .setValue(HAS_BOTTLE[1], false))
               .setValue(HAS_BOTTLE[2], false))
            .setValue(LIT, false)
      );
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SakeBreweryEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide() ? null : createTickerHelper(type, TansuBlockReg.SAKE_BREWERY_BLOCK_ENTITY, SakeBreweryEntity::serverTick);
   }

   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      if (level.getBlockEntity(pos) instanceof SakeBreweryEntity be) {
         MenuProvider provider = new MenuProvider() {
            public Component getDisplayName() {
               return Component.translatable("container.sengoku.sake_brewery");
            }

            public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player playerx) {
               return new SakeBreweryMenu(id, playerInventory, be, be.getDataAccess());
            }
         };
         player.openMenu(provider);
         player.awardStat(Stats.INTERACT_WITH_BREWINGSTAND);
      }

      return InteractionResult.CONSUME;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      try {
         if (!(Boolean)state.getValue(LIT)) {
            return;
         }
      } catch (Throwable var14) {
      }

      double d = pos.getX() + 0.5 + (random.nextFloat() - 0.5) * 0.3;
      double e = pos.getY() + 0.65 + (random.nextFloat() - 0.5) * 0.2;
      double f = pos.getZ() + 0.5 + (random.nextFloat() - 0.5) * 0.3;
      level.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.01, 0.0);
      if (random.nextInt(5) == 0) {
         float pitch = 0.9F + random.nextFloat() * 0.2F;

         try {
            level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.7F, pitch);
         } catch (Throwable var13) {
         }
      }
   }

   protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
      BlockEntity be = level.getBlockEntity(pos);
      if (be instanceof com.shioh.sengoku.block.entity.SakeBreweryEntity brewery) {
         Containers.dropContents(level, pos, brewery.getItems());
         level.updateNeighbourForOutputSignal(pos, this);
      }
      super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
   }

   protected boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{HAS_BOTTLE[0], HAS_BOTTLE[1], HAS_BOTTLE[2], LIT});
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }
}
