package com.shioh.sengoku.entity.ai;

import net.minecraft.world.entity.EntityTypes;


import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.PatrolHorseAccess;
import com.shioh.sengoku.fabric.HorsePatrolManager;
import com.shioh.sengoku.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class ClanPatrolSpawner implements CustomSpawner {
   public static final ClanPatrolSpawner INSTANCE = new ClanPatrolSpawner();
   private int nextTick;
   private final List<ClanPatrolSpawner.ClanSpawnRecord> recentClanSpawns = new ArrayList<>();
   private static final long CLAN_SPAWN_RECORD_LIFETIME = 1200L;
   private static final int RIVAL_SPAWN_DISTANCE = 80;
   private static final float RIVAL_SPAWN_CHANCE = 0.2F;
   private ClanPatrolSpawner.Clan lastSpawnedClan = null;

   public void tick(ServerLevel level, boolean spawnHostiles) {
      this.tick(level, spawnHostiles, false);
   }

   public int tick(ServerLevel level, boolean spawnHostiles, boolean spawnPassives) {
      if (!spawnHostiles) {
         return 0;
      }

      if (!level.getGameRules().get(GameRules.SPAWN_PATROLS)) {
         return 0;
      }

      RandomSource random = level.random;
      this.nextTick--;
      if (this.nextTick > 0) {
         return 0;
      }

      SengokuConfig config = SengokuConfig.getInstance();
      this.nextTick = config.clanPatrolCheckInterval + random.nextInt(Math.max(1, config.clanPatrolCheckInterval));
      long currentTime = level.getGameTime();
      this.recentClanSpawns.removeIf(record -> currentTime - record.time > 1200L);
      long dayTime = level.getDefaultClockTime() % 24000L;
      if (dayTime >= 13000L || dayTime < 0L) {
         return 0;
      }

      if (!config.clanPatrolsEnabled) {
         return 0;
      }

      if (random.nextDouble() >= config.clanPatrolSpawnChance) {
         return 0;
      }

      int playerCount = level.players().size();
      if (playerCount < 1) {
         return 0;
      }

      ServerPlayer player = (ServerPlayer)level.players().get(random.nextInt(playerCount));
      if (player.isSpectator()) {
         return 0;
      }

      int spawnDistance = (28 + random.nextInt(28)) * (random.nextBoolean() ? -1 : 1);
      MutableBlockPos spawnPos = player.blockPosition().mutable().move(spawnDistance, 0, spawnDistance);
      spawnPos.setY(level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ()));
      if (!level.canSeeSky(spawnPos)) {
         return 0;
      }

      try {
         int CHUNK_MARGIN = 5;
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
                  int bedChunkX = bedPos.getX() >> 4;
                  int bedChunkZ = bedPos.getZ() >> 4;
                  int dx = Math.abs(spawnChunkX - bedChunkX);
                  int dz = Math.abs(spawnChunkZ - bedChunkZ);
                  if (Math.max(dx, dz) <= 5) {
                     return 0;
                  }
               }
            } catch (Throwable var27) {
            }
         }
      } catch (Throwable var28) {
      }

      if (!level.isLoaded(spawnPos)) {
         return 0;
      }

      BlockState spawnBlock = level.getBlockState(spawnPos);
      if (!spawnBlock.isAir() && !spawnBlock.canBeReplaced()) {
         return 0;
      }

      BlockState blockBelow = level.getBlockState(spawnPos.below());
      if (!this.isValidSpawnBlock(blockBelow)) {
         return 0;
      }

      int spawned = this.spawnPatrol(level, spawnPos, random);
      if (spawned > 0) {
         ClanPatrolSpawner.Clan spawnedClan = this.getLastSpawnedClan();
         this.recentClanSpawns.add(new ClanPatrolSpawner.ClanSpawnRecord(spawnPos.immutable(), spawnedClan, level.getGameTime()));
         if (random.nextFloat() < 0.2F) {
            this.trySpawnRivalClan(level, spawnPos, spawnedClan, random);
         }
      }

      return spawned;
   }

   private ClanPatrolSpawner.Clan getLastSpawnedClan() {
      return this.lastSpawnedClan;
   }

   private void trySpawnRivalClan(ServerLevel level, BlockPos originalPos, ClanPatrolSpawner.Clan originalClan, RandomSource random) {
      ClanPatrolSpawner.Clan rivalClan;
      do {
         rivalClan = ClanPatrolSpawner.Clan.values()[random.nextInt(ClanPatrolSpawner.Clan.values().length)];
      } while (rivalClan == originalClan);

      for (int attempt = 0; attempt < 8; attempt++) {
         int dx = 80 + random.nextInt(30);
         int dz = 80 + random.nextInt(30);
         if (random.nextBoolean()) {
            dx = -dx;
         }

         if (random.nextBoolean()) {
            dz = -dz;
         }

         BlockPos rivalPos = originalPos.offset(dx, 0, dz);
         int surfaceY = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, rivalPos.getX(), rivalPos.getZ());
         rivalPos = new BlockPos(rivalPos.getX(), surfaceY, rivalPos.getZ());
         if (level.isLoaded(rivalPos) && level.canSeeSky(rivalPos)) {
            BlockState spawnBlock = level.getBlockState(rivalPos);
            if (spawnBlock.isAir() || spawnBlock.canBeReplaced()) {
               BlockState blockBelow = level.getBlockState(rivalPos.below());
               if (this.isValidSpawnBlock(blockBelow)) {
                  int rivalSize = 3 + random.nextInt(4);

                  for (int i = 0; i < rivalSize; i++) {
                     BlockPos spawnPos = rivalPos.offset(random.nextInt(4) - 2, 0, random.nextInt(4) - 2);
                     int y = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ());
                     spawnPos = new BlockPos(spawnPos.getX(), y, spawnPos.getZ());
                     if (level.canSeeSky(spawnPos)) {
                        if (i == 0) {
                           this.spawnPatrolLeader(level, spawnPos, random, rivalClan);
                        } else {
                           boolean isAshigaru = random.nextFloat() < 0.7F;
                           this.spawnPatrolMember(level, spawnPos, random, rivalClan, isAshigaru);
                        }
                     }
                  }

                  return;
               }
            }
         }
      }
   }

   public int forceSpawnPatrol(ServerLevel level, BlockPos pos, RandomSource random) {
      return this.spawnPatrol(level, pos, random);
   }

   private int spawnPatrol(ServerLevel level, BlockPos pos, RandomSource random) {
      ClanPatrolSpawner.Clan clan = ClanPatrolSpawner.Clan.values()[random.nextInt(ClanPatrolSpawner.Clan.values().length)];
      this.lastSpawnedClan = clan;
      int patrolSize = 3 + random.nextInt(4);
      int spawned = 0;

      for (int i = 0; i < patrolSize; i++) {
         BlockPos spawnPos = pos.offset(random.nextInt(4) - 2, 0, random.nextInt(4) - 2);
         int surfaceY = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, spawnPos.getX(), spawnPos.getZ());
         spawnPos = new BlockPos(spawnPos.getX(), surfaceY, spawnPos.getZ());
         if (level.canSeeSky(spawnPos)) {
            if (i == 0) {
               if (this.spawnPatrolLeader(level, spawnPos, random, clan)) {
                  spawned++;
               }
            } else {
               boolean isAshigaru = random.nextFloat() < 0.7F;
               if (this.spawnPatrolMember(level, spawnPos, random, clan, isAshigaru)) {
                  spawned++;
               }
            }
         }
      }

      return spawned;
   }

   private boolean spawnPatrolLeader(ServerLevel level, BlockPos pos, RandomSource random, ClanPatrolSpawner.Clan clan) {
      EntityType<?> entityType = clan.getSamuraiType();
      if (entityType.create(level, EntitySpawnReason.PATROL) instanceof Mob leader) {
         leader.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         leader.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
         leader.setItemSlot(EquipmentSlot.HEAD, new ItemStack(clan.getBanner()));
         boolean canSpawnHorse = false;

         try {
            TagKey<Biome> calveryTag = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("sengoku", "calvery_spawnable"));
            canSpawnHorse = level.getBiome(pos).is(calveryTag);
         } catch (Throwable var11) {
         }

         Horse horse = null;
         if (canSpawnHorse) {
            horse = (Horse)EntityTypes.HORSE.create(level, EntitySpawnReason.PATROL);
         }

         if (horse != null) {
            horse.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            horse.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
            horse.setTamed(true);
            horse.setOwner(leader);
            horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.35);
            if (random.nextFloat() < 0.8F) {
               horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.IRON_HORSE_ARMOR));
            } else {
               horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
            }

            if (horse instanceof PatrolHorseAccess pha) {
               pha.sengoku$setNeedsDespawn(true, level.getGameTime());
            } else {
               horse.addTag("sengoku_needs_despawn");
            }

            HorsePatrolManager.track(horse, level.getGameTime());
            sengokuFabric.LOGGER.info("Registered patrol horse with manager (leader)");
            level.addFreshEntity(horse);
            leader.startRiding(horse);
         }

         level.addFreshEntity(leader);
         leader.addTag("sengoku_patrol");
         return true;
      } else {
         return false;
      }
   }

   private boolean spawnPatrolMember(ServerLevel level, BlockPos pos, RandomSource random, ClanPatrolSpawner.Clan clan, boolean isAshigaru) {
      EntityType<?> entityType = isAshigaru ? clan.getAshigaruType() : clan.getSamuraiType();
      if (entityType.create(level, EntitySpawnReason.PATROL) instanceof Mob member) {
         member.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         member.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
         boolean canSpawnMemberHorse = false;

         try {
            TagKey<Biome> calveryTag = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("sengoku", "calvery_spawnable"));
            canSpawnMemberHorse = level.getBiome(pos).is(calveryTag);
         } catch (Throwable var13) {
         }

         if (!isAshigaru && canSpawnMemberHorse && random.nextFloat() < 0.4F) {
            Horse horse = (Horse)EntityTypes.HORSE.create(level, EntitySpawnReason.PATROL);
            if (horse != null) {
               horse.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
               horse.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
               horse.setTamed(true);
               horse.setOwner(member);
               horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.35);
               float armorRoll = random.nextFloat();
               if (armorRoll < 0.6F) {
                  horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.IRON_HORSE_ARMOR));
               } else if (armorRoll < 0.9F) {
                  horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.LEATHER_HORSE_ARMOR));
               } else {
                  horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
               }

               if (horse instanceof PatrolHorseAccess pha) {
                  pha.sengoku$setNeedsDespawn(true, level.getGameTime());
               } else {
                  horse.addTag("sengoku_needs_despawn");
               }

               HorsePatrolManager.track(horse, level.getGameTime());
               sengokuFabric.LOGGER.info("Registered patrol horse with manager (member)");
               level.addFreshEntity(horse);
               member.startRiding(horse);
            }
         }

         level.addFreshEntity(member);
         member.addTag("sengoku_patrol");
         return true;
      } else {
         return false;
      }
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
         || state.is(Blocks.SNOW_BLOCK);
   }

   private enum Clan {
      TAKEDA(ModEntities.TAKEDA_ASHIGARU, ModEntities.TAKEDA_SAMURAI, Items.BANNER.red()),
      KOBAYAKAWA(ModEntities.KOBAYAKAWA_ASHIGARU, ModEntities.KOBAYAKAWA_SAMURAI, Items.BANNER.yellow()),
      SATOMI(ModEntities.SATOMI_ASHIGARU, ModEntities.SATOMI_SAMURAI, Items.BANNER.blue());

      private final EntityType<?> ashigaruType;
      private final EntityType<?> samuraiType;
      private final Item banner;

      Clan(EntityType<?> ashigaruType, EntityType<?> samuraiType, Item banner) {
         this.ashigaruType = ashigaruType;
         this.samuraiType = samuraiType;
         this.banner = banner;
      }

      public EntityType<?> getAshigaruType() {
         return this.ashigaruType;
      }

      public EntityType<?> getSamuraiType() {
         return this.samuraiType;
      }

      public Item getBanner() {
         return this.banner;
      }
   }

   private static class ClanSpawnRecord {
      final BlockPos pos;
      final ClanPatrolSpawner.Clan clan;
      final long time;

      ClanSpawnRecord(BlockPos pos, ClanPatrolSpawner.Clan clan, long time) {
         this.pos = pos;
         this.clan = clan;
         this.time = time;
      }
   }
}
