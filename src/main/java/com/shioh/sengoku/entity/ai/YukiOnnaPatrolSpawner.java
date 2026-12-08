package com.shioh.sengoku.entity.ai;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import com.shioh.sengoku.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

public class YukiOnnaPatrolSpawner implements CustomSpawner {
   public static final YukiOnnaPatrolSpawner INSTANCE = new YukiOnnaPatrolSpawner();
   private static final TagKey<Biome> YUKI_ONNA_SPAWNABLE = TagKey.create(
      Registries.BIOME, Identifier.fromNamespaceAndPath("sengoku", "yuki_onna_spawnable")
   );
   private static final Map<ResourceKey<Level>, Long> nextAttemptExpiry = new ConcurrentHashMap<>();
   private final List<YukiOnnaPatrolSpawner.SpawnRecord> recentSpawns = new ArrayList<>();
   private static final int MIN_SPAWN_DISTANCE = 150;
   private static final long SPAWN_RECORD_LIFETIME = 1000L;
   private static final Map<ResourceKey<Level>, Boolean> rainingLastTick = new ConcurrentHashMap<>();
   private static final Map<ResourceKey<Level>, Boolean> weatherSpawnAllowed = new ConcurrentHashMap<>();

   public static void recordDeath(ServerLevel level, long time) {
      try {
         SengokuConfig config = SengokuConfig.getInstance();
         long expiry = time + config.yukiOnnaCheckInterval;
         nextAttemptExpiry.put(level.dimension(), expiry);
      } catch (Throwable var6) {
      }
   }

   public static void recordSpawn(ServerLevel level, long time) {
      try {
         SengokuConfig config = SengokuConfig.getInstance();
         long expiry = time + config.yukiOnnaCheckInterval;
         nextAttemptExpiry.put(level.dimension(), expiry);
      } catch (Throwable var6) {
      }
   }

   private boolean updateWeatherRollAndCheck(ServerLevel level, RandomSource random, SengokuConfig config) {
      ResourceKey<Level> dim = level.dimension();
      boolean currentlyRaining = level.isRaining();
      boolean wasRaining = rainingLastTick.getOrDefault(dim, false);
      if (currentlyRaining && !wasRaining) {
         double weatherMultiplier = level.isThundering() ? 1.0 : 0.5;
         double effectiveChance = Math.min(config.yukiOnnaSpawnChance * weatherMultiplier, 1.0);
         boolean allowed = random.nextDouble() < effectiveChance;
         weatherSpawnAllowed.put(dim, allowed);
         sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: new weather event started, one-time roll={} (chance={})", allowed, effectiveChance);
      } else if (!currentlyRaining && wasRaining) {
         weatherSpawnAllowed.remove(dim);
      }

      rainingLastTick.put(dim, currentlyRaining);
      return weatherSpawnAllowed.getOrDefault(dim, false);
   }

   public void tick(ServerLevel level, boolean spawnHostiles) {
      this.tick(level, spawnHostiles, false);
   }

   public int tick(ServerLevel level, boolean spawnHostiles, boolean spawnPassives) {
      if (!spawnHostiles) {
         return 0;
      }

      if (!level.getGameRules().get(GameRules.SPAWN_PATROLS)) {
         sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: patrol spawning disabled by gamerule");
         return 0;
      }

      RandomSource random = level.random;
      long currentTime = level.getGameTime();
      SengokuConfig config = SengokuConfig.getInstance();
      boolean weatherRollPassed = this.updateWeatherRollAndCheck(level, random, config);
      if (!weatherRollPassed) {
         return 0;
      }

      try {
         Long expiry = nextAttemptExpiry.get(level.dimension());
         if (expiry != null && currentTime < expiry) {
            return 0;
         }
      } catch (Throwable var19) {
      }

      this.recentSpawns.removeIf(record -> currentTime - record.time > 1000L);
      int playerCount = level.players().size();
      if (playerCount < 1) {
         return 0;
      }

      ServerPlayer player = (ServerPlayer)level.players().get(random.nextInt(playerCount));
      if (player.isSpectator()) {
         sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: selected player is spectator, skipping");
         return 0;
      }

      try {
         AABB playerBox = player.getBoundingBox().inflate(256.0);
         if (!level.getEntitiesOfClass(YukiOnnaEntity.class, playerBox, e -> e.isAlive()).isEmpty()) {
            sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: active Yuki near player, skipping spawn");
            return 0;
         }
      } catch (Throwable var18) {
      }

      if (player.isSpectator()) {
         sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: selected player is spectator, skipping");
         return 0;
      }

      try {
         ServerPlayer serverPlayer = level.getServer().getPlayerList().getPlayer(player.getUUID());
         if (serverPlayer != null) {
            PlayerAdvancements advancements = serverPlayer.getAdvancements();
            Identifier advancementId = Identifier.parse("minecraft:story/mine_diamond");
            AdvancementHolder advancement = level.getServer().getAdvancements().get(advancementId);
            if (advancement != null) {
               AdvancementProgress progress = advancements.getOrStartProgress(advancement);
               if (progress == null || !progress.isDone()) {
                  sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: player has not obtained mine_diamond advancement, skipping");
                  return 0;
               }
            }
         }
      } catch (Throwable var20) {
      }

      int spawnDistance = (20 + random.nextInt(29)) * (random.nextBoolean() ? -1 : 1);
      MutableBlockPos spawnPos = player.blockPosition().mutable().move(spawnDistance, 0, spawnDistance);
      spawnPos.setY(level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ()));
      if (!level.isLoaded(spawnPos)) {
         sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: spawn chunk not loaded at {}", spawnPos);
         return 0;
      }

      BlockPos immutablePos = spawnPos.immutable();
      if (level.isThundering() || level.isRaining() && this.getPrecipitationAt(level, immutablePos) != Precipitation.NONE) {
         for (YukiOnnaPatrolSpawner.SpawnRecord record : this.recentSpawns) {
            if (record.pos.distSqr(immutablePos) < 22500.0) {
               sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: recent spawn too close to {}", immutablePos);
               return 0;
            }
         }

         BlockState spawnBlock = level.getBlockState(spawnPos);
         if (!spawnBlock.isAir() && !spawnBlock.canBeReplaced()) {
            sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: spawn block not replaceable at {}", spawnPos);
            return 0;
         }

         BlockState blockBelow = level.getBlockState(spawnPos.below());
         if (!this.isValidSpawnBlock(blockBelow)) {
            sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: invalid ground block {} at {}", blockBelow, spawnPos.below());
            return 0;
         }

         Holder<Biome> biomeHolder = level.getBiome(immutablePos);
         if (!biomeHolder.is(YUKI_ONNA_SPAWNABLE)) {
            sengokuFabric.LOGGER.debug("YukiOnnaPatrolSpawner: biome not in tag at {}", immutablePos);
            return 0;
         }

         if (random.nextDouble() >= 0.001) {
            return 0;
         }

         int spawned = this.spawnPatrol(level, spawnPos, random);
         if (spawned > 0) {
            this.recentSpawns.add(new YukiOnnaPatrolSpawner.SpawnRecord(immutablePos, level.getGameTime()));
         }

         return spawned;
      } else {
         sengokuFabric.LOGGER
            .debug(
               "YukiOnnaPatrolSpawner: no precipitation at {} (isRainingAt={}, isThundering={})",
               new Object[]{immutablePos, level.isRainingAt(immutablePos), level.isThundering()}
            );
         return 0;
      }
   }

   public boolean isReadyToAttemptSpawn(ServerLevel level) {
      try {
         Long expiry = nextAttemptExpiry.get(level.dimension());
         return expiry == null ? true : level.getGameTime() >= expiry;
      } catch (Throwable ignored) {
         return false;
      }
   }

   public long getTicksUntilNextAttempt(ServerLevel level) {
      try {
         Long expiry = nextAttemptExpiry.get(level.dimension());
         if (expiry == null) {
            return 0L;
         }

         long ticks = expiry - level.getGameTime();
         return Math.max(0L, ticks);
      } catch (Throwable ignored) {
         return Long.MAX_VALUE;
      }
   }

   public void resetNextAttempt(ServerLevel level) {
      try {
         nextAttemptExpiry.put(level.dimension(), level.getGameTime());
      } catch (Throwable var3) {
      }
   }

   public int forceSpawnPatrol(ServerLevel level, BlockPos pos, RandomSource random) {
      return this.spawnPatrol(level, pos, random);
   }

   private int spawnPatrol(ServerLevel level, BlockPos pos, RandomSource random) {
      int spawned = 0;
      int surfaceY = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
      BlockPos spawnPos = new BlockPos(pos.getX(), surfaceY, pos.getZ());
      if (this.spawnLeader(level, spawnPos, random)) {
         spawned++;
      }

      return spawned;
   }

   private boolean spawnLeader(ServerLevel level, BlockPos pos, RandomSource random) {
      YukiOnnaEntity yuki = (YukiOnnaEntity)ModEntities.YUKI_ONNA.create(level, EntitySpawnReason.PATROL);
      if (yuki != null && yuki instanceof Mob mob) {
         mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
         level.addFreshEntity(mob);
         recordSpawn(level, level.getGameTime());
         mob.addTag("sengoku_patrol");
         return true;
      } else {
         return false;
      }
   }

   private Precipitation getPrecipitationAt(ServerLevel level, BlockPos pos) {
      return ((Biome)level.getBiome(pos).value()).getPrecipitationAt(pos, level.getSeaLevel());
   }

   private boolean isValidSpawnBlock(BlockState state) {
      return state.is(Blocks.DIRT)
         || state.is(Blocks.GRASS_BLOCK)
         || state.is(Blocks.COARSE_DIRT)
         || state.is(Blocks.SAND)
         || state.is(Blocks.GRAVEL)
         || state.is(Blocks.ROOTED_DIRT)
         || state.is(Blocks.PODZOL)
         || state.is(Blocks.SNOW)
         || state.is(Blocks.SNOW_BLOCK)
         || state.is(Blocks.ICE)
         || state.is(Blocks.PACKED_ICE);
   }

   private static class SpawnRecord {
      final BlockPos pos;
      final long time;

      SpawnRecord(BlockPos pos, long time) {
         this.pos = pos;
         this.time = time;
      }
   }
}
