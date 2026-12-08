package com.shioh.sengoku.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.golem.IronGolem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class IronGolemTargetClearMixin {
   private static final TagKey<EntityType<?>> TAKEDA = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("sengoku:takeda_clan"));
   private static final TagKey<EntityType<?>> SATOMI = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("sengoku:satomi_clan"));
   private static final TagKey<EntityType<?>> KOBA = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("sengoku:kobayakawa_clan"));
   private static final TagKey<EntityType<?>> RONIN = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("sengoku:ronin"));

   @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
   private void sengoku$blockClanTarget(LivingEntity target, CallbackInfo ci) {
      if (target != null) {
         Mob self = (Mob)(Object)this;
         if (self instanceof IronGolem) {
            EntityType<?> et = target.getType();
            if (et.builtInRegistryHolder().is(TAKEDA)
               || et.builtInRegistryHolder().is(SATOMI)
               || et.builtInRegistryHolder().is(KOBA)
               || et.builtInRegistryHolder().is(RONIN)) {
               ci.cancel();
            }
         }
      }
   }
}
