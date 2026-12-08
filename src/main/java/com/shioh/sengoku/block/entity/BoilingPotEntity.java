package com.shioh.sengoku.block.entity;

import com.shioh.sengoku.block.BoilingPot;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.init.TansuItemReg;
import com.shioh.sengoku.screen.BoilingPotMenu;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BoilingPotEntity extends BlockEntity implements MenuProvider, Container {
   public static final int SLOT_TEA = 0;
   public static final int SLOT_WATER = 1;
   public static final int SLOT_FUEL = 2;
   public static final int SLOT_RESULT = 3;
   private static final int SIZE = 4;
   private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
   private int litTime;
   private int litDuration;
   private int cookTime;
   private int cookTimeTotal = 200;
   private float accumulatedExperience = 0.0F;
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> BoilingPotEntity.this.litTime;
            case 1 -> BoilingPotEntity.this.litDuration;
            case 2 -> BoilingPotEntity.this.cookTime;
            case 3 -> BoilingPotEntity.this.cookTimeTotal;
            default -> 0;
         };
      }

      public void set(int index, int value) {
         if (index == 0) {
            BoilingPotEntity.this.litTime = value;
         } else if (index == 1) {
            BoilingPotEntity.this.litDuration = value;
         } else if (index == 2) {
            BoilingPotEntity.this.cookTime = value;
         } else if (index == 3) {
            BoilingPotEntity.this.cookTimeTotal = value;
         }
      }

      public int getCount() {
         return 4;
      }
   };

   public BoilingPotEntity(BlockPos pos, BlockState state) {
      super(TansuBlockReg.BOILING_POT_BLOCK_ENTITY, pos, state);
   }

   public int getContainerSize() {
      return 4;
   }

   public boolean isEmpty() {
      for (ItemStack s : this.items) {
         if (!s.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int slot) {
      return (ItemStack)this.items.get(slot);
   }

   public ItemStack removeItem(int slot, int amount) {
      ItemStack stack = (ItemStack)this.items.get(slot);
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }

      ItemStack removed = stack.split(amount);
      if (!removed.isEmpty()) {
         this.setChanged();
      }

      return removed;
   }

   public ItemStack removeItemNoUpdate(int slot) {
      ItemStack stack = (ItemStack)this.items.get(slot);
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }

      this.items.set(slot, ItemStack.EMPTY);
      return stack;
   }

   public void setItem(int slot, ItemStack stack) {
      this.items.set(slot, stack);
      this.setChanged();
   }

   public boolean stillValid(Player player) {
      return player.distanceToSqr(Vec3.atCenterOf(this.worldPosition)) <= 64.0;
   }

   public void clearContent() {
      for (int i = 0; i < this.items.size(); i++) {
         this.items.set(i, ItemStack.EMPTY);
      }
   }

   public Component getDisplayName() {
      return Component.translatable("container.boiling_pot");
   }

   public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
      return new BoilingPotMenu(id, playerInventory, this, this.getDataAccess());
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, BoilingPotEntity be) {
      boolean dirty = false;
      if (be.litTime > 0) {
         be.litTime--;
      }

      boolean hasFuel = !be.getItem(2).isEmpty();
      boolean canProcess = be.canProcess();
      if (be.litTime == 0 && hasFuel && canProcess) {
         int burn = be.getFuelBurnTime(be.getItem(2));
         if (burn > 0) {
            be.litTime = burn;
            be.litDuration = burn;
            ItemStack fuel = be.getItem(2);
            fuel.shrink(1);
            if (fuel.isEmpty()) {
               be.setItem(2, ItemStack.EMPTY);
            }

            dirty = true;
         }
      }

      if (canProcess && be.litTime > 0) {
         be.cookTime++;
         if (be.cookTime >= be.cookTimeTotal) {
            be.cookTime = 0;
            be.doProcess();
            dirty = true;
         }
      } else if (be.cookTime > 0) {
         be.cookTime = Math.max(be.cookTime - 2, 0);
      }

      if (dirty) {
         be.setChanged();
      }

      try {
         boolean isLit = (Boolean)state.getValue(BoilingPot.LIT);
         boolean shouldBeLit = be.litTime > 0;
         if (isLit != shouldBeLit) {
            level.setBlock(pos, (BlockState)state.setValue(BoilingPot.LIT, shouldBeLit), 3);
         }
      } catch (Throwable var9) {
      }
   }

   private boolean isTeaLeaf(ItemStack stack) {
      return stack.is(TansuItemReg.TEA_LEAF);
   }

   private boolean isWaterBottle(ItemStack stack) {
      if (!stack.is(Items.POTION)) {
         return false;
      }

      PotionContents pc = (PotionContents)stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
      return pc.is(Potions.WATER);
   }

   private boolean canProcess() {
      ItemStack input = this.getItem(0);
      ItemStack water = this.getItem(1);
      if (input.isEmpty()) {
         return false;
      }

      if (!water.isEmpty() && this.isTeaLeaf(input) && this.isWaterBottle(water)) {
         ItemStack result = this.getItem(3);
         if (result.isEmpty()) {
            return true;
         } else {
            return result.is(TansuItemReg.TEA_BOTTLE) ? result.getCount() < result.getMaxStackSize() : false;
         }
      } else {
         if (water.isEmpty() && this.level instanceof ServerLevel serverLevel) {
            Optional<RecipeHolder<SmokingRecipe>> recipeOpt = serverLevel
               .recipeAccess()
               .getRecipeFor(RecipeType.SMOKING, new SingleRecipeInput(input), serverLevel);
            if (recipeOpt.isPresent()) {
               ItemStack recipeResult = ((SmokingRecipe)recipeOpt.get().value()).assemble(new SingleRecipeInput(input));
               ItemStack currentResult = this.getItem(3);
               if (currentResult.isEmpty()) {
                  return true;
               }

               if (ItemStack.isSameItemSameComponents(currentResult, recipeResult)) {
                  return currentResult.getCount() + recipeResult.getCount() <= currentResult.getMaxStackSize();
               }
            }
         }

         return false;
      }
   }

   private void doProcess() {
      if (this.canProcess()) {
         ItemStack input = this.getItem(0);
         ItemStack water = this.getItem(1);
         if (!water.isEmpty() && this.isTeaLeaf(input) && this.isWaterBottle(water)) {
            ItemStack result = this.getItem(3);
            if (result.isEmpty()) {
               this.setItem(3, new ItemStack(TansuItemReg.TEA_BOTTLE));
            } else if (result.is(TansuItemReg.TEA_BOTTLE)) {
               result.grow(1);
            }

            input.shrink(1);
            if (input.isEmpty()) {
               this.setItem(0, ItemStack.EMPTY);
            }

            water.shrink(1);
            if (water.isEmpty()) {
               this.setItem(1, ItemStack.EMPTY);
            }
         } else {
            if (water.isEmpty() && this.level instanceof ServerLevel serverLevel) {
               Optional<RecipeHolder<SmokingRecipe>> recipeOpt = serverLevel
                  .recipeAccess()
                  .getRecipeFor(RecipeType.SMOKING, new SingleRecipeInput(input), serverLevel);
               if (recipeOpt.isPresent()) {
                  SmokingRecipe recipe = (SmokingRecipe)recipeOpt.get().value();
                  ItemStack recipeResult = recipe.assemble(new SingleRecipeInput(input));
                  ItemStack currentResult = this.getItem(3);
                  if (currentResult.isEmpty()) {
                     this.setItem(3, recipeResult.copy());
                  } else if (ItemStack.isSameItemSameComponents(currentResult, recipeResult)) {
                     currentResult.grow(recipeResult.getCount());
                  }

                  float exp = recipe.experience();
                  if (exp > 0.0F) {
                     this.accumulatedExperience += exp;
                  }

                  input.shrink(1);
                  if (input.isEmpty()) {
                     this.setItem(0, ItemStack.EMPTY);
                  }
               }
            }
         }
      }
   }

   public void awardAccumulatedExperience(Player player) {
      if (this.level != null && !this.level.isClientSide()) {
         int xpToGive = (int)Math.floor(this.accumulatedExperience);
         if (xpToGive > 0) {
            try {
               if (this.level instanceof ServerLevel server) {
                  ExperienceOrb.award(server, player.position(), xpToGive);
               } else {
                  player.giveExperiencePoints(xpToGive);
               }
            } catch (Throwable var5) {
            }

            this.accumulatedExperience -= xpToGive;
            this.setChanged();
         }
      }
   }

   public void dropAllContents(Level level, BlockPos pos) {
      if (level != null) {
         try {
            Containers.dropContents(level, pos, this);
         } catch (Throwable var4) {
         }
      }
   }

   private int getFuelBurnTime(ItemStack stack) {
      if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
         return 1600;
      } else {
         return stack.is(Items.BLAZE_ROD) ? 2400 : 0;
      }
   }

   public int getLitTime() {
      return this.litTime;
   }

   public int getLitDuration() {
      return this.litDuration;
   }

   public int getCookTime() {
      return this.cookTime;
   }

   public int getCookTimeTotal() {
      return this.cookTimeTotal;
   }

   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      output.putInt("LitTime", this.litTime);
      output.putInt("LitDuration", this.litDuration);
      output.putInt("CookTime", this.cookTime);
      output.putInt("CookTimeTotal", this.cookTimeTotal);
      output.putFloat("AccumXP", this.accumulatedExperience);
      ContainerHelper.saveAllItems(output, this.items);
   }

   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.litTime = input.getIntOr("LitTime", 0);
      this.litDuration = input.getIntOr("LitDuration", 0);
      this.cookTime = input.getIntOr("CookTime", 0);
      this.cookTimeTotal = input.getIntOr("CookTimeTotal", 200);
      this.accumulatedExperience = input.getFloatOr("AccumXP", 0.0F);
      ContainerHelper.loadAllItems(input, this.items);
   }

   public ContainerData getDataAccess() {
      return this.dataAccess;
   }
}
