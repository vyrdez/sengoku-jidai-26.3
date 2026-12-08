package com.shioh.sengoku.system;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class CoralProtectionSystem {
   private CoralProtectionSystem() {
   }

   public static void serverTick(ServerLevel level) {
      if (level != null) {
         if (level.dimension() == Level.END) {
            int radius = 6;
            level.getServer()
               .getPlayerList()
               .getPlayers()
               .forEach(
                  player -> {
                     if (player.level() == level) {
                        BlockPos center = player.blockPosition();
                        int minX = center.getX() - 6;
                        int maxX = center.getX() + 6;
                        int minY = Math.max(0, center.getY() - 3);
                        int maxY = Math.min(level.getMaxY() - 1, center.getY() + 3);
                        int minZ = center.getZ() - 6;
                        int maxZ = center.getZ() + 6;

                        for (int x = minX; x <= maxX; x++) {
                           for (int y = minY; y <= maxY; y++) {
                              for (int z = minZ; z <= maxZ; z++) {
                                 BlockPos pos = new BlockPos(x, y, z);
                                 BlockState state = level.getBlockState(pos);
                                 if (state.is(Blocks.DEAD_BRAIN_CORAL_BLOCK)) {
                                    level.setBlock(pos, Blocks.BRAIN_CORAL_BLOCK.defaultBlockState(), 3);
                                 } else if (state.is(Blocks.DEAD_TUBE_CORAL_BLOCK)) {
                                    level.setBlock(pos, Blocks.TUBE_CORAL_BLOCK.defaultBlockState(), 3);
                                 } else if (state.is(Blocks.DEAD_BUBBLE_CORAL_BLOCK)) {
                                    level.setBlock(pos, Blocks.BUBBLE_CORAL_BLOCK.defaultBlockState(), 3);
                                 } else if (state.is(Blocks.DEAD_FIRE_CORAL_BLOCK)) {
                                    level.setBlock(pos, Blocks.FIRE_CORAL_BLOCK.defaultBlockState(), 3);
                                 } else if (state.is(Blocks.DEAD_HORN_CORAL_BLOCK)) {
                                    level.setBlock(pos, Blocks.HORN_CORAL_BLOCK.defaultBlockState(), 3);
                                 } else if (state.is(Blocks.DEAD_BRAIN_CORAL) || state.is(Blocks.DEAD_BRAIN_CORAL_FAN)) {
                                    BlockState newState = Blocks.BRAIN_CORAL.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 } else if (state.is(Blocks.DEAD_TUBE_CORAL) || state.is(Blocks.DEAD_TUBE_CORAL_FAN)) {
                                    BlockState newState = Blocks.TUBE_CORAL.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 } else if (state.is(Blocks.DEAD_BUBBLE_CORAL) || state.is(Blocks.DEAD_BUBBLE_CORAL_FAN)) {
                                    BlockState newState = Blocks.BUBBLE_CORAL.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 } else if (state.is(Blocks.DEAD_FIRE_CORAL) || state.is(Blocks.DEAD_FIRE_CORAL_FAN)) {
                                    BlockState newState = Blocks.FIRE_CORAL.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 } else if (state.is(Blocks.DEAD_HORN_CORAL) || state.is(Blocks.DEAD_HORN_CORAL_FAN)) {
                                    BlockState newState = Blocks.HORN_CORAL.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 } else if (state.is(Blocks.DEAD_BRAIN_CORAL_WALL_FAN)) {
                                    BlockState newState = Blocks.BRAIN_CORAL_WALL_FAN.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 } else if (state.is(Blocks.DEAD_TUBE_CORAL_WALL_FAN)) {
                                    BlockState newState = Blocks.TUBE_CORAL_WALL_FAN.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 } else if (state.is(Blocks.DEAD_BUBBLE_CORAL_WALL_FAN)) {
                                    BlockState newState = Blocks.BUBBLE_CORAL_WALL_FAN.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 } else if (state.is(Blocks.DEAD_FIRE_CORAL_WALL_FAN)) {
                                    BlockState newState = Blocks.FIRE_CORAL_WALL_FAN.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 } else if (state.is(Blocks.DEAD_HORN_CORAL_WALL_FAN)) {
                                    BlockState newState = Blocks.HORN_CORAL_WALL_FAN.defaultBlockState();
                                    if (state.hasProperty(BlockStateProperties.FACING) && newState.hasProperty(BlockStateProperties.FACING)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.FACING, (Direction)state.getValue(BlockStateProperties.FACING)
                                       );
                                    }

                                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && newState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                                       newState = (BlockState)newState.setValue(
                                          BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
                                       );
                                    }

                                    level.setBlock(pos, newState, 3);
                                 }
                              }
                           }
                        }
                     }
                  }
               );
         }
      }
   }
}
