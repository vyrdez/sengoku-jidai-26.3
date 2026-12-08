package com.shioh.sengoku.block.entity;

import com.shioh.sengoku.block.SakeBarrel;
import com.shioh.sengoku.init.SakeItemReg;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.item.FermentedSakeItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class SakeBarrelEntity extends RandomizableContainerBlockEntity {
   private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
   private NonNullList<Integer> agingTimers = NonNullList.withSize(27, 0);
   private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      protected void onOpen(Level level, BlockPos pos, BlockState state) {
         SakeBarrelEntity.this.playSound(state, SoundEvents.BARREL_OPEN);
         SakeBarrelEntity.this.updateBlockState(state, true);
      }

      protected void onClose(Level level, BlockPos pos, BlockState state) {
         SakeBarrelEntity.this.playSound(state, SoundEvents.BARREL_CLOSE);
         SakeBarrelEntity.this.updateBlockState(state, false);
      }

      protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {
      }

      public boolean isOwnContainer(Player player) {
         return player.containerMenu instanceof ChestMenu cm ? cm.getContainer() == SakeBarrelEntity.this : false;
      }
   };
   public static final int AGING_TIME = 25000;

   public SakeBarrelEntity(BlockPos pos, BlockState state) {
      super(TansuBlockReg.SAKE_BARREL_BLOCK_ENTITY, pos, state);
   }

   public static void tick(Level level, BlockPos pos, BlockState state, SakeBarrelEntity barrel) {
      if (!level.isClientSide()) {
         for (int i = 0; i < barrel.items.size(); i++) {
            ItemStack stack = (ItemStack)barrel.items.get(i);
            if (!stack.isEmpty()) {
               if (stack.getItem() instanceof FermentedSakeItem) {
                  int time = (Integer)barrel.agingTimers.get(i) + 1;
                  barrel.agingTimers.set(i, time);
                  if (time >= 25000) {
                     Item fermented = stack.getItem();
                     Item result = SakeItemReg.SAKE_BOTTLE;
                     if (fermented == SakeItemReg.FERMENTED_SAKE_HEALING) {
                        result = SakeItemReg.SAKE_HEALING;
                     } else if (fermented == SakeItemReg.FERMENTED_SAKE_REGEN) {
                        result = SakeItemReg.SAKE_REGEN;
                     } else if (fermented == SakeItemReg.FERMENTED_SAKE_SWIFTNESS) {
                        result = SakeItemReg.SAKE_SWIFTNESS;
                     } else if (fermented == SakeItemReg.FERMENTED_SAKE_LEAPING) {
                        result = SakeItemReg.SAKE_LEAPING;
                     } else if (fermented == SakeItemReg.FERMENTED_SAKE_FIRE_RESIST) {
                        result = SakeItemReg.SAKE_FIRE_RESIST;
                     } else if (fermented == SakeItemReg.FERMENTED_SAKE_INVISIBILITY) {
                        result = SakeItemReg.SAKE_INVISIBILITY;
                     } else if (fermented == SakeItemReg.FERMENTED_SAKE_SLOW_FALLING) {
                        result = SakeItemReg.SAKE_SLOW_FALLING;
                     } else if (fermented == SakeItemReg.FERMENTED_SAKE_ABSORPTION) {
                        result = SakeItemReg.SAKE_ABSORPTION;
                     } else if (fermented == SakeItemReg.FERMENTED_SAKE_WATER_BREATHING) {
                        result = SakeItemReg.SAKE_WATER_BREATHING;
                     } else if (fermented == SakeItemReg.FERMENTED_SAKE_LUCK) {
                        result = SakeItemReg.SAKE_LUCK;
                     }

                     barrel.items.set(i, new ItemStack(result, stack.getCount()));
                     barrel.agingTimers.set(i, 0);
                     barrel.setChanged();

                     try {
                        barrel.playSound(state, SoundEvents.BREWING_STAND_BREW);
                     } catch (Throwable var17) {
                     }

                     try {
                        if (level instanceof ServerLevel server) {
                           double x = pos.getX() + 0.5;
                           double y = pos.getY() + 0.7;
                           double z = pos.getZ() + 0.5;
                           server.sendParticles(ParticleTypes.CLOUD, x, y, z, 8, 0.2, 0.2, 0.2, 0.02);
                        }
                     } catch (Throwable var16) {
                     }
                  }
               } else {
                  barrel.agingTimers.set(i, 0);
               }
            } else {
               barrel.agingTimers.set(i, 0);
            }
         }
      }
   }

   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      if (!this.trySaveLootTable(output)) {
         ContainerHelper.saveAllItems(output, this.items);
      }

      int[] timerArray = this.agingTimers.stream().mapToInt(Integer::intValue).toArray();
      output.putIntArray("AgingTimers", timerArray);
   }

   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(input)) {
         ContainerHelper.loadAllItems(input, this.items);
      }

      int[] timerArray = input.getIntArray("AgingTimers").orElse(new int[0]);
      this.agingTimers = NonNullList.withSize(this.getContainerSize(), 0);

      for (int i = 0; i < timerArray.length && i < this.agingTimers.size(); i++) {
         this.agingTimers.set(i, timerArray[i]);
      }
   }

   public int getContainerSize() {
      return 27;
   }

   @NotNull
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   public int getMaxStackSize() {
      return 1;
   }

   protected void setItems(@NotNull NonNullList<ItemStack> items) {
      this.items = items;

      for (int i = 0; i < items.size(); i++) {
         ItemStack s = (ItemStack)items.get(i);
         if (s.isEmpty()) {
            this.agingTimers.set(i, 0);
         } else if (s.getItem() instanceof FermentedSakeItem && s.getCount() > 1) {
            s.setCount(1);
         }
      }
   }

   public void setItem(int slot, ItemStack stack) {
      if (stack != null && !stack.isEmpty() && stack.getItem() instanceof FermentedSakeItem) {
         ItemStack single = stack.copy();
         single.setCount(1);
         this.items.set(slot, single);
      } else {
         this.items.set(slot, stack);
      }

      this.setChanged();
   }

   @NotNull
   protected Component getDefaultName() {
      return Component.translatable("container.sengokutansu.sake_barrel");
   }

   @NotNull
   protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
      return ChestMenu.threeRows(containerId, inventory, this);
   }

   public void startOpen(Player player) {
      if (!this.remove && !player.isSpectator()) {
         this.openersCounter.incrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState(), 5.0);
      }
   }

   public void stopOpen(Player player) {
      if (!this.remove && !player.isSpectator()) {
         this.openersCounter.decrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public void recheckOpen() {
      if (!this.remove) {
         this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public void updateBlockState(BlockState state, boolean open) {
      if (this.level != null) {
         this.level.setBlock(this.getBlockPos(), (BlockState)state.setValue(BarrelBlock.OPEN, open), 3);
      }
   }

   public void playSound(BlockState state, SoundEvent sound) {
      Vec3i vec3i = ((Direction)state.getValue(BarrelBlock.FACING)).getUnitVec3i();
      double x = this.worldPosition.getX() + 0.5 + vec3i.getX() / 2.0;
      double y = this.worldPosition.getY() + 0.5 + vec3i.getY() / 2.0;
      double z = this.worldPosition.getZ() + 0.5 + vec3i.getZ() / 2.0;
      if (this.level != null) {
         this.level.playSound(null, x, y, z, sound, SoundSource.BLOCKS, 0.5F, this.level.getRandom().nextFloat() * 0.1F + 0.9F);
      }
   }

   public SakeBarrel getBlock() {
      return this.getBlockState().getBlock() instanceof SakeBarrel barrel ? barrel : null;
   }
}
