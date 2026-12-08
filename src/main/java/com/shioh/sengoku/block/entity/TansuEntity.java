package com.shioh.sengoku.block.entity;

import com.shioh.sengoku.block.Tansu;
import com.shioh.sengoku.init.TansuBlockReg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TansuEntity extends RandomizableContainerBlockEntity implements TansuEntityInterface {
   private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
   private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      protected void onOpen(Level level, BlockPos pos, BlockState state) {
         TansuEntity.this.playSound(state, SoundEvents.BARREL_OPEN);
         TansuEntity.this.updateBlockState(state, true);
      }

      protected void onClose(Level level, BlockPos pos, BlockState state) {
         TansuEntity.this.playSound(state, SoundEvents.BARREL_CLOSE);
         TansuEntity.this.updateBlockState(state, false);
      }

      protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {
      }

      public boolean isOwnContainer(Player player) {
         if (player.containerMenu instanceof ChestMenu) {
            Container container = ((ChestMenu)player.containerMenu).getContainer();
            return container == TansuEntity.this;
         } else {
            return false;
         }
      }
   };

   public TansuEntity(BlockPos blockPos, BlockState blockState) {
      super(TansuBlockReg.MORE_TANSU_BLOCK_ENTITY, blockPos, blockState);
   }

   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      if (!this.trySaveLootTable(output)) {
         ContainerHelper.saveAllItems(output, this.items);
      }
   }

   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(input)) {
         ContainerHelper.loadAllItems(input, this.items);
      }
   }

   public int getContainerSize() {
      return 27;
   }

   @NotNull
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   protected void setItems(NonNullList<ItemStack> items) {
      this.items = items;
   }

   @NotNull
   protected Component getDefaultName() {
      return Component.translatable("container.sengokutansu." + this.getBlock().tansuWoodType + "_tansu_cabinet");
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

   @Override
   public void recheckOpen() {
      if (!this.remove) {
         this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   public void updateBlockState(BlockState state, boolean open) {
      this.level.setBlock(this.getBlockPos(), (BlockState)state.setValue(BarrelBlock.OPEN, open), 3);
   }

   @Override
   public void playSound(BlockState state, SoundEvent sound) {
      Vec3i vec3i = ((Direction)state.getValue(BarrelBlock.FACING)).getUnitVec3i();
      double d = this.worldPosition.getX() + 0.5 + vec3i.getX() / 2.0;
      double e = this.worldPosition.getY() + 0.5 + vec3i.getY() / 2.0;
      double f = this.worldPosition.getZ() + 0.5 + vec3i.getZ() / 2.0;
      assert this.level != null;
      this.level.playSound(null, d, e, f, sound, SoundSource.BLOCKS, 0.5F, this.level.getRandom().nextFloat() * 0.1F + 0.9F);
   }

   public Tansu getBlock() {
      return (Tansu)this.getBlockState().getBlock();
   }
}
