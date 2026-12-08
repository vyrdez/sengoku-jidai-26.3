package com.shioh.sengoku.mixin;

import com.shioh.sengoku.ai.AvoidShideGoal;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class YokaiAvoidShideMixin {
   @Shadow
   @Final
   protected GoalSelector goalSelector;
   private static final TagKey<EntityType<?>> YOKAI_TAG = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("minecraft:yokai"));
   private static final int SHIDE_AVOID_SEARCH_RANGE = 16;
   private boolean shideGoalAdded = false;

   @Inject(method = "registerGoals", at = @At("TAIL"))
   protected void addShideAvoidance(CallbackInfo ci) {
      this.shideGoalAdded = true;
      Mob self = (Mob)(Object)this;
      if (self instanceof PathfinderMob pathfinderMob && self.getType().builtInRegistryHolder().is(YOKAI_TAG)) {
         this.goalSelector.addGoal(1, new AvoidShideGoal(pathfinderMob, 1.2, 16));
      }
   }

   @Inject(method = "tick", at = @At("HEAD"))
   protected void ensureShideGoalOnTick(CallbackInfo ci) {
      if (!this.shideGoalAdded) {
         this.shideGoalAdded = true;
         Mob self = (Mob)(Object)this;
         if (self instanceof PathfinderMob pathfinderMob && self.getType().builtInRegistryHolder().is(YOKAI_TAG)) {
            this.goalSelector.addGoal(1, new AvoidShideGoal(pathfinderMob, 1.2, 16));
         }
      }
   }
}
