package com.shioh.sengoku.recipes;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.shioh.sengoku.sengokuFabric;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public final class SakeBrewingRecipe {
   private final Identifier id;
   private final NonNullList<Ingredient> ingredients;
   private ItemStack result;
   private final Identifier resultId;
   private final int resultCount;

   public SakeBrewingRecipe(Identifier id, NonNullList<Ingredient> ingredients, ItemStack result) {
      this(id, ingredients, result, null, 1);
   }

   private SakeBrewingRecipe(Identifier id, NonNullList<Ingredient> ingredients, ItemStack result, Identifier resultId, int resultCount) {
      this.id = id;
      this.ingredients = ingredients;
      this.result = result;
      this.resultId = resultId;
      this.resultCount = resultCount;
   }

   public NonNullList<Ingredient> getIngredients() {
      return this.ingredients;
   }

   public Identifier getId() {
      return this.id;
   }

   public boolean matches(Container inv, Level world) {
      if (inv == null) {
         return false;
      }

      List<ItemStack> available = new ArrayList<>();

      for (int i = 0; i < Math.min(3, inv.getContainerSize()); i++) {
         ItemStack s = inv.getItem(i);
         if (!s.isEmpty()) {
            available.add(s.copy());
         }
      }

      for (Ingredient ing : this.ingredients) {
         boolean matched = false;

         for (int i = 0; i < available.size(); i++) {
            if (ing.test(available.get(i))) {
               ItemStack copy = available.get(i);
               copy.shrink(1);
               if (copy.isEmpty()) {
                  available.remove(i);
               } else {
                  available.set(i, copy);
               }

               matched = true;
               break;
            }
         }

         if (!matched) {
            return false;
         }
      }

      if (inv.getContainerSize() > 3) {
         ItemStack bottle = inv.getItem(3);
         return !bottle.isEmpty();
      } else {
         return true;
      }
   }

   public ItemStack assemble(Container inv) {
      if (this.result == null) {
         ItemStack built = ItemStack.EMPTY;
         if (this.resultId != null) {
            Item item = BuiltInRegistries.ITEM.getValue(this.resultId);
            if (item != null && item != Items.AIR) {
               built = new ItemStack(item, Math.max(1, this.resultCount));
            }
         }
         this.result = built.isEmpty() ? new ItemStack(Items.POTION) : built;
      }
      return this.result.copy();
   }

   public static final class Parser {
      public static SakeBrewingRecipe fromJson(Identifier id, JsonObject json) {
         JsonArray arr = json.getAsJsonArray("ingredients");
         NonNullList<Ingredient> ingredients = NonNullList.create();

         for (int i = 0; i < arr.size(); i++) {
            JsonObject o = arr.get(i).getAsJsonObject();
            if (o.has("item")) {
               String itemStr = o.get("item").getAsString();
               Identifier idr = Identifier.parse(itemStr);

               try {
                  ingredients.add(Ingredient.of(new ItemLike[]{() -> (Item)BuiltInRegistries.ITEM.getValue(idr)}));
               } catch (Throwable var11) {
                  Throwable t = var11;

                  try {
                     sengokuFabric.LOGGER.warn("Failed to create Ingredient for {}: {}", itemStr, t.toString());
                  } catch (Throwable var10) {
                  }
               }
            }
         }

         Identifier resultId = null;
         int resultCount = 1;
         if (json.has("output")) {
            JsonObject out = json.getAsJsonObject("output");
            if (out.has("item")) {
               resultId = Identifier.bySeparator(out.get("item").getAsString(), ':');
               if (out.has("count")) {
                  resultCount = out.get("count").getAsInt();
               }
            }
         }

         return new SakeBrewingRecipe(id, ingredients, null, resultId, resultCount);
      }
   }
}
