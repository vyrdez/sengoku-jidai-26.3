package com.shioh.sengoku.mixin;

import com.mojang.datafixers.kinds.OptionalBox.Mu;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.InteractWithDoor;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoubleDoorBlock;
import net.minecraft.world.level.block.TripleDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(InteractWithDoor.class)
public abstract class InteractWithDoorMixin {
   @Shadow
   private static Optional<Set<GlobalPos>> rememberDoorToClose(
      MemoryAccessor<Mu, Set<GlobalPos>> doorsToClose, Optional<Set<GlobalPos>> doorPositions, ServerLevel level, BlockPos pos
   ) {
      throw new AssertionError();
   }

   private static boolean isMobInteractableDoor(BlockState state) {
      Block b = state.getBlock();
      return state.is(BlockTags.MOB_INTERACTABLE_DOORS) && (b instanceof DoorBlock || b instanceof DoubleDoorBlock || b instanceof TripleDoorBlock)
         || b instanceof DoubleDoorBlock
         || b instanceof TripleDoorBlock;
   }

   private static boolean isOpenGeneric(BlockState state) {
      Block b = state.getBlock();
      if (b instanceof DoorBlock door) {
         return door.isOpen(state);
      } else if (b instanceof DoubleDoorBlock dd) {
         return dd.isOpen(state);
      } else {
         return b instanceof TripleDoorBlock ? (Boolean)state.getValue(TripleDoorBlock.OPEN) : false;
      }
   }

   private static boolean isOpenAt(ServerLevel level, BlockPos pos, BlockState state) {
      Block b = state.getBlock();
      if (b instanceof TripleDoorBlock) {
         BlockPos middleLower = normalizeDoorPos(level, pos, state);
         if (middleLower == null) {
            return isOpenGeneric(state);
         }

         BlockState middle = level.getBlockState(middleLower);
         Direction facing = (Direction)middle.getValue(TripleDoorBlock.FACING);
         BlockPos leftLower = middleLower.relative(facing.getCounterClockWise());
         BlockPos rightLower = middleLower.relative(facing.getClockWise());
         BlockState left = level.getBlockState(leftLower);
         BlockState right = level.getBlockState(rightLower);
         return middle.getBlock() instanceof TripleDoorBlock && (Boolean)middle.getValue(TripleDoorBlock.OPEN)
            || left.getBlock() instanceof TripleDoorBlock && (Boolean)left.getValue(TripleDoorBlock.OPEN)
            || right.getBlock() instanceof TripleDoorBlock && (Boolean)right.getValue(TripleDoorBlock.OPEN);
      } else {
         return isOpenGeneric(state);
      }
   }

   private static void setOpenGeneric(@Nullable LivingEntity actor, ServerLevel level, BlockState state, BlockPos pos, boolean open) {
      Block b = state.getBlock();
      if (b instanceof DoorBlock door) {
         door.setOpen(actor, level, state, pos, open);
      } else if (b instanceof DoubleDoorBlock dd) {
         dd.setOpen(actor, level, state, pos, open);
      } else if (b instanceof TripleDoorBlock td) {
         td.setOpenAll(actor, level, pos, state, open);
      }
   }

   @Nullable
   private static BlockPos normalizeDoorPos(ServerLevel level, BlockPos pos, BlockState state) {
      if (state.getBlock() instanceof DoubleDoorBlock) {
         DoubleBlockHalf half = (DoubleBlockHalf)state.getValue(DoubleDoorBlock.HALF);
         BlockPos lower = half == DoubleBlockHalf.LOWER ? pos : pos.below();
         BlockState lowerState = level.getBlockState(lower);

         try {
            if (lowerState.getBlock() instanceof DoubleDoorBlock && (Boolean)lowerState.getValue(DoubleDoorBlock.SIDE)) {
               return lower;
            }
         } catch (Exception var12) {
         }

         try {
            Direction facing = (Direction)lowerState.getValue(DoubleDoorBlock.FACING);
            BlockPos left = lower.relative(facing.getCounterClockWise());
            BlockPos right = lower.relative(facing.getClockWise());
            BlockState ls = level.getBlockState(left);
            BlockState rs = level.getBlockState(right);
            if (ls.getBlock() instanceof DoubleDoorBlock && (Boolean)ls.getValue(DoubleDoorBlock.SIDE)) {
               return left;
            }

            if (rs.getBlock() instanceof DoubleDoorBlock && (Boolean)rs.getValue(DoubleDoorBlock.SIDE)) {
               return right;
            }
         } catch (Exception var11) {
         }

         return lower;
      } else if (state.getBlock() instanceof TripleDoorBlock) {
         DoubleBlockHalf half = (DoubleBlockHalf)state.getValue(TripleDoorBlock.HALF);
         BlockPos candidate = half == DoubleBlockHalf.LOWER ? pos : pos.below();
         BlockState candState = level.getBlockState(candidate);
         if (candState.getBlock() instanceof TripleDoorBlock
            && candState.getValue(TripleDoorBlock.PART) == TripleDoorBlock.Part.MIDDLE
            && candState.getValue(TripleDoorBlock.HALF) == DoubleBlockHalf.LOWER) {
            return candidate;
         }

         for (Direction d : Plane.HORIZONTAL) {
            BlockPos p = candidate.relative(d);
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof TripleDoorBlock
               && s.getValue(TripleDoorBlock.PART) == TripleDoorBlock.Part.MIDDLE
               && s.getValue(TripleDoorBlock.HALF) == DoubleBlockHalf.LOWER) {
               return p;
            }
         }

         return null;
      } else {
         return pos;
      }
   }

   @Overwrite
   public static BehaviorControl<LivingEntity> create() {
      MutableObject<Node> lastNode = new MutableObject(null);
      MutableInt cooldown = new MutableInt(0);
      return BehaviorBuilder.create(
         instance -> instance.group(
               instance.present(MemoryModuleType.PATH),
               instance.registered(MemoryModuleType.DOORS_TO_CLOSE),
               instance.registered(MemoryModuleType.NEAREST_LIVING_ENTITIES)
            )
            .apply(
               instance,
               (pathMem, doorsToCloseMem, nearestMem) -> (serverLevel, living, time) -> {
                  Path path = (Path)instance.get(pathMem);
                  Optional<Set<GlobalPos>>[] doorsToCloseRef = new Optional[]{instance.tryGet(doorsToCloseMem)};
                  if (!path.notStarted() && !path.isDone()) {
                     if (Objects.equals(lastNode.getValue(), path.getNextNode())) {
                        cooldown.setValue(20);
                     } else if (cooldown.decrementAndGet() > 0) {
                        return false;
                     }

                     lastNode.setValue(path.getNextNode());
                     Node prev = path.getPreviousNode();
                     Node next = path.getNextNode();
                     Function<BlockPos, BlockPos> toCanonical = p -> {
                        BlockState s = serverLevel.getBlockState(p);
                        return !isMobInteractableDoor(s) ? null : normalizeDoorPos(serverLevel, p, s);
                     };
                     BlockPos canonicalPrev = toCanonical.apply(prev.asBlockPos());
                     BlockPos canonicalNext = toCanonical.apply(next.asBlockPos());
                     Set<BlockPos> openedThisTick = new HashSet<>();

                     try {
                        for (BlockPos center : List.of(prev.asBlockPos(), next.asBlockPos())) {
                           for (int dx = -1; dx <= 1; dx++) {
                              for (int dz = -1; dz <= 1; dz++) {
                                 for (int dy = 0; dy >= -1; dy--) {
                                    BlockPos check = center.offset(dx, dy, dz);
                                    BlockState st0 = serverLevel.getBlockState(check);
                                    if (st0.getBlock() instanceof TripleDoorBlock) {
                                       BlockPos canon = normalizeDoorPos(serverLevel, check, st0);
                                       if (canon == null) {
                                          for (int sx = -1; sx <= 1 && canon == null; sx++) {
                                             for (int sz = -1; sz <= 1 && canon == null; sz++) {
                                                for (int sy = 0; sy >= -1 && canon == null; sy--) {
                                                   BlockPos c2 = check.offset(sx, sy, sz);
                                                   BlockState s2 = serverLevel.getBlockState(c2);
                                                   if (s2.getBlock() instanceof TripleDoorBlock) {
                                                      try {
                                                         if (s2.getValue(TripleDoorBlock.PART) == TripleDoorBlock.Part.MIDDLE
                                                            && s2.getValue(TripleDoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                                                            canon = c2;
                                                         }
                                                      } catch (Exception var33) {
                                                      }
                                                   }
                                                }
                                             }
                                          }
                                       }

                                       if (canon != null && openedThisTick.add(canon)) {
                                          BlockState st = serverLevel.getBlockState(canon);
                                          boolean wasOpen = isOpenAt(serverLevel, canon, st);
                                          if (!wasOpen) {
                                             setOpenGeneric(living, serverLevel, st, canon, true);
                                             BlockState stAfter = serverLevel.getBlockState(canon);
                                             boolean var49 = isOpenAt(serverLevel, canon, stAfter);
                                          }

                                          if (canon.equals(canonicalPrev) || canon.equals(canonicalNext)) {
                                             doorsToCloseRef[0] = rememberDoorToClose(doorsToCloseMem, doorsToCloseRef[0], serverLevel, canon);
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     } catch (Exception var34) {
                     }

                     BiConsumer<BlockPos, Boolean> consider = (pos, allowRemember) -> {
                        BlockState st0x = serverLevel.getBlockState(pos);
                        if (isMobInteractableDoor(st0x)) {
                           BlockPos canonx = normalizeDoorPos(serverLevel, pos, st0x);
                           if (canonx == null && st0x.getBlock() instanceof TripleDoorBlock) {
                              try {
                                 for (int dx = -1; dx <= 1 && canonx == null; dx++) {
                                    for (int dz = -1; dz <= 1 && canonx == null; dz++) {
                                       for (int dyx = 0; dyx >= -1 && canonx == null; dyx--) {
                                          BlockPos checkx = pos.offset(dx, dyx, dz);
                                          BlockState s2x = serverLevel.getBlockState(checkx);
                                          if (s2x.getBlock() instanceof TripleDoorBlock) {
                                             try {
                                                if (s2x.getValue(TripleDoorBlock.PART) == TripleDoorBlock.Part.MIDDLE
                                                   && s2x.getValue(TripleDoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                                                   canonx = checkx;
                                                }
                                             } catch (Exception var17x) {
                                             }
                                          }
                                       }
                                    }
                                 }
                              } catch (Exception var18) {
                              }
                           }

                           if (canonx != null) {
                              if (openedThisTick.add(canonx)) {
                                 BlockState stx = serverLevel.getBlockState(canonx);
                                 boolean wasOpenx = isOpenAt(serverLevel, canonx, stx);
                                 if (!wasOpenx) {
                                    setOpenGeneric(living, serverLevel, stx, canonx, true);
                                    BlockState stAfterx = serverLevel.getBlockState(canonx);
                                    boolean var22x = isOpenAt(serverLevel, canonx, stAfterx);
                                 }

                                 if (allowRemember && (canonx.equals(canonicalPrev) || canonx.equals(canonicalNext))) {
                                    doorsToCloseRef[0] = rememberDoorToClose(doorsToCloseMem, doorsToCloseRef[0], serverLevel, canonx);
                                 }
                              }
                           }
                        }
                     };
                     BlockPos prevPos = prev.asBlockPos();
                     consider.accept(prevPos, true);

                     for (Direction d : Plane.HORIZONTAL) {
                        consider.accept(prevPos.relative(d), false);
                     }

                     consider.accept(prevPos.above(), false);

                     for (Direction d : Plane.HORIZONTAL) {
                        consider.accept(prevPos.above().relative(d), false);
                     }

                     BlockPos nextPos = next.asBlockPos();
                     consider.accept(nextPos, true);

                     for (Direction d : Plane.HORIZONTAL) {
                        consider.accept(nextPos.relative(d), false);
                     }

                     consider.accept(nextPos.above(), false);

                     for (Direction d : Plane.HORIZONTAL) {
                        consider.accept(nextPos.above().relative(d), false);
                     }

                     doorsToCloseRef[0].ifPresent(set -> closeDoorsThatIHaveOpenedOrPassedThrough(serverLevel, living, prev, next, (Set<GlobalPos>)set, instance.tryGet(nearestMem)));
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }

   @Overwrite
   public static void closeDoorsThatIHaveOpenedOrPassedThrough(
      ServerLevel level,
      LivingEntity entity,
      @Nullable Node previous,
      @Nullable Node next,
      Set<GlobalPos> doorPositions,
      Optional<List<LivingEntity>> nearestLivingEntities
   ) {
      Function<BlockPos, BlockPos> findCanonicalNear = p -> {
         BlockPos[] checks = new BlockPos[]{
            p, p.north(), p.south(), p.east(), p.west(), p.above(), p.above().north(), p.above().south(), p.above().east(), p.above().west()
         };

         for (BlockPos c : checks) {
            BlockState s = level.getBlockState(c);
            if (isMobInteractableDoor(s)) {
               BlockPos canon = normalizeDoorPos(level, c, s);
               if (canon != null) {
                  return canon;
               }
            }
         }

         return null;
      };
      BlockPos canonicalPrev = previous != null ? findCanonicalNear.apply(previous.asBlockPos()) : null;
      BlockPos canonicalNext = next != null ? findCanonicalNear.apply(next.asBlockPos()) : null;
      Iterator<GlobalPos> iterator = doorPositions.iterator();

      while (iterator.hasNext()) {
         GlobalPos g = iterator.next();
         BlockPos doorPos = g.pos();
         boolean isCurrent = canonicalPrev != null && canonicalPrev.equals(doorPos) || canonicalNext != null && canonicalNext.equals(doorPos);
         if (!isCurrent) {
            if (g.dimension() == level.dimension() && doorPos.closerToCenterThan(entity.position(), 3.0)) {
               BlockState state = level.getBlockState(doorPos);
               if (!isMobInteractableDoor(state)) {
                  iterator.remove();
               } else if (!isOpenGeneric(state)) {
                  iterator.remove();
               } else if (areOtherMobsComingThroughDoor(entity, doorPos, nearestLivingEntities)) {
                  iterator.remove();
               } else {
                  setOpenGeneric(entity, level, state, doorPos, false);
                  iterator.remove();
               }
            } else {
               iterator.remove();
            }
         }
      }
   }

   private static boolean areOtherMobsComingThroughDoor(LivingEntity entity, BlockPos pos, Optional<List<LivingEntity>> nearest) {
      return nearest.isEmpty()
         ? false
         : nearest.get()
            .stream()
            .filter(other -> other.getType() == entity.getType())
            .filter(other -> pos.closerToCenterThan(other.position(), 2.0))
            .anyMatch(other -> isMobComingThroughDoor(other.getBrain(), pos));
   }

   private static boolean isMobComingThroughDoor(Brain<?> brain, BlockPos pos) {
      if (!brain.hasMemoryValue(MemoryModuleType.PATH)) {
         return false;
      }

      Path path = (Path)brain.getMemory(MemoryModuleType.PATH).get();
      if (path.isDone()) {
         return false;
      }

      Node prev = path.getPreviousNode();
      if (prev == null) {
         return false;
      }

      Node next = path.getNextNode();
      return pos.equals(prev.asBlockPos()) || pos.equals(next.asBlockPos());
   }
}
