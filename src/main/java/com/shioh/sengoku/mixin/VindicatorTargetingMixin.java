package com.shioh.sengoku.mixin;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.illager.Vindicator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Vindicator.class)
public class VindicatorTargetingMixin {
   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void addClanTargeting(CallbackInfo ci) {
      Vindicator self = (Vindicator)(Object)this;
      ((MobAccessor)self)
         .getTargetSelector()
         .addGoal(
            3,
            new NearestAttackableTargetGoal(
               self,
               Mob.class,
               10,
               true,
               false,
               (entity, serverLevel) -> {
                  EntityType<?> type = entity.getType();
                  return type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "takeda_clan")))
                     || type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "satomi_clan")))
                     || type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "kobayakawa_clan")));
               }
            )
         );
   }
}
