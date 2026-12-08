package com.shioh.sengoku;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.shioh.sengoku.commands.MistWeatherCommand;
import com.shioh.sengoku.commands.ResetYukiOnnaCommand;
import com.shioh.sengoku.commands.SengokuDebugCommand;
import com.shioh.sengoku.commands.SpawnClanPatrolCommand;
import com.shioh.sengoku.commands.SpawnKuchisakeOnnaCommand;
import com.shioh.sengoku.commands.SpawnNightZombiePatrolCommand;
import com.shioh.sengoku.commands.SpawnPatrolCommand;
import com.shioh.sengoku.commands.SpawnYukiOnnaCommand;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.BanditEntity;
import com.shioh.sengoku.entity.RoninEntity;
import com.shioh.sengoku.entity.ai.BanditPatrolSpawner;
import com.shioh.sengoku.entity.ai.ClanPatrolSpawner;
import com.shioh.sengoku.entity.ai.KuchisakaOnnaPatrolSpawner;
import com.shioh.sengoku.entity.ai.NightZombiePatrolSpawner;
import com.shioh.sengoku.entity.ai.ShinobiPatrolSpawner;
import com.shioh.sengoku.entity.ai.YukiOnnaPatrolSpawner;
import com.shioh.sengoku.event.RavagerSurfaceSpawnHandler;
import com.shioh.sengoku.event.SengokuDespawnHandler;
import com.shioh.sengoku.fabric.FabricEventManager;
import com.shioh.sengoku.fabric.HorsePatrolManager;
import com.shioh.sengoku.fabric.TickHandler;
import com.shioh.sengoku.init.DaimyoArmorMaterialReg;
import com.shioh.sengoku.init.DaimyoNetheriteArmorMaterialReg;
import com.shioh.sengoku.init.GrassBedBlockReg;
import com.shioh.sengoku.init.GrassBedItemInit;
import com.shioh.sengoku.init.HatArmorMaterialReg;
import com.shioh.sengoku.init.HatItemReg;
import com.shioh.sengoku.init.IronSandReg;
import com.shioh.sengoku.init.KenseiItemReg;
import com.shioh.sengoku.init.POIReplacer;
import com.shioh.sengoku.init.SakeItemReg;
import com.shioh.sengoku.init.SeigunItemReg;
import com.shioh.sengoku.init.ShinobiArmorMaterialReg;
import com.shioh.sengoku.init.ShinobiItemReg;
import com.shioh.sengoku.init.TamahaganeItemReg;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.init.TansuItemReg;
import com.shioh.sengoku.init.ThrowableArrowReg;
import com.shioh.sengoku.init.ZenGardenReg;
import com.shioh.sengoku.materialpack.MaterialPackLoader;
import com.shioh.sengoku.network.CastleCombatMusicPayload;
import com.shioh.sengoku.network.CastleCombatMusicSync;
import com.shioh.sengoku.network.CastleMusicPayload;
import com.shioh.sengoku.network.CastleMusicSync;
import com.shioh.sengoku.network.CombatBasicMusicPayload;
import com.shioh.sengoku.network.CombatBasicMusicSync;
import com.shioh.sengoku.network.CombatRyuguMusicPayload;
import com.shioh.sengoku.network.CombatRyuguMusicSync;
import com.shioh.sengoku.network.CombatYomiMusicPayload;
import com.shioh.sengoku.network.CombatYomiMusicSync;
import com.shioh.sengoku.network.DebugDataPayload;
import com.shioh.sengoku.network.DebugTogglePayload;
import com.shioh.sengoku.network.PatrolMusicPayload;
import com.shioh.sengoku.network.PatrolMusicSync;
import com.shioh.sengoku.network.PigRetaliationManager;
import com.shioh.sengoku.network.PlayerPoisePayload;
import com.shioh.sengoku.network.RaidMusicPayload;
import com.shioh.sengoku.network.RaidMusicSync;
import com.shioh.sengoku.network.ShinobiLordMusicPayload;
import com.shioh.sengoku.network.ShinobiMusicPayload;
import com.shioh.sengoku.network.ShinobiMusicSync;
import com.shioh.sengoku.network.TatarigamiMusicPayload;
import com.shioh.sengoku.network.TatarigamiMusicSync;
import com.shioh.sengoku.network.VillageMusicPayload;
import com.shioh.sengoku.network.VillageMusicSync;
import com.shioh.sengoku.network.WarlordMusicPayload;
import com.shioh.sengoku.network.WarlordMusicSync;
import com.shioh.sengoku.network.WarmWaterConfigPayload;
import com.shioh.sengoku.network.WarmWaterConfigSync;
import com.shioh.sengoku.network.YukiOnnaMusicPayload;
import com.shioh.sengoku.network.YukiOnnaMusicSync;
import com.shioh.sengoku.particle.ModParticles;
import com.shioh.sengoku.platform.FabricPlatformHelper;
import com.shioh.sengoku.recipes.ModSakeBrewingRecipes;
import com.shioh.sengoku.registry.CreativeModeTabHandler;
import com.shioh.sengoku.registry.EnchantmentRegistry;
import com.shioh.sengoku.registry.FabricLootTableModifier;
import com.shioh.sengoku.registry.ModBlockEntities;
import com.shioh.sengoku.registry.ModEffects;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.registry.ModMenuTypes;
import com.shioh.sengoku.registry.ModSpawnEggs;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.registry.SengokuBlocks;
import com.shioh.sengoku.registry.SengokuFeatures;
import com.shioh.sengoku.registry.SengokuTreeDecorators;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.registry.WeaponRegistry;
import com.shioh.sengoku.registry.helper.Reggie;
import com.shioh.sengoku.registry.helper.Reginald;
import com.shioh.sengoku.spawn.GakiSpawner;
import com.shioh.sengoku.spawn.GashadokuroSpawner;
import com.shioh.sengoku.spawn.GoryoSpawner;
import com.shioh.sengoku.spawn.IkuchiSpawner;
import com.shioh.sengoku.spawn.OmukadePatrolSpawner;
import com.shioh.sengoku.spawn.UmiBozuSpawner;
import com.shioh.sengoku.spawn.UmiInuSpawner;
import com.shioh.sengoku.spawn.UmiNyoboSpawner;
import com.shioh.sengoku.system.BabyZombieMountOptimizer;
import com.shioh.sengoku.system.CoralProtectionSystem;
import com.shioh.sengoku.system.MistWeatherSystem;
import com.shioh.sengoku.system.MobEffectOptimizer;
import com.shioh.sengoku.util.BedShapeState;
import com.shioh.sengoku.villager.VillagerTradeLoader;
import com.shioh.sengoku.worldgen.ModStructurePoolElements;
import com.shioh.sengoku.worldgen.ModStructureTypes;
import com.shioh.sengoku.worldgen.StructureExclusionZoneExample;
import java.lang.reflect.Method;
import java.util.Random;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarted;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarting;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.StartDataPackReload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.VillagerInteractionRegistries;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.food.VillagerFood;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class sengokuFabric implements ModInitializer {
   public static final String MODID = "sengoku";
   public static final Logger LOGGER = LoggerFactory.getLogger("sengoku");
   public static final boolean bettercombat_mod_loaded = FabricLoader.getInstance().isModLoaded("bettercombat");
   public static final boolean bronze_mod_loaded = FabricLoader.getInstance().isModLoaded("bronze");
   public static final boolean DISABLE_CHUNK_CRANE_SPAWNER = true;
   public static final Reginald REGISTRARS = new Reginald();
   public static final Reggie<Item> ITEM_REGISTRAR = REGISTRARS.get(Registries.ITEM);

   public void onInitialize() {
      LOGGER.info("=== SENGOKU MOD INITIALIZING ===");

      try {
         PayloadTypeRegistry.clientboundPlay().register(VillageMusicPayload.TYPE, VillageMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(RaidMusicPayload.TYPE, RaidMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(YukiOnnaMusicPayload.TYPE, YukiOnnaMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CastleMusicPayload.TYPE, CastleMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CastleCombatMusicPayload.TYPE, CastleCombatMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(ShinobiMusicPayload.TYPE, ShinobiMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(ShinobiLordMusicPayload.TYPE, ShinobiLordMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(WarlordMusicPayload.TYPE, WarlordMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(PatrolMusicPayload.TYPE, PatrolMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CombatBasicMusicPayload.TYPE, CombatBasicMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CombatYomiMusicPayload.TYPE, CombatYomiMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CombatRyuguMusicPayload.TYPE, CombatRyuguMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(TatarigamiMusicPayload.TYPE, TatarigamiMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(WarmWaterConfigPayload.TYPE, WarmWaterConfigPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(PlayerPoisePayload.TYPE, PlayerPoisePayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(DebugTogglePayload.TYPE, DebugTogglePayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(DebugDataPayload.TYPE, DebugDataPayload.CODEC);
      } catch (Throwable var20) {
      }

      ModEffects.initialize();
      ModParticles.register();

      try {
         ParticleRegistry.init();
      } catch (Throwable var19) {
      }

      ModEntities.register();
      LOGGER.info("[sengoku] Startup complete — spawn debug logging enabled");

      try {
         FabricDefaultAttributeRegistry.register(
            EntityTypes.AXOLOTL,
            Axolotl.createAttributes().add(Attributes.MOVEMENT_SPEED, 0.12).add(Attributes.FOLLOW_RANGE, 6.0).add(Attributes.ATTACK_DAMAGE, 4.0).build()
         );
         LOGGER.info("Overrode Axolotl attributes: movement speed lowered for ambush behavior");
      } catch (Throwable var18) {
      }

      ModSpawnEggs.register();

      try {
         BiomeModifications.addSpawn(
            BiomeSelectors.tag(TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_yellow_birds"))),
            MobCategory.CREATURE,
            EntityTypes.PARROT,
            10,
            1,
            2
         );
         BiomeModifications.addSpawn(
            BiomeSelectors.tag(TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_red_blue_birds"))),
            MobCategory.CREATURE,
            EntityTypes.PARROT,
            8,
            1,
            2
         );
         BiomeModifications.addSpawn(
            BiomeSelectors.tag(TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_grey_birds"))),
            MobCategory.CREATURE,
            EntityTypes.PARROT,
            6,
            1,
            1
         );
         BiomeModifications.addSpawn(
            BiomeSelectors.tag(TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_green_birds"))),
            MobCategory.CREATURE,
            EntityTypes.PARROT,
            10,
            1,
            2
         );
         BiomeModifications.addSpawn(
            BiomeSelectors.tag(TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "spawns_blue_birds"))),
            MobCategory.CREATURE,
            EntityTypes.PARROT,
            7,
            1,
            2
         );
         LOGGER.info("Registered biome-tag-based parrot spawns (color-split)");
      } catch (Throwable var17) {
      }

      try {
         GoryoSpawner.register();
      } catch (Throwable var16) {
      }

      try {
         GakiSpawner.register();
      } catch (Throwable var15) {
      }

      try {
         OmukadePatrolSpawner.register();
      } catch (Throwable var14) {
      }

      try {
         GashadokuroSpawner.register();
      } catch (Throwable var13) {
      }

      try {
         IkuchiSpawner.register();
      } catch (Throwable var12) {
      }

      try {
         UmiBozuSpawner.register();
      } catch (Throwable var11) {
      }

      try {
         UmiNyoboSpawner.register();
      } catch (Throwable var10) {
      }

      try {
         UmiInuSpawner.register();
      } catch (Throwable var9) {
      }

      try {
         SengokuDespawnHandler.register();
      } catch (Throwable var8) {
      }

      LOGGER.info("About to call registerRaidMembers()...");
      this.registerRaidMembers();
      LOGGER.info("Finished registerRaidMembers(), about to call registerRaidHorseSpawner()...");
      this.registerRaidHorseSpawner();
      LOGGER.info("Finished registerRaidHorseSpawner().");
      ServerEntityEvents.ENTITY_LOAD.register((Load)(entity, world) -> {
         try {
            if (entity.getType() == ModEntities.WARLORD && entity instanceof Mob mob) {
               mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(KenseiItemReg.DAIMYO_KABUTO));
               mob.setDropChance(EquipmentSlot.HEAD, 0.0F);
               mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(KenseiItemReg.DAIMYO_DO));
               mob.setDropChance(EquipmentSlot.CHEST, 0.0F);
               mob.setItemSlot(EquipmentSlot.LEGS, new ItemStack(KenseiItemReg.DAIMYO_HAIDATE));
               mob.setDropChance(EquipmentSlot.LEGS, 0.0F);
               mob.setItemSlot(EquipmentSlot.FEET, new ItemStack(KenseiItemReg.DAIMYO_KUSAZURI));
               mob.setDropChance(EquipmentSlot.FEET, 0.0F);
               mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(KenseiItemReg.BLADE_OF_THE_KENSEI));
               mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            }

            if (entity.getType() == ModEntities.ONI_BRUTE && entity instanceof Mob oniMob) {
               try {
                  oniMob.setBaby(false);
               } catch (Throwable var6x) {
               }

               try {
                  Random r = new Random();
                  if (r.nextDouble() < 0.25) {
                     Item item = (Item)BuiltInRegistries.ITEM.getValue(asId("stone_kanabo"));
                     if (item != null) {
                        oniMob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
                        oniMob.setDropChance(EquipmentSlot.MAINHAND, 0.5F);
                     }
                  }
               } catch (Throwable var5x) {
               }
            }
         } catch (Throwable var7x) {
         }
      });
      ThrowableArrowReg.registerItems();

      try {
         SengokuConfig cfg = SengokuConfig.getInstance();
         cfg.warmWaterEnabled = true;
         cfg.save();
         LOGGER.info("warmWaterEnabled set to true on startup");
      } catch (Throwable var7) {
      }

      DaimyoArmorMaterialReg.register();
      DaimyoNetheriteArmorMaterialReg.register();
      KenseiItemReg.registerItems();
      ShinobiArmorMaterialReg.register();
      ShinobiItemReg.registerItems();
      HatArmorMaterialReg.register();
      HatItemReg.registerItems();
      IronSandReg.registerBlocks();
      IronSandReg.registerItems();
      ZenGardenReg.registerBlocks();
      ZenGardenReg.registerItems();
      TamahaganeItemReg.registerItems();
      SeigunItemReg.registerItems();
      GrassBedBlockReg.registerBedBlocks();
      GrassBedItemInit.registerBedItems();
      ModBlockEntities.register();
      ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((StartDataPackReload)(server, resourceManager) -> {
         BedShapeState.needsToBeChecked = true;
         BedShapeState.silent = false;
      });
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)server -> {
         FabricPlatformHelper.setCurrentMinecraftServer(server);
         if (server.isDedicatedServer()) {
            BedShapeState.ServerConfig.checkServerConfig();
         }
      });
      ServerLifecycleEvents.SERVER_STARTED.register((ServerStarted)server -> {
         FabricPlatformHelper.setCurrentMinecraftServer(server);
         BedShapeState.needsToBeChecked = true;
         BedShapeState.silent = false;
         HorsePatrolManager.register();
      });
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            BanditPatrolSpawner.INSTANCE.tick(level, true, false);
         }
      }));
      RavagerSurfaceSpawnHandler.register();
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> FabricPlatformHelper.clearCurrentMinecraftServer());
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            YukiOnnaPatrolSpawner.INSTANCE.tick(level, true, false);
         }
      }));
      ServerTickEvents.END_SERVER_TICK
         .register(
            (EndTick)server -> server.getAllLevels()
               .forEach(
                  level -> {
                     try {
                        if (!level.dimensionType().hasSkyLight()) {
                           return;
                        }

                        if (level.isRaining() || level.isThundering()) {
                           return;
                        }

                        level.players()
                           .forEach(
                              p -> {
                                 try {
                                    AABB box = new AABB(p.blockPosition()).inflate(256.0);

                                    for (Entity ent : level.getEntities(
                                       (Entity)null,
                                       box,
                                       entx -> entx.getType() == ModEntities.YUKI_ONNA && !(entx instanceof Mob mob && mob.isPersistenceRequired())
                                    )) {
                                       try {
                                          ent.discard();
                                       } catch (Throwable var7x) {
                                       }
                                    }
                                 } catch (Throwable var8x) {
                                 }
                              }
                           );
                     } catch (Throwable var2x) {
                     }
                  }
               )
         );
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            ClanPatrolSpawner.INSTANCE.tick(level, true, false);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            NightZombiePatrolSpawner.INSTANCE.tick(level, true, false);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            KuchisakaOnnaPatrolSpawner.INSTANCE.tick(level, true, false);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            ShinobiPatrolSpawner.INSTANCE.tick(level, true, false);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            MistWeatherSystem.serverTick(level);
         }
      }));
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)server -> MistWeatherSystem.clearAll());
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> MistWeatherSystem.clearAll());
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            VillageMusicSync.serverTick(level);
            WarmWaterConfigSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            CastleMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            CastleCombatMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            RaidMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            YukiOnnaMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            ShinobiMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            WarlordMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         try {
            TatarigamiMusicSync.serverTick(level);
         } catch (Throwable var2x) {
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            PatrolMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            CombatBasicMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimension() == Level.NETHER) {
            CombatYomiMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimension() == Level.END) {
            CombatRyuguMusicSync.serverTick(level);
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         if (level.dimensionType().hasSkyLight()) {
            try {
               PigRetaliationManager.serverTick(level);
            } catch (Throwable var2x) {
            }
         }
      }));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> server.getAllLevels().forEach(level -> {
         try {
            if (level.dimension() == Level.END) {
               CoralProtectionSystem.serverTick(level);
            }
         } catch (Throwable var2x) {
         }
      }));
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, registryAccess, environment) -> registerCommands(dispatcher));
      MaterialPackLoader.loadPacks();
      SengokuBlocks.init();

      try {
         SengokuTreeDecorators.register();
      } catch (Throwable var6) {
      }

      try {
         SengokuFeatures.register();
         LOGGER.info("SengokuFeatures registered OK");
      } catch (Throwable var5) {
         LOGGER.error("SengokuFeatures.register FAILED", var5);
      }

      SoundRegistry.init();
      WeaponRegistry.init();
      EnchantmentRegistry.init();
      REGISTRARS.registerAll();
      if (FabricLoader.getInstance().isModLoaded("sengoku")) {
         LOGGER.info("- Basic Weapons Loaded -");
      }

      TansuBlockReg.registerBlocks();
      TansuItemReg.registerItems();
      SakeItemReg.registerItems();
      ModMenuTypes.register();
      ModSakeBrewingRecipes.load();
      POIReplacer.replaceFishermanPOI(TansuBlockReg.FISHING_NET);
      FabricEventManager.init();

      try {
         VillagerTradeLoader.init();
         LOGGER.info("Villager trading system initialized successfully");
      } catch (Throwable e) {
         LOGGER.warn("Failed to initialize villager trading system", e);
      }

      try {
         UseBlockCallback.EVENT.register((UseBlockCallback)(player, world, hand, hitResult) -> {
            try {
               if (world == null || hitResult == null) {
                  return InteractionResult.PASS;
               }

               BlockPos pos = hitResult.getBlockPos();
               BlockState state = world.getBlockState(pos);
               if (!(state.getBlock() instanceof BeehiveBlock)) {
                  return InteractionResult.PASS;
               }

               ItemStack stack = player.getItemInHand(hand);
               if (stack == null) {
                  return InteractionResult.PASS;
               }

               if (stack.getItem() == Items.GLASS_BOTTLE) {
                  return InteractionResult.FAIL;
               }

               if (stack.getItem() == Items.SHEARS) {
                  int honey = 0;

                  try {
                     honey = (Integer)state.getValue(BeehiveBlock.HONEY_LEVEL);
                  } catch (Exception e) {
                     return InteractionResult.PASS;
                  }

                  if (honey >= 5) {
                     if (!world.isClientSide()) {
                        ItemStack drop = new ItemStack(Items.PAPER, 3);
                        ItemEntity ent = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
                        world.addFreshEntity(ent);
                        stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                        world.setBlock(pos, (BlockState)state.setValue(BeehiveBlock.HONEY_LEVEL, 0), 3);
                     }

                     return InteractionResult.SUCCESS;
                  }
               }
            } catch (Throwable var11x) {
            }

            return InteractionResult.PASS;
         });
      } catch (Throwable var3) {
      }

      FabricLootTableModifier.init();
      CreativeModeTabHandler.buildContents();
      TickHandler.register();
      LOGGER.info("Registering datapack performance optimizations...");
      MobEffectOptimizer.register();
      LOGGER.info("✓ Mob effect optimizer registered (expected +5-10 FPS)");
      BabyZombieMountOptimizer.register();
      LOGGER.info("✓ Baby zombie mount optimizer registered (expected +5-10 FPS)");
      ModStructureTypes.init();
      ModStructurePoolElements.init();
      StructureExclusionZoneExample.register();
      this.registerComposterItems();
      this.registerVillagerPlantableItems();
      this.registerPottedPlants();
      boolean doorAiDebug = false;

      try {
         String v = System.getProperty("sengoku.debug.doorai", "");
         if (!v.isEmpty()) {
            doorAiDebug = v.equalsIgnoreCase("true") || v.equals("1");
         } else {
            doorAiDebug = FabricLoader.getInstance().isDevelopmentEnvironment();
         }
      } catch (Throwable var21) {
      }

      LOGGER.info("[Sengoku] DoorAI debug enabled: {}", doorAiDebug);
   }

   public static Identifier asId(String path) {
      return Identifier.parse("sengoku:" + path);
   }

   private void registerComposterItems() {
      DefaultItemComponentEvents.MODIFY.register(context -> {
         Compostable low = new Compostable(ContextIntProviders.COMPOSTABLE_LOW);
         Compostable lowMedium = new Compostable(ContextIntProviders.COMPOSTABLE_LOW_MEDIUM);
         context.modify(TansuItemReg.TEA_LEAF, builder -> builder.set(DataComponents.COMPOSTABLE, low));
         context.modify(TansuItemReg.TEA_SEEDS, builder -> builder.set(DataComponents.COMPOSTABLE, low));
         context.modify(TansuItemReg.RAMIE_I, builder -> builder.set(DataComponents.COMPOSTABLE, low));
         context.modify(TansuItemReg.RAMIE_FIBER, builder -> builder.set(DataComponents.COMPOSTABLE, lowMedium));
         context.modify(TansuItemReg.RICE_I, builder -> builder.set(DataComponents.COMPOSTABLE, lowMedium));
         context.modify(Items.HONEYCOMB, builder -> builder.set(DataComponents.COMPOSTABLE, low));

         try {
            context.modify(SengokuBlocks.BLOODGOOD_LEAVES.asItem(), builder -> builder.set(DataComponents.COMPOSTABLE, low));
            context.modify(SengokuBlocks.WEEPING_WILLOW_LEAVES.asItem(), builder -> builder.set(DataComponents.COMPOSTABLE, low));
         } catch (Throwable var4) {
         }

         try {
            context.modify(SengokuBlocks.MAPLE_SAPLING.asItem(), builder -> builder.set(DataComponents.COMPOSTABLE, low));
            context.modify(SengokuBlocks.GINKGO_SAPLING.asItem(), builder -> builder.set(DataComponents.COMPOSTABLE, low));
         } catch (Throwable var3) {
         }
      });
      LOGGER.info("Registered tea, ramie, and rice items for composters");
   }

   private void registerVillagerPlantableItems() {
      VillagerInteractionRegistries.registerGatherableItem(TansuItemReg.TEA_LEAF);
      VillagerInteractionRegistries.registerGatherableItem(TansuItemReg.TEA_SEEDS);
      VillagerInteractionRegistries.registerGatherableItem(TansuItemReg.RAMIE_I);
      VillagerInteractionRegistries.registerGatherableItem(TansuItemReg.RAMIE_FIBER);
      VillagerInteractionRegistries.registerGatherableItem(TansuItemReg.RICE_I);
      DefaultItemComponentEvents.MODIFY.register(context -> {
         VillagerFood food = new VillagerFood(4);
         context.modify(TansuItemReg.TEA_SEEDS, builder -> builder.set(DataComponents.VILLAGER_FOOD, food));
         context.modify(TansuItemReg.RAMIE_I, builder -> builder.set(DataComponents.VILLAGER_FOOD, food));
         context.modify(TansuItemReg.RICE_I, builder -> builder.set(DataComponents.VILLAGER_FOOD, food));
      });
      LOGGER.info("Registered tea and ramie for villager farming (rice requires manual planting)");
   }

   private void registerPottedPlants() {
      try {
         try {
            Class<?> fpClass = FlowerPotBlock.class;
            Method[] methods = fpClass.getDeclaredMethods();

            for (Method m : methods) {
               if (m.getName().equals("registerPlant")) {
                  m.setAccessible(true);

                  try {
                     m.invoke(null, SengokuBlocks.MAPLE_SAPLING, SengokuBlocks.POTTED_MAPLE_SAPLING);
                     m.invoke(null, SengokuBlocks.GINKGO_SAPLING, SengokuBlocks.POTTED_GINKGO_SAPLING);
                     LOGGER.info("Registered potted saplings for maple and ginkgo via reflection (Block,Block)");
                     break;
                  } catch (Throwable var9) {
                     try {
                        m.invoke(null, asId("maple_sapling"), SengokuBlocks.POTTED_MAPLE_SAPLING);
                        m.invoke(null, asId("ginkgo_sapling"), SengokuBlocks.POTTED_GINKGO_SAPLING);
                        LOGGER.info("Registered potted saplings for maple and ginkgo via reflection (Identifier,Block)");
                        break;
                     } catch (Throwable var8) {
                     }
                  }
               }
            }
         } catch (Throwable var10) {
         }
      } catch (Throwable var11) {
      }
   }

   private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
      SpawnPatrolCommand.register(dispatcher);
      SengokuDebugCommand.register(dispatcher);
      SpawnNightZombiePatrolCommand.register(dispatcher);
      SpawnKuchisakeOnnaCommand.register(dispatcher);
      SpawnClanPatrolCommand.register(dispatcher);
      MistWeatherCommand.register(dispatcher);
      SpawnYukiOnnaCommand.register(dispatcher);
      ResetYukiOnnaCommand.register(dispatcher);
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("setbedshape")
                     .requires(source -> Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(source) && source.getServer().isDedicatedServer()))
                  .executes(context -> {
                     ((CommandSourceStack)context.getSource()).sendFailure(Component.translatable("commands.setbedshape.warn"));
                     return -1;
                  }))
               .then(Commands.literal("vanilla").executes(context -> {
                  BedShapeState.isPillowedPackActive = false;
                  BedShapeState.isPillowedConnectedPackActive = false;
                  BedShapeState.ServerConfig.writeServerConfig();
                  BedShapeState.needsToBeChecked = false;
                  ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.translatable("commands.setbedshape.vanilla"), true);
                  return 0;
               })))
            .then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("pillowed").executes(context -> {
               ((CommandSourceStack)context.getSource()).sendFailure(Component.translatable("commands.setbedshape.pillowed.warn"));
               return -1;
            })).then(Commands.literal("connected").executes(context -> {
               BedShapeState.isPillowedConnectedPackActive = true;
               BedShapeState.isPillowedPackActive = false;
               BedShapeState.ServerConfig.writeServerConfig();
               BedShapeState.needsToBeChecked = false;
               ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.translatable("commands.setbedshape.pillowed.connected"), true);
               return 2;
            }))).then(Commands.literal("unconnected").executes(context -> {
               BedShapeState.isPillowedConnectedPackActive = false;
               BedShapeState.isPillowedPackActive = true;
               BedShapeState.ServerConfig.writeServerConfig();
               BedShapeState.needsToBeChecked = false;
               ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.translatable("commands.setbedshape.pillowed.unconnected"), true);
               return 1;
            })))
      );
   }

   private void registerRaidMembers() {
      LOGGER.info("Skipping raid registration - Minecraft 1.21.1 uses hardcoded RaiderType enum");
      LOGGER.info("Bandits/Ronin can be spawned manually during raids for testing");
   }

   private void registerRaidHorseSpawner() {
      ServerEntityEvents.ENTITY_LOAD.register((Load)(entity, world) -> {
         if (entity instanceof BanditEntity || entity instanceof RoninEntity) {
            Mob raider = (Mob)entity;
            if (raider instanceof Raider raiderEntity && raiderEntity.hasActiveRaid() && world.getRandom().nextFloat() < 0.6F) {
               Horse horse = (Horse)EntityTypes.HORSE.create(world.getLevel(), EntitySpawnReason.EVENT);
               if (horse != null) {
                  horse.snapTo(raider.getX(), raider.getY(), raider.getZ(), raider.getYRot(), 0.0F);
                  horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.35);
                  horse.setTamed(true);
                  horse.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
                  if (world.getRandom().nextFloat() < 0.7F) {
                     horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.IRON_HORSE_ARMOR));
                  } else {
                     horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.LEATHER_HORSE_ARMOR));
                  }

                  world.getLevel().addFreshEntity(horse);
                  raider.startRiding(horse, true, false);
                  LOGGER.debug("Spawned raid horse for {}", raider.getClass().getSimpleName());
               }
            }
         }
      });
   }

   public static SoundEvent getGiantFootsteps() {
      return SoundRegistry.GIANT_FOOTSTEPS;
   }
}
