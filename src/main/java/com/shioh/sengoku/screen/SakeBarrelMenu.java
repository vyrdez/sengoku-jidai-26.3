package com.shioh.sengoku.screen;

import com.shioh.sengoku.block.entity.SakeBarrelEntity;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.item.FermentedSakeItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SakeBarrelMenu extends AbstractContainerMenu {
   private final SakeBarrelEntity barrel;

   public SakeBarrelMenu(int id, Inventory playerInventory, SakeBarrelEntity barrel) {
      super(MenuType.GENERIC_9x3, id);
      this.barrel = barrel;

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            int index = col + row * 9;
            this.addSlot(new Slot(barrel, index, 8 + col * 18, 18 + row * 18) {
               public int getMaxStackSize() {
                  ItemStack stack = this.getItem();
                  return stack != null && !stack.isEmpty() && stack.getItem() instanceof FermentedSakeItem ? 1 : super.getMaxStackSize();
               }

               public boolean mayPlace(ItemStack stack) {
                  return true;
               }

               public int getMaxStackSize(ItemStack stack) {
                  return stack != null && !stack.isEmpty() && stack.getItem() instanceof FermentedSakeItem ? 1 : super.getMaxStackSize(stack);
               }
            });
         }
      }

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
      }
   }

   public boolean stillValid(Player player) {
      return stillValid(ContainerLevelAccess.create(this.barrel.getLevel(), this.barrel.getBlockPos()), player, TansuBlockReg.SAKE_BARREL);
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack stackInSlot = slot.getItem();
         itemstack = stackInSlot.copy();
         int containerSlots = 27;
         if (index < containerSlots) {
            if (!this.moveItemStackTo(stackInSlot, containerSlots, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(stackInSlot, 0, containerSlots, false)) {
            return ItemStack.EMPTY;
         }

         if (stackInSlot.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }
      }

      return itemstack;
   }
}
