package com.shioh.sengoku.registry.helper;

import com.shioh.sengoku.Constants;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;

public class Reginald {
   private final Map<ResourceKey<? extends Registry<?>>, Reggie<?>> registrars = new Object2ObjectLinkedOpenHashMap();

   public <T> Reggie<T> get(ResourceKey<? extends Registry<? super T>> key) {
      return (Reggie<T>)this.registrars.computeIfAbsent(key, Reggie::new);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public void register(Registry<?> registry) {
      Reggie<?> registrar = this.registrars.get(registry.key());
      if (registrar != null) {
         ((Reggie)registrar).registerAll(registry);
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public void registerAll() {
      for (Entry<ResourceKey<? extends Registry<?>>, Reggie<?>> entry : this.registrars.entrySet()) {
         Registry<Object> registry = (Registry<Object>)BuiltInRegistries.REGISTRY.getValue((ResourceKey)entry.getKey());
         if (registry == null) {
            Constants.LOG.error("No registry found with the key {}", entry.getKey());
         } else {
            ((Reggie)entry.getValue()).registerAll(registry);
         }
      }
   }
}
