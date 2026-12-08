package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.ai.GiantChasePlayerGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Giant.class)
public class GiantAIMixin {
   @Inject(method = "<init>", at = @At("TAIL"))
   private void addBuffedAI(EntityType<? extends Giant> entityType, Level world, CallbackInfo ci) {
      Giant giant = (Giant)(Object)this;
      MobAccessor accessor = (MobAccessor)giant;
      accessor.getGoalSelector().getAvailableGoals().clear();
      accessor.getTargetSelector().getAvailableGoals().clear();
      accessor.getGoalSelector().addGoal(1, new MeleeAttackGoal(giant, 1.2, false));
      accessor.getGoalSelector().addGoal(2, new GiantChasePlayerGoal(giant));
      accessor.getGoalSelector().addGoal(3, new WaterAvoidingRandomStrollGoal(giant, 1.0));
      accessor.getGoalSelector().addGoal(4, new LookAtPlayerGoal(giant, Player.class, 8.0F));
      accessor.getGoalSelector().addGoal(5, new RandomLookAroundGoal(giant));
      accessor.getTargetSelector()
         .addGoal(
            1,
            new NearestAttackableTargetGoal(
               giant, Player.class, 10, true, false, (entity, serverLevel) -> !(entity instanceof Player p) ? false : !p.isSpectator() && !p.isCreative()
            )
         );
      accessor.getTargetSelector().addGoal(2, new HurtByTargetGoal(giant, new Class[0]));
      giant.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(16.0);
      giant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.35);
      giant.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(60.0);
   }
}
