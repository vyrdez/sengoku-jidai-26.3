package com.shioh.sengoku.screen;

import com.shioh.sengoku.block.entity.BoilingPotEntity;
import com.shioh.sengoku.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class BoilingPotMenu extends AbstractContainerMenu {
   private final BoilingPotEntity entity;
   private final Container container;
   private final ContainerData data;
   public static final int SLOT_TEA = 0;
   public static final int SLOT_WATER = 1;
   public static final int SLOT_FUEL = 2;
   public static final int SLOT_RESULT = 3;

   public BoilingPotMenu(int id, Inventory playerInv, BoilingPotEntity entity, ContainerData data) {
      super(ModMenuTypes.BOILING_POT, id);
      this.entity = entity;
      this.container = (Container)(entity != null ? entity : new SimpleContainer(4));
      this.data = (ContainerData)(data == null ? new SimpleContainerData(4) : data);
      this.addDataSlots(this.data);
      this.addSlot(new Slot(this.container, 0, 56, 17) {
         public boolean mayPlace(ItemStack stack) {
            return true;
         }
      });
      this.addSlot(new Slot(this.container, 1, 79, 17) {
         public boolean mayPlace(ItemStack stack) {
            return stack.is(Items.POTION);
         }

         public int getMaxStackSize() {
            return 16;
         }
      });
      this.addSlot(new Slot(this.container, 2, 56, 53) {
         public boolean mayPlace(ItemStack stack) {
            return stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
         }
      });
      this.addSlot(new Slot(this.container, 3, 116, 35) {
         public boolean mayPlace(ItemStack stack) {
            return false;
         }

         public void onTake(Player player, ItemStack stack) {
            super.onTake(player, stack);
            if (BoilingPotMenu.this.entity != null) {
               try {
                  BoilingPotMenu.this.entity.awardAccumulatedExperience(player);
               } catch (Throwable var4) {
               }
            }
         }
      });

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
      }
   }

   public BoilingPotEntity getEntity() {
      return this.entity;
   }

   public BoilingPotMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
      this(id, playerInv, getEntityFromBuf(playerInv, buf), new SimpleContainerData(4));
   }

   public BoilingPotMenu(int id, Inventory playerInv) {
      this(id, playerInv, null, new SimpleContainerData(4));
   }

   private static BoilingPotEntity getEntityFromBuf(Inventory playerInv, FriendlyByteBuf buf) {
      try {
         if (buf == null || buf.readableBytes() < 8) {
            return null;
         }

         BlockPos pos = buf.readBlockPos();
         if (playerInv.player != null && playerInv.player.level() != null) {
            Level level = playerInv.player.level();
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof BoilingPotEntity) {
               return (BoilingPotEntity)be;
            }
         }
      } catch (Throwable var5) {
      }

      return null;
   }

   public boolean stillValid(Player player) {
      return this.entity != null ? this.entity.stillValid(player) : true;
   }

   public int getLitTime() {
      return this.data.get(0);
   }

   public int getLitDuration() {
      return this.data.get(1);
   }

   public int getCookTime() {
      return this.data.get(2);
   }

   public int getCookTimeTotal() {
      return this.data.get(3);
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack original = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack stack = slot.getItem();
         original = stack.copy();
         int invStart = 4;
         int invEnd = this.slots.size();
         if (index < invStart) {
            if (!this.moveItemStackTo(stack, invStart, invEnd, true)) {
               return ItemStack.EMPTY;
            }

            if (index == 3 && this.entity != null) {
               try {
                  this.entity.awardAccumulatedExperience(player);
               } catch (Throwable var9) {
               }
            }
         } else if (stack.is(Items.POTION)) {
            PotionContents pc = (PotionContents)stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (!pc.is(Potions.WATER)) {
               return ItemStack.EMPTY;
            }

            if (!this.moveItemStackTo(stack, 1, 2, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!stack.is(Items.COAL) && !stack.is(Items.CHARCOAL)) {
            if (!this.moveItemStackTo(stack, 0, 1, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(stack, 2, 3, false)) {
            return ItemStack.EMPTY;
         }

         if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(player, stack);
      }

      return original;
   }
}
