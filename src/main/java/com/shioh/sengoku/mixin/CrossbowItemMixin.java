package com.shioh.sengoku.mixin;

import com.shioh.sengoku.particle.ModParticles;
import com.shioh.sengoku.util.PlayerNoiseTracker;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin extends ProjectileWeaponItem {
   public CrossbowItemMixin(Properties settings) {
      super(settings);
   }

   @Inject(method = "getAllSupportedProjectiles", at = @At("HEAD"), cancellable = true)
   private void onlySpectralArrows(CallbackInfoReturnable<Predicate<ItemStack>> cir) {
      cir.setReturnValue((Predicate<ItemStack>)stack -> stack.is(Items.SPECTRAL_ARROW));
   }

   @Inject(method = "shootProjectile", at = @At("RETURN"))
   private void makeProjectileFasterAndStraighter(
      LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, LivingEntity target, CallbackInfo ci
   ) {
      Vec3 currentVelocity = projectile.getDeltaMovement();
      projectile.setDeltaMovement(currentVelocity.scale(2.0));
      projectile.setNoGravity(true);
      if (shooter.level() instanceof ServerLevel serverLevel) {
         Vec3 eyePos = shooter.getEyePosition();
         Vec3 lookVec = shooter.getLookAngle();
         double muzzleDistance = 2.0;
         double smokeX = eyePos.x + lookVec.x * muzzleDistance;
         double smokeY = eyePos.y + lookVec.y * muzzleDistance - 0.1;
         double smokeZ = eyePos.z + lookVec.z * muzzleDistance;
         double flashDistance = 1.2;
         double flashX = eyePos.x + lookVec.x * flashDistance;
         double flashY = eyePos.y + lookVec.y * flashDistance - 0.1;
         double flashZ = eyePos.z + lookVec.z * flashDistance;
         serverLevel.sendParticles(ModParticles.GUNFIRE_FLASH, flashX, flashY, flashZ, 1, 0.0, 0.0, 0.0, 0.0);
         BlockPos flashPos = BlockPos.containing(smokeX, smokeY, smokeZ);
         if (serverLevel.getBlockState(flashPos).isAir()) {
            serverLevel.setBlock(flashPos, (BlockState)Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15), 3);
            Executors.newSingleThreadScheduledExecutor().schedule(() -> serverLevel.getServer().execute(() -> {
               if (serverLevel.getBlockState(flashPos).is(Blocks.LIGHT)) {
                  serverLevel.removeBlock(flashPos, false);
               }
            }), 100L, TimeUnit.MILLISECONDS);
         }

         for (int i = 0; i < 25; i++) {
            double spreadX = (serverLevel.random.nextDouble() - 0.5) * 0.2;
            double spreadY = (serverLevel.random.nextDouble() - 0.5) * 0.2;
            double spreadZ = (serverLevel.random.nextDouble() - 0.5) * 0.2;
            double velX = lookVec.x * (0.5 + serverLevel.random.nextDouble() * 0.2) + (serverLevel.random.nextDouble() - 0.5) * 0.05;
            double velY = lookVec.y * (0.5 + serverLevel.random.nextDouble() * 0.2) + 0.08;
            double velZ = lookVec.z * (0.5 + serverLevel.random.nextDouble() * 0.2) + (serverLevel.random.nextDouble() - 0.5) * 0.05;
            serverLevel.sendParticles(ModParticles.MUSKET_SMOKE, smokeX + spreadX, smokeY + spreadY, smokeZ + spreadZ, 1, velX, velY, velZ, 0.02);
         }

         for (int i = 0; i < 40; i++) {
            double spreadX = (serverLevel.random.nextDouble() - 0.5) * 0.15;
            double spreadY = (serverLevel.random.nextDouble() - 0.5) * 0.15;
            double spreadZ = (serverLevel.random.nextDouble() - 0.5) * 0.15;
            double velX = lookVec.x * (0.3 + serverLevel.random.nextDouble() * 0.15) + (serverLevel.random.nextDouble() - 0.5) * 0.03;
            double velY = lookVec.y * (0.3 + serverLevel.random.nextDouble() * 0.15) + 0.05;
            double velZ = lookVec.z * (0.3 + serverLevel.random.nextDouble() * 0.15) + (serverLevel.random.nextDouble() - 0.5) * 0.03;
            serverLevel.sendParticles(ModParticles.MUSKET_SMOKE, smokeX + spreadX, smokeY + spreadY, smokeZ + spreadZ, 1, velX, velY, velZ, 0.015);
         }

         for (int i = 0; i < 15; i++) {
            double spreadX = (serverLevel.random.nextDouble() - 0.5) * 0.1;
            double spreadY = (serverLevel.random.nextDouble() - 0.5) * 0.1;
            double spreadZ = (serverLevel.random.nextDouble() - 0.5) * 0.1;
            double velX = lookVec.x * (0.6 + serverLevel.random.nextDouble() * 0.2);
            double velY = lookVec.y * (0.6 + serverLevel.random.nextDouble() * 0.2) + 0.1;
            double velZ = lookVec.z * (0.6 + serverLevel.random.nextDouble() * 0.2);
            serverLevel.sendParticles(ModParticles.MUSKET_SMOKE, smokeX + spreadX, smokeY + spreadY, smokeZ + spreadZ, 1, velX, velY, velZ, 0.025);
         }

         try {
            if (shooter instanceof Player p) {
               PlayerNoiseTracker.getInstance().addNoise(p, 2.8F);
            }
         } catch (Throwable var42) {
         }
      }
   }
}
