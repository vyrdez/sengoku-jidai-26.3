package com.shioh.sengoku.registry.helper;

import com.shioh.sengoku.Constants;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class Reggie<T> {
   private final ResourceKey<? extends Registry<? extends T>> key;
   private final Map<Identifier, Supplier<? extends T>> registryEntries = new Object2ObjectLinkedOpenHashMap();

   public Reggie(ResourceKey<? extends Registry<? extends T>> key) {
      this.key = key;
   }

   public <T2 extends T> Supplier<T2> register(String path, Supplier<T2> supplier) {
      Identifier name = Constants.ID(path);
      if (this.registryEntries.containsKey(name)) {
         throw new IllegalArgumentException("<! Can't register " + name + " twice !>");
      }

      Supplier<T2> memoized = new Supplier<T2>() {
         @Nullable
         private Object cacheVal;

         @Override
         public T2 get() {
            T2 val = (T2)this.cacheVal;
            if (val == null) {
               this.cacheVal = val = supplier.get();
            }

            return val;
         }
      };
      this.registryEntries.put(name, memoized);
      return memoized;
   }

   public void registerAll(Registry<? super T> registry) {
      if (this.key == registry.key()) {
         for (Entry<Identifier, Supplier<? extends T>> entry : this.registryEntries.entrySet()) {
            Registry.register(registry, entry.getKey(), entry.getValue().get());
         }
      }
   }
}
