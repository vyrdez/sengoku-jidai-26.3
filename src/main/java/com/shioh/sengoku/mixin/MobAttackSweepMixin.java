package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.ai.AdvancedMeleeAttackGoal;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class MobAttackSweepMixin {
   private static final TagKey<EntityType<?>> BITING_MOBS = TagKey.create(
      Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "biting_mobs")
   );
   private static final TagKey<EntityType<?>> HEAVY_MOBS = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "heavy_mobs"));

   private static boolean usesAdvancedMeleeGoal(Mob mob) {
      try {
         for (WrappedGoal wrappedGoal : ((MobAccessor)mob).getGoalSelector().getAvailableGoals()) {
            if (wrappedGoal != null && wrappedGoal.getGoal() instanceof AdvancedMeleeAttackGoal) {
               return true;
            }
         }
      } catch (Throwable var3) {
      }

      return false;
   }

   @Inject(method = "swing", at = @At("HEAD"), require = 0)
   private void sengoku$sweepTelegraphOnSwing(InteractionHand hand, SwingAnimation animation, boolean updateSelf, CallbackInfoReturnable<Boolean> cir) {
      try {
         this.playSweepIfApplicable();
      } catch (Throwable var5) {
      }
   }

   private void playSweepIfApplicable() {
      Entity ent = (Entity)(Object)this;
      if (ent instanceof Mob self) {
         if (!self.level().isClientSide()) {
            if (!usesAdvancedMeleeGoal(self)) {
               if (self.level() instanceof ServerLevel sl) {
                  if (self.getTarget() instanceof Player) {
                     double x = self.getX();
                     double y = self.getY() + self.getBbHeight() * 0.5;
                     double z = self.getZ();
                     SoundEvent sound;
                     float volume;
                     float pitch;
                     if (self.getType().builtInRegistryHolder().is(BITING_MOBS)) {
                        sound = SoundEvents.FOX_BITE;
                        volume = 0.7F;
                        pitch = 0.9F + self.getRandom().nextFloat() * 0.2F;
                     } else if (self.getType().builtInRegistryHolder().is(HEAVY_MOBS)) {
                        sound = SoundEvents.MACE_SMASH_AIR;
                        volume = 0.8F;
                        pitch = 0.85F + self.getRandom().nextFloat() * 0.15F;
                     } else {
                        sound = SoundEvents.PLAYER_ATTACK_SWEEP;
                        volume = 0.6F;
                        pitch = 1.05F + self.getRandom().nextFloat() * 0.15F;
                     }

                     sl.sendParticles(ParticleTypes.SWEEP_ATTACK, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
                     sl.playSound(null, x, y, z, sound, SoundSource.HOSTILE, volume, pitch);
                  }
               }
            }
         }
      }
   }
}
