package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.BanditEntity;
import com.shioh.sengoku.entity.KobayakawaSamuraiEntity;
import com.shioh.sengoku.entity.RoninEntity;
import com.shioh.sengoku.entity.SatomiSamuraiEntity;
import com.shioh.sengoku.entity.TakedaSamuraiEntity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PolarBear.class)
public class PolarBearHostilityMixin {
   @Inject(method = "registerGoals", at = @At("TAIL"))
   private void addPlayerTargetGoal(CallbackInfo ci) {
      PolarBear self = (PolarBear)(Object)this;
      ((MobAccessor)self).getTargetSelector().addGoal(1, new NearestAttackableTargetGoal(self, BanditEntity.class, true));
      ((MobAccessor)self).getTargetSelector().addGoal(1, new NearestAttackableTargetGoal(self, RoninEntity.class, true));
      ((MobAccessor)self).getTargetSelector().addGoal(1, new NearestAttackableTargetGoal(self, TakedaSamuraiEntity.class, true));
      ((MobAccessor)self).getTargetSelector().addGoal(1, new NearestAttackableTargetGoal(self, SatomiSamuraiEntity.class, true));
      ((MobAccessor)self).getTargetSelector().addGoal(1, new NearestAttackableTargetGoal(self, KobayakawaSamuraiEntity.class, true));
      ((MobAccessor)self).getTargetSelector().addGoal(2, new HurtByTargetGoal(self, new Class[0]));
      ((MobAccessor)self)
         .getTargetSelector()
         .addGoal(
            3,
            new NearestAttackableTargetGoal(
               self, Player.class, 10, true, false, (entity, serverLevel) -> !(entity instanceof Player p) ? false : !p.isSpectator() && !p.isCreative()
            )
         );
   }
}
