package com.shioh.sengoku.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.ai.YukiOnnaPatrolSpawner;
import com.shioh.sengoku.network.DebugDataPayload;
import com.shioh.sengoku.network.DebugTogglePayload;
import com.shioh.sengoku.system.PostureHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class SengokuDebugCommand {
   private static final Set<UUID> ENABLED = ConcurrentHashMap.newKeySet();
   private static boolean tickRegistered = false;

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("sengokudebug").requires(Commands.hasPermission(Commands.LEVEL_ALL))).executes(ctx -> {
            CommandSourceStack src = (CommandSourceStack)ctx.getSource();
            if (src.getEntity() instanceof ServerPlayer player) {
               boolean var4 = toggle(player);
               src.sendSuccess(() -> Component.literal("Sengoku debug " + (var4 ? "enabled" : "disabled")), true);
               return var4 ? 1 : 0;
            } else {
               src.sendFailure(Component.literal("This command must be run by a player"));
               return 0;
            }
         })
      );
      if (!tickRegistered) {
         tickRegistered = true;
         ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
               try {
                  if (ENABLED.contains(player.getUUID()) && player.tickCount % 5 == 0) {
                     sendDebugForPlayer(player);
                  }
               } catch (Throwable var4) {
               }
            }
         });
      }
   }

   private static boolean toggle(ServerPlayer player) {
      if (ENABLED.contains(player.getUUID())) {
         ENABLED.remove(player.getUUID());

         try {
            ServerPlayNetworking.send(player, new DebugTogglePayload(false));
         } catch (Throwable var2) {
         }

         return false;
      } else {
         ENABLED.add(player.getUUID());

         try {
            ServerPlayNetworking.send(player, new DebugTogglePayload(true));
         } catch (Throwable var3) {
         }

         return true;
      }
   }

   private static void sendDebugForPlayer(ServerPlayer player) {
      try {
         ServerLevel level = (ServerLevel)player.level();
         if (level == null) {
            return;
         }

         BlockPos pos = player.blockPosition();
         SengokuConfig cfg = SengokuConfig.getInstance();
         List<String> lines = new ArrayList<>();
         lines.add("§6=== Sengoku Debug ===");
         StringBuilder spawnLine = new StringBuilder();
         long dayTime = level.getDefaultClockTime() % 24000L;
         boolean isDay = dayTime < 13000L;
         boolean isNight = dayTime >= 13000L && dayTime <= 23000L;
         boolean doPatrolSpawning = level.getGameRules().get(GameRules.SPAWN_PATROLS);
         boolean yukiBiome = level.getBiome(pos).is(TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("sengoku", "yuki_onna_spawnable")));
         boolean yukiRaining = level.isRaining() || level.isThundering();
         double weatherMultiplier = level.isThundering() ? 1.0 : (level.isRaining() ? 0.5 : 0.0);
         double yukiChance = Math.min(cfg.yukiOnnaSpawnChance * weatherMultiplier, 1.0);
         boolean yukiReady = YukiOnnaPatrolSpawner.INSTANCE.isReadyToAttemptSpawn(level);
         long yukiTicksUntil = YukiOnnaPatrolSpawner.INSTANCE.getTicksUntilNextAttempt(level);
         double yukiSeconds = yukiTicksUntil <= 0L ? 0.0 : yukiTicksUntil / 20.0;
         boolean yukiEligible = cfg.yukiOnnaEnabled && yukiBiome && yukiRaining && yukiReady;
         spawnLine.append(
            String.format(
               "YukiOnna: %s (chance=%.0f%%, weather=%.0f%%, ready=%s, ticks=%d, %.1fs) | ",
               yukiEligible,
               yukiChance * 100.0,
               weatherMultiplier * 100.0,
               yukiReady,
               yukiTicksUntil,
               yukiSeconds
            )
         );
         boolean kuchiEligible = cfg.kuchisakaOnnaSpawnChance > 0.0 && isNight && doPatrolSpawning;
         spawnLine.append(String.format("KuchisakeOnna: %s (%.0f%%) | ", kuchiEligible, cfg.kuchisakaOnnaSpawnChance * 100.0));
         boolean oniBruteUnlocked = playerHasObtainArmorAdvancement(player);
         boolean nightZombieEligible = isNight && cfg.nightZombiePatrolSpawnChance > 0.0 && doPatrolSpawning;
         spawnLine.append(
            String.format("NightOniPatrol: %s (%.0f%%, OniBruteLeader=%s)", nightZombieEligible, cfg.nightZombiePatrolSpawnChance * 100.0, oniBruteUnlocked)
         );
         lines.add(spawnLine.toString());
         StringBuilder more = new StringBuilder();
         boolean nearRespawnBed = isNearAnyRespawnBed(level, pos);
         boolean banditEligible = cfg.banditPatrolsEnabled && doPatrolSpawning && isDay;
         boolean roninUnlocked = hasSmeltIronUnlockNearby(level, pos, player);
         boolean roninIronWeapons = hasMineDiamondUnlockNearby(level, pos, player);
         more.append(String.format("BanditPatrol: %s (chance=%.0f%%, nearBed=%s) | ", banditEligible, nearRespawnBed ? 40.0 : 100.0, nearRespawnBed));
         more.append(String.format("RoninUnlocked: %s | TamahaganeWeapons: %s | ", roninUnlocked, roninIronWeapons));
         boolean clanEligible = cfg.clanPatrolsEnabled && doPatrolSpawning && isDay && level.canSeeSky(pos) && !nearRespawnBed;
         more.append(String.format("ClanPatrol: %s (%.0f%%, nearBed=%s) | ", clanEligible, cfg.clanPatrolSpawnChance * 100.0, nearRespawnBed));
         TagKey<Block> shinobiGroundTag = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "shinobi_spawnable_on"));
         boolean shinobiGroundOk = level.getBlockState(pos.below()).is(shinobiGroundTag);
         boolean shinobiEligible = cfg.shinobiPatrolsEnabled && doPatrolSpawning && isNight && shinobiGroundOk;
         more.append(String.format("ShinobiPatrol: %s (%.0f%%) | ", shinobiEligible, cfg.shinobiPatrolSpawnChance * 100.0));
         boolean omukadeUnlocked = hasNearbyAdvancement(level, pos, player, Identifier.fromNamespaceAndPath("minecraft", "story/obtain_armor"));
         boolean omukadeEligible = omukadeUnlocked;
         more.append(String.format("Omukade: %s (unlock=%s) | ", omukadeEligible, omukadeUnlocked));
         boolean ravagerAdvUnlocked = playerHasObtainArmorAdvancement(player);
         boolean ravagerBeachNearby = ravagerAdvUnlocked && hasNearbyRavagerBeachCandidate(level, player);
         more.append(String.format("Ushi Oni: %s | BeachNearby: %s", ravagerAdvUnlocked, ravagerBeachNearby));
         lines.add(more.toString());
         String parry = "Not blocking";

         try {
            boolean blocking = player.isBlocking();
            if (blocking) {
               ItemStack blockingItem = player.getUseItem();
               if (blockingItem == null || blockingItem.isEmpty()) {
                  blockingItem = player.getMainHandItem();
               }

               int BASE_PERFECT_WINDOW = 3;
               int perfectWindow = PostureHandler.getPerfectParryWindowTicks(blockingItem, 3);
               int ticksUsing = 0;

               try {
                  ticksUsing = player.getTicksUsingItem();
               } catch (Throwable var47) {
               }

               int PARTIAL_DURATION = 12;
               if (ticksUsing > 0 && ticksUsing <= perfectWindow) {
                  parry = "Perfect Parry";
               } else if (ticksUsing > 0 && ticksUsing <= perfectWindow + 12) {
                  parry = "Partial Parry";
               } else {
                  parry = "Regular Block";
               }
            }
         } catch (Throwable var48) {
         }

         lines.add("Parry: " + parry);

         try {
            ServerPlayNetworking.send(player, new DebugDataPayload(lines));
         } catch (Throwable var46) {
         }
      } catch (Throwable var49) {
      }
   }

   private static boolean hasNearbyRavagerBeachCandidate(ServerLevel level, ServerPlayer player) {
      for (int angle = 0; angle < 360; angle += 45) {
         double radians = Math.toRadians(angle);

         for (int dist = 24; dist <= 128; dist += 16) {
            int x = player.blockPosition().getX() + (int)Math.floor(Math.cos(radians) * dist);
            int z = player.blockPosition().getZ() + (int)Math.floor(Math.sin(radians) * dist);
            int y = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos candidate = new BlockPos(x, y, z);
            if (level.isLoaded(candidate) && level.getBiome(candidate).is(BiomeTags.IS_BEACH)) {
               BlockPos below = candidate.below();
               BlockState ground = level.getBlockState(below);
               if (ground.isSolidRender() && level.getBlockState(candidate).isAir() && level.getBlockState(candidate.above()).isAir()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean hasSmeltIronUnlockNearby(ServerLevel level, BlockPos pos, ServerPlayer nearPlayer) {
      return hasNearbyAdvancement(level, pos, nearPlayer, Identifier.fromNamespaceAndPath("minecraft", "story/smelt_iron"));
   }

   private static boolean hasMineDiamondUnlockNearby(ServerLevel level, BlockPos pos, ServerPlayer nearPlayer) {
      return hasNearbyAdvancement(level, pos, nearPlayer, Identifier.fromNamespaceAndPath("minecraft", "story/mine_diamond"));
   }

   private static boolean playerHasObtainArmorAdvancement(ServerPlayer player) {
      return playerHasAdvancement(player, Identifier.fromNamespaceAndPath("minecraft", "story/obtain_armor"));
   }

   private static boolean hasNearbyAdvancement(ServerLevel level, BlockPos pos, ServerPlayer nearPlayer, Identifier advancementId) {
      try {
         if (nearPlayer != null && playerHasAdvancement(nearPlayer, advancementId)) {
            return true;
         }

         for (ServerPlayer p : level.players()) {
            try {
               if (p.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) <= 4096.0 && playerHasAdvancement(p, advancementId)) {
                  return true;
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }

      return false;
   }

   private static boolean isNearAnyRespawnBed(ServerLevel level, BlockPos spawnPos) {
      try {
         int spawnChunkX = spawnPos.getX() >> 4;
         int spawnChunkZ = spawnPos.getZ() >> 4;

         for (ServerPlayer sp : level.players()) {
            try {
               Object resp = null;

               try {
                  var cfg = sp.getRespawnConfig();
                  if (cfg != null && cfg.respawnData() != null) {
                     resp = cfg.respawnData().pos();
                  }
               } catch (Throwable ignored) {
               }

               if (resp instanceof BlockPos bedPos) {
                  int dx = Math.abs((bedPos.getX() >> 4) - spawnChunkX);
                  int dz = Math.abs((bedPos.getZ() >> 4) - spawnChunkZ);
                  if (Math.max(dx, dz) <= 5) {
                     return true;
                  }
               }
            } catch (Throwable var12) {
            }
         }
      } catch (Throwable var13) {
      }

      return false;
   }

   private static boolean playerHasAdvancement(ServerPlayer player, Identifier advancementId) {
      try {
         PlayerAdvancements advancements = player.getAdvancements();
         AdvancementProgress progress = advancements.getOrStartProgress(player.level().getServer().getAdvancements().get(advancementId));
         return progress != null && progress.isDone();
      } catch (Throwable ignored) {
         return false;
      }
   }
}
