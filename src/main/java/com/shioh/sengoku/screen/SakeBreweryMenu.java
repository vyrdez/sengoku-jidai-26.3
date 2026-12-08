package com.shioh.sengoku.screen;

import com.shioh.sengoku.init.TansuItemReg;
import com.shioh.sengoku.item.FermentedSakeItem;
import com.shioh.sengoku.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SakeBreweryMenu extends AbstractContainerMenu {
   public static final int INGREDIENT_SLOT_0 = 0;
   public static final int INGREDIENT_SLOT_1 = 1;
   public static final int INGREDIENT_SLOT_2 = 2;
   public static final int BOTTLE_INPUT_SLOT = 3;
   public static final int FUEL_SLOT = 4;
   public static final int OUTPUT_SLOT = 5;
   public static final int NUM_BLOCK_SLOTS = 6;
   public static final int DATA_BREW_TIME = 0;
   public static final int DATA_FUEL_USES = 1;
   public static final int DATA_FUEL_MAX = 2;
   private final Container blockContainer;
   private final ContainerData data;

   public SakeBreweryMenu(int id, Inventory playerInventory, Container blockContainer, ContainerData data) {
      super(ModMenuTypes.SAKE_BREWERY, id);
      this.blockContainer = blockContainer;
      this.data = (ContainerData)(data == null ? new SimpleContainerData(3) : data);

      for (int i = 0; i < 3; i++) {
         int guiX = 44 + i * 22;
         int guiY = 17;
         int index = i;
         this.addSlot(new Slot(blockContainer, index, guiX, guiY) {
            public boolean mayPlace(ItemStack stack) {
               if (stack == null || stack.isEmpty()) {
                  return false;
               } else if (this.index == 0) {
                  return stack.is(Items.POISONOUS_POTATO);
               } else {
                  return this.index == 1 ? stack.is(TansuItemReg.RICE_I) : this.index == 2;
               }
            }
         });
      }

      this.addSlot(new Slot(blockContainer, 3, 17, 17) {
         public boolean mayPlace(ItemStack stack) {
            if (stack == null || stack.isEmpty()) {
               return false;
            } else {
               return stack.is(Items.GLASS_BOTTLE) ? false : stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
            }
         }

         public int getMaxStackSize() {
            return 16;
         }
      });
      this.addSlot(new Slot(blockContainer, 4, 17, 53) {
         public boolean mayPlace(ItemStack stack) {
            return stack != null && !stack.isEmpty() ? stack.is(Items.COAL) || stack.is(Items.CHARCOAL) || super.mayPlace(stack) : false;
         }
      });
      this.addSlot(new Slot(blockContainer, 5, 66, 53) {
         public boolean mayPlace(ItemStack stack) {
            return false;
         }

         public ItemStack remove(int amount) {
            ItemStack current = this.getItem();
            if (current.isEmpty()) {
               return ItemStack.EMPTY;
            } else if (current.getItem() instanceof FermentedSakeItem) {
               ItemStack single = current.copy();
               single.setCount(1);
               current.shrink(1);
               this.setChanged();
               return single;
            } else {
               return super.remove(amount);
            }
         }
      });

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
      }

      this.addDataSlots(this.data);
   }

   public ContainerData getDataAccess() {
      return this.data;
   }

   public int getBrewTime() {
      return this.data.get(0);
   }

   public int getFuelUses() {
      return this.data.get(1);
   }

   public int getFuelMax() {
      return this.data.get(2);
   }

   public SakeBreweryMenu(int id, Inventory playerInventory, FriendlyByteBuf buf) {
      this(id, playerInventory, new SimpleContainer(6), new SimpleContainerData(3));
   }

   public SakeBreweryMenu(int id, Inventory playerInventory) {
      this(id, playerInventory, new SimpleContainer(6), new SimpleContainerData(3));
   }

   public boolean stillValid(Player player) {
      return this.blockContainer.stillValid(player);
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack itemstack1 = slot.getItem();
         itemstack = itemstack1.copy();
         int blockEnd = 6;
         int playerStart = blockEnd;
         int playerEnd = blockEnd + 36;
         if (index < blockEnd) {
            if (index == 5 && itemstack1.getItem() instanceof FermentedSakeItem) {
               ItemStack single = itemstack1.copy();
               single.setCount(1);
               if (this.moveItemStackTo(single, playerStart, playerEnd, true)) {
                  itemstack1.shrink(1);
                  if (itemstack1.isEmpty()) {
                     slot.set(ItemStack.EMPTY);
                  }

                  slot.setChanged();
                  return single;
               }

               return ItemStack.EMPTY;
            }

            if (!this.moveItemStackTo(itemstack1, playerStart, playerEnd, true)) {
               return ItemStack.EMPTY;
            }
         } else {
            boolean moved = false;
            if (itemstack1.is(Items.POISONOUS_POTATO)) {
               moved = this.moveItemStackTo(itemstack1, 0, 1, false);
            } else if (itemstack1.is(TansuItemReg.RICE_I)) {
               moved = this.moveItemStackTo(itemstack1, 1, 3, false);
            } else if (itemstack1.is(Items.COAL) || itemstack1.is(Items.CHARCOAL)) {
               moved = this.moveItemStackTo(itemstack1, 4, 5, false);
            } else if (itemstack1.is(Items.POTION) || itemstack1.is(Items.SPLASH_POTION) || itemstack1.is(Items.LINGERING_POTION)) {
               moved = this.moveItemStackTo(itemstack1, 3, 4, false);
            }

            if (!moved) {
               return ItemStack.EMPTY;
            }
         }

         if (itemstack1.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (itemstack1.getCount() == itemstack.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(player, itemstack1);
      }

      return itemstack;
   }
}
