package com.shioh.sengoku.mixin;

import com.shioh.sengoku.entity.UmiNyoboEntity;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.registry.ParticleRegistry;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragon.class)
public abstract class EnderDragonPhase2EventsMixin extends Mob {
   @Unique
   private int sengoku$phase2EventTicker = 0;

   protected EnderDragonPhase2EventsMixin(EntityType<? extends Mob> type, Level level) {
      super(type, level);
   }

   @Inject(method = "aiStep", at = @At("TAIL"), require = 1)
   private void sengoku$phase2TickEvents(CallbackInfo ci) {
      if (this.level() instanceof ServerLevel serverLevel) {
         if (this.isAlive()) {
            try {
               ResourceKey<Level> dimKey = serverLevel.dimension();
               ResourceKey<Level> endKey = Level.END;
               if (!dimKey.equals(endKey)) {
                  return;
               }
            } catch (Throwable ignored) {
               return;
            }

            float health = this.getHealth();
            float maxHealth = this.getMaxHealth();
            if (!(health > maxHealth * 0.5F)) {
               this.sengoku$phase2EventTicker++;
               if (this.sengoku$phase2EventTicker % 4 == 0) {
                  this.sengoku$spawnCherryPetals(serverLevel);
               }

               if (this.sengoku$phase2EventTicker % Mth.nextInt(serverLevel.random, 60, 100) == 0) {
                  this.sengoku$spawnLightningStrikes(serverLevel);
               }

               if (this.sengoku$phase2EventTicker % Mth.nextInt(serverLevel.random, 200, 300) == 0) {
                  this.sengoku$spawnUmiNyobo(serverLevel);
               }
            }
         }
      }
   }

   @Unique
   private void sengoku$spawnCherryPetals(ServerLevel serverLevel) {
      List<ServerPlayer> players = serverLevel.players();
      if (!players.isEmpty()) {
         for (ServerPlayer player : players) {
            double playerX = player.getX();
            double playerY = player.getY() + 11.5;
            double playerZ = player.getZ();
            int petalCount = Mth.nextInt(serverLevel.random, 5, 8);

            for (int i = 0; i < petalCount; i++) {
               double offsetX = (serverLevel.random.nextDouble() - 0.5) * 62.0;
               double offsetY = (serverLevel.random.nextDouble() - 0.5) * 8.0;
               double offsetZ = (serverLevel.random.nextDouble() - 0.5) * 62.0;
               double velocityX = (serverLevel.random.nextDouble() - 0.5) * 1.25;
               double velocityY = -0.08 - serverLevel.random.nextDouble() * 1.08;
               double velocityZ = (serverLevel.random.nextDouble() - 0.5) * 1.25;

               try {
                  serverLevel.sendParticles(
                     ParticleRegistry.FLOWING_LEAVES, playerX + offsetX, playerY + offsetY, playerZ + offsetZ, 1, velocityX, velocityY, velocityZ, 0.08
                  );
               } catch (Exception e) {
                  try {
                     serverLevel.sendParticles(
                        ParticleTypes.WHITE_ASH, playerX + offsetX, playerY + offsetY, playerZ + offsetZ, 1, velocityX, velocityY, velocityZ, 0.08
                     );
                  } catch (Exception var29) {
                  }
               }

               try {
                  serverLevel.sendParticles(
                     ParticleTypes.CHERRY_LEAVES, playerX + offsetX, playerY + offsetY, playerZ + offsetZ, 1, velocityX, velocityY, velocityZ, 0.08
                  );
               } catch (Exception e) {
                  try {
                     serverLevel.sendParticles(
                        ParticleTypes.WHITE_ASH, playerX + offsetX, playerY + offsetY, playerZ + offsetZ, 1, velocityX, velocityY, velocityZ, 0.08
                     );
                  } catch (Exception var27) {
                  }
               }
            }
         }
      }
   }

   @Unique
   private void sengoku$spawnLightningStrikes(ServerLevel serverLevel) {
      double centerX = 0.0;
      double centerZ = 0.0;
      int strikeCount = Mth.nextInt(serverLevel.random, 1, 3);

      for (int i = 0; i < strikeCount; i++) {
         double angle = serverLevel.random.nextDouble() * Math.PI * 2.0;
         double distance = 50.0 + serverLevel.random.nextDouble() * 50.0;
         double strikeX = centerX + Math.cos(angle) * distance;
         double strikeZ = centerZ + Math.sin(angle) * distance;
         BlockPos groundPos = serverLevel.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(Mth.floor(strikeX), 120, Mth.floor(strikeZ)));
         double strikeY = Math.max(groundPos.getY() + 1.0, 64.0);

         try {
            LightningBolt bolt = new LightningBolt(EntityTypes.LIGHTNING_BOLT, serverLevel);
            bolt.setPos(strikeX, strikeY, strikeZ);
            serverLevel.addFreshEntity(bolt);
         } catch (Exception var20) {
         }
      }
   }

   @Unique
   private void sengoku$spawnUmiNyobo(ServerLevel serverLevel) {
      if (!serverLevel.random.nextBoolean()) {
         double centerX = 0.0;
         double centerZ = 0.0;
         double angle = serverLevel.random.nextDouble() * Math.PI * 2.0;
         double distance = 20.0 + serverLevel.random.nextDouble() * 40.0;
         double spawnX = centerX + Math.cos(angle) * distance;
         double spawnZ = centerZ + Math.sin(angle) * distance;
         BlockPos groundPos = serverLevel.getHeightmapPos(Types.MOTION_BLOCKING, new BlockPos(Mth.floor(spawnX), 120, Mth.floor(spawnZ)));
         double spawnY = groundPos.getY();

         try {
            UmiNyoboEntity nyobo = (UmiNyoboEntity)ModEntities.UMI_NYOBO.create(serverLevel, EntitySpawnReason.TRIGGERED);
            if (nyobo != null) {
               nyobo.snapTo(spawnX, spawnY, spawnZ, 0.0F, 0.0F);
               DifficultyInstance difficulty = serverLevel.getCurrentDifficultyAt(groundPos);
               nyobo.finalizeSpawn(serverLevel, difficulty, EntitySpawnReason.EVENT, null);
               serverLevel.addFreshEntity(nyobo);
            }
         } catch (Exception var19) {
         }
      }
   }
}
