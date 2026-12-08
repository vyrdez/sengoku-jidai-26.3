package com.shioh.sengoku.mixin;

import com.shioh.sengoku.ai.FleeToHomeGoal;
import com.shioh.sengoku.entity.ShiryoEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public class VillagerAvoidMixin {
   @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At("RETURN"))
   private void addFleeToHomeGoal(CallbackInfo ci) {
      Villager self = (Villager)(Object)this;
      if (!(self instanceof ShiryoEntity)) {
         Mob mob = (Mob)(Object)this;
         ((MobAccessor)mob).getGoalSelector().addGoal(1, new FleeToHomeGoal(self));
      }
   }
}
