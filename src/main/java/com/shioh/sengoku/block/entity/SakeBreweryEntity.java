package com.shioh.sengoku.block.entity;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.SakeBreweryBlock;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.init.TansuItemReg;
import com.shioh.sengoku.item.FermentedSakeItem;
import com.shioh.sengoku.recipes.ModSakeBrewingRecipes;
import com.shioh.sengoku.recipes.SakeBrewingRecipe;
import com.shioh.sengoku.screen.SakeBreweryMenu;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SakeBreweryEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {
   private static final int[] INGREDIENT_SLOTS = new int[]{0, 1, 2};
   private static final int BOTTLE_SLOT = 3;
   private static final int FUEL_SLOT = 4;
   private static final int OUTPUT_SLOT = 5;
   private static final int[] SLOTS_FOR_UP = new int[]{3};
   private static final int[] SLOTS_FOR_DOWN = new int[]{0, 1, 2, 5};
   private static final int[] SLOTS_FOR_SIDES = new int[]{0, 1, 2, 4};
   public static final int DATA_BREW_TIME = 0;
   public static final int DATA_FUEL_USES = 1;
   public static final int DATA_FUEL_MAX = 2;
   public static final int NUM_DATA_VALUES = 3;
   private NonNullList<ItemStack> items = NonNullList.withSize(6, ItemStack.EMPTY);
   private int brewTime;
   private int fuelUses;
   private int fuelMax;
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         if (index == 0) {
            return SakeBreweryEntity.this.brewTime;
         } else {
            return index == 1 ? SakeBreweryEntity.this.fuelUses : SakeBreweryEntity.this.fuelMax;
         }
      }

      public void set(int index, int value) {
         if (index == 0) {
            SakeBreweryEntity.this.brewTime = value;
         } else if (index == 1) {
            SakeBreweryEntity.this.fuelUses = value;
         } else if (index == 2) {
            SakeBreweryEntity.this.fuelMax = value;
         }
      }

      public int getCount() {
         return 3;
      }
   };

   public SakeBreweryEntity(BlockPos pos, BlockState state) {
      super(TansuBlockReg.SAKE_BREWERY_BLOCK_ENTITY, pos, state);
      this.items = NonNullList.withSize(6, ItemStack.EMPTY);
   }

   @NotNull
   protected Component getDefaultName() {
      return Component.translatable("container.sengoku.sake_brewery");
   }

   @NotNull
   public NonNullList<ItemStack> getItems() {
      return this.items;
   }

   protected void setItems(@NotNull NonNullList<ItemStack> items) {
      this.items = items;
   }

   public int getContainerSize() {
      return this.items.size();
   }

   public boolean isEmpty() {
      for (ItemStack stack : this.items) {
         if (!stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int slot) {
      return (ItemStack)this.items.get(slot);
   }

   public ItemStack removeItem(int slot, int amount) {
      ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
      if (!result.isEmpty()) {
         this.setChanged();
      }

      return result;
   }

   public ItemStack removeItemNoUpdate(int slot) {
      ItemStack result = ContainerHelper.takeItem(this.items, slot);
      if (!result.isEmpty()) {
         this.setChanged();
      }

      return result;
   }

   public void setItem(int slot, ItemStack stack) {
      this.items.set(slot, stack);
      if (stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      this.setChanged();
      updateBottleBits(this.level, this.worldPosition, this.getBlockState());
   }

   public boolean stillValid(Player player) {
      return this.level.getBlockEntity(this.worldPosition) != this
         ? false
         : player.distanceToSqr(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) <= 64.0;
   }

   public void clearContent() {
      this.items.clear();
   }

   public int[] getSlotsForFace(Direction side) {
      return side == Direction.DOWN ? SLOTS_FOR_DOWN : (side == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES);
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack itemStackIn, @Nullable Direction direction) {
      if (index == 3) {
         Item i = itemStackIn.getItem();
         return i == Items.POTION || i == Items.SPLASH_POTION || i == Items.LINGERING_POTION;
      }

      if (index != 4) {
         if (index == INGREDIENT_SLOTS[0]) {
            return itemStackIn.getItem() == Items.POISONOUS_POTATO;
         } else {
            return index == INGREDIENT_SLOTS[1] ? itemStackIn.getItem() == TansuItemReg.RICE_I : index == INGREDIENT_SLOTS[2];
         }
      } else {
         Item i = itemStackIn.getItem();
         return i == Items.COAL || i == Items.CHARCOAL;
      }
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      return true;
   }



   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(input, this.items);
      this.brewTime = input.getShortOr("BrewTime", (short)0);
      this.fuelUses = input.getShortOr("FuelUses", (short)0);
      this.fuelMax = input.getShortOr("FuelMax", (short)0);
   }

   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      output.putShort("BrewTime", (short)this.brewTime);
      ContainerHelper.saveAllItems(output, this.items);
      output.putShort("FuelUses", (short)this.fuelUses);
      output.putShort("FuelMax", (short)this.fuelMax);
   }

   public ContainerData getDataAccess() {
      return this.dataAccess;
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, SakeBreweryEntity be) {
      boolean dirty = false;
      boolean brewing = be.isBrewable(be.items);
      if (be.fuelUses <= 0 && brewing && canConsumeFuel((ItemStack)be.items.get(4))) {
         be.fuelUses = getFuelUses((ItemStack)be.items.get(4));
         be.fuelMax = be.fuelUses;
         if (be.fuelUses > 0) {
            ItemStack f = (ItemStack)be.items.get(4);
            f.shrink(1);
            dirty = true;

            try {
               float pitch = 0.9F + level.getRandom().nextFloat() * 0.2F;
               level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, pitch);
            } catch (Throwable var9) {
            }
         }
      }

      if (be.fuelUses > 0) {
         if (brewing) {
            be.brewTime++;
            if (be.brewTime >= 400) {
               doBrew(level, pos, be);
               be.brewTime = 0;
               dirty = true;
            }
         } else if (be.brewTime > 0) {
            be.brewTime = Math.max(0, be.brewTime - 2);
         }

         int before = be.fuelUses;
         be.fuelUses = Math.max(0, be.fuelUses - 1);
         if (be.fuelUses != before) {
            dirty = true;
         }

         if (level.getRandom().nextInt(80) == 0) {
            try {
               float p = 0.8F + level.getRandom().nextFloat() * 0.4F;
               level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6F, p);
            } catch (Throwable var8) {
            }
         }
      } else if (be.brewTime > 0) {
         be.brewTime = Math.max(0, be.brewTime - 2);
      }

      if (dirty) {
         be.setChanged();
         updateBottleBits(level, pos, state);
      }
   }

   private static boolean canConsumeFuel(ItemStack fuel) {
      if (fuel == null || fuel.isEmpty()) {
         return false;
      }
      if (fuel.has(DataComponents.COOKING_FUEL)) return true;
      Item item = fuel.getItem();
      return item == Items.COAL || item == Items.CHARCOAL;
   }

   private static int getFuelUses(ItemStack fuel) {
      if (fuel == null || fuel.isEmpty()) {
         return 0;
      }
      Item item = fuel.getItem();
      if (item == Items.COAL || item == Items.CHARCOAL) {
         return 1600;
      }
      if (fuel.has(DataComponents.COOKING_FUEL)) {
         return 1600;
      }
      return 0;
   }

   private boolean isBrewable(NonNullList<ItemStack> items) {
      ItemStack bottle = (ItemStack)items.get(3);
      if (bottle.isEmpty()) {
         return false;
      }

      for (SakeBrewingRecipe sr : ModSakeBrewingRecipes.getRecipes()) {
         SimpleContainer inv = new SimpleContainer(6);

         for (int i = 0; i < 6; i++) {
            inv.setItem(i, (ItemStack)items.get(i));
         }

         boolean m = false;

         try {
            m = sr.matches(inv, this.level);
         } catch (Throwable var12) {
            Throwable t = var12;

            try {
               sengokuFabric.LOGGER.warn("Error testing sake recipe {}: {}", sr.getId(), t.toString());
            } catch (Throwable var11) {
            }
         }

         if (m) {
            ItemStack output = sr.assemble(inv);
            ItemStack out = (ItemStack)items.get(5);
            if (out.isEmpty() || out.is(output.getItem())) {
               int outCount = out.isEmpty() ? 0 : out.getCount();
               int slotMax = getOutputSlotMax(output);
               if (outCount + output.getCount() <= slotMax) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static void doBrew(Level level, BlockPos pos, SakeBreweryEntity be) {
      NonNullList<ItemStack> items = be.items;
      ItemStack bottle = (ItemStack)items.get(3);
      boolean hasRice = false;
      int riceIdx = -1;
      boolean hasPoison = false;
      int poisonIdx = -1;

      for (int idx : INGREDIENT_SLOTS) {
         ItemStack s = (ItemStack)items.get(idx);
         if (!s.isEmpty()) {
            if (!hasRice && s.getItem() == TansuItemReg.RICE_I) {
               hasRice = true;
            } else if (!hasPoison && s.getItem() == Items.POISONOUS_POTATO) {
               hasPoison = true;
            }
         }
      }

      for (SakeBrewingRecipe sr : ModSakeBrewingRecipes.getRecipes()) {
         SimpleContainer inv = new SimpleContainer(6);

         for (int i = 0; i < 6; i++) {
            inv.setItem(i, (ItemStack)items.get(i));
         }

         if (sr.matches(inv, level)) {
            ItemStack output = sr.assemble(inv);
            ItemStack out = (ItemStack)items.get(5);
            if (out.isEmpty() || out.is(output.getItem())) {
               int outCount = out.isEmpty() ? 0 : out.getCount();
               int slotMax = getOutputSlotMax(output);
               if (outCount + output.getCount() <= slotMax) {
                  if (out.isEmpty()) {
                     items.set(5, output.copy());
                  } else {
                     out.setCount(outCount + output.getCount());
                  }

                  List<Ingredient> ingr = sr.getIngredients();

                  for (int j = 0; j < ingr.size(); j++) {
                     Ingredient ing = ingr.get(j);

                     for (int i = 0; i < 3; i++) {
                        ItemStack candidate = (ItemStack)items.get(i);
                        if (!candidate.isEmpty() && ing.test(candidate)) {
                           candidate.shrink(1);
                           break;
                        }
                     }
                  }

                  if (!bottle.isEmpty()) {
                     bottle.shrink(1);
                     if (bottle.isEmpty()) {
                        items.set(3, ItemStack.EMPTY);
                     }
                  }

                  try {
                     level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
                  } catch (Throwable var21) {
                  }

                  be.setChanged();
                  updateBottleBits(level, pos, be.getBlockState());
                  return;
               }
            }
         }
      }

      try {
         sengokuFabric.LOGGER.debug("No sake recipe matched for contents at {}", pos);
      } catch (Throwable var22) {
      }
   }

   private static int getOutputSlotMax(ItemStack stack) {
      try {
         if (stack.getItem() instanceof FermentedSakeItem) {
            return 16;
         }
      } catch (Throwable var2) {
      }

      return stack.getMaxStackSize();
   }

   private static void updateBottleBits(Level level, BlockPos pos, BlockState state) {
      if (level != null && state.getBlock() == TansuBlockReg.SAKE_BREWERY) {
         boolean[] bits = new boolean[3];
         SakeBreweryEntity be = (SakeBreweryEntity)level.getBlockEntity(pos);
         if (be != null) {
            for (int i = 0; i < 3; i++) {
               bits[i] = !((ItemStack)be.items.get(i)).isEmpty();
            }

            state = (BlockState)state.setValue(SakeBreweryBlock.HAS_BOTTLE[0], bits[0]);
            state = (BlockState)state.setValue(SakeBreweryBlock.HAS_BOTTLE[1], bits[1]);
            state = (BlockState)state.setValue(SakeBreweryBlock.HAS_BOTTLE[2], bits[2]);
            boolean lit = be.fuelUses > 0;

            try {
               state = (BlockState)state.setValue(SakeBreweryBlock.LIT, lit);
            } catch (Throwable var7) {
            }

            level.setBlock(pos, state, 3);
         }
      }
   }

   protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
      return new SakeBreweryMenu(containerId, inventory, this, this.dataAccess);
   }
}
