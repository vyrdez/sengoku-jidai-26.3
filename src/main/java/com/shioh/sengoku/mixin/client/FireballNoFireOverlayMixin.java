package com.shioh.sengoku.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(EntityRenderer.class)
public class FireballNoFireOverlayMixin {
   private static final java.util.WeakHashMap<Fireball, Integer> SENGOKU_LAST_PARTICLE_TICK = new java.util.WeakHashMap<>();

   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void sengoku$removeFireOverlayForFireball(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
      if (entity instanceof Fireball fireball) {
         state.displayFireAnimation = false;
         if (fireball.level() instanceof ClientLevel clientLevel) {
            int tick = fireball.tickCount;
            Integer prev = SENGOKU_LAST_PARTICLE_TICK.get(fireball);
            if (prev == null || prev.intValue() != tick) {
               SENGOKU_LAST_PARTICLE_TICK.put(fireball, tick);
               boolean isNether = fireball.level().dimension() == Level.NETHER;
               for (int i = 0; i < 3; i++) {
                  double xOffset = fireball.getX() + (fireball.getRandom().nextDouble() - 0.5) * 0.5;
                  double yOffset = fireball.getY() + fireball.getRandom().nextDouble() * 0.5;
                  double zOffset = fireball.getZ() + (fireball.getRandom().nextDouble() - 0.5) * 0.5;
                  clientLevel.addParticle(isNether ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, xOffset, yOffset, zOffset, 0.0, 0.0, 0.0);
               }
            }
         }
      }
   }
}
