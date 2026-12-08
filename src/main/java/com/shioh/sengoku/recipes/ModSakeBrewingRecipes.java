package com.shioh.sengoku.recipes;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shioh.sengoku.sengokuFabric;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.resources.Identifier;

public final class ModSakeBrewingRecipes {
   private static final List<SakeBrewingRecipe> RECIPES = new ArrayList<>();
   private static final String[] FILES = new String[]{
      "fermented_sake.json",
      "fermented_sake_healing.json",
      "fermented_sake_regen.json",
      "fermented_sake_swiftness.json",
      "fermented_sake_leaping.json",
      "fermented_sake_fire_resistance.json",
      "fermented_sake_invisibility.json",
      "fermented_sake_slow_falling.json",
      "fermented_sake_absorption.json",
      "fermented_sake_water_breathing.json",
      "fermented_sake_luck.json"
   };

   private ModSakeBrewingRecipes() {
   }

   public static void load() {
      RECIPES.clear();

      for (String file : FILES) {
         String path = "data/sengoku/sake_brewing/" + file;

         try (InputStream is = ModSakeBrewingRecipes.class.getClassLoader().getResourceAsStream(path)) {
            if (is != null) {
               String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);
               JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
               Identifier id = Identifier.bySeparator("sengoku:" + file.replaceFirst("\\.json$", ""), ':');
               SakeBrewingRecipe recipe = SakeBrewingRecipe.Parser.fromJson(id, obj);
               RECIPES.add(recipe);
               sengokuFabric.LOGGER.info("Loaded sake recipe {} from {}", id, path);
            } else {
               sengokuFabric.LOGGER.debug("Sake recipe resource not found: {}", path);
            }
         } catch (Exception e) {
            sengokuFabric.LOGGER.warn("Failed to load sake recipe {}: {}", path, e.toString());
         }
      }

      try {
         RECIPES.sort(Comparator.comparingInt(r -> -r.getIngredients().size()));
         sengokuFabric.LOGGER.info("Sake recipes loaded (ordered): {}", RECIPES.stream().map(r -> r.getId().toString()).toList());
      } catch (Throwable var10) {
      }
   }

   public static List<SakeBrewingRecipe> getRecipes() {
      return Collections.unmodifiableList(RECIPES);
   }
}
