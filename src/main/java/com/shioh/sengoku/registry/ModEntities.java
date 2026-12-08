package com.shioh.sengoku.registry;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.entity.AkugyoEntity;
import com.shioh.sengoku.entity.BanditEntity;
import com.shioh.sengoku.entity.CrowEntity;
import com.shioh.sengoku.entity.DragonArmsEntity;
import com.shioh.sengoku.entity.DragonHeadEntity;
import com.shioh.sengoku.entity.DragonNeckEntity;
import com.shioh.sengoku.entity.DragonPartEndEntity;
import com.shioh.sengoku.entity.DragonPartEntity;
import com.shioh.sengoku.entity.DragonPartThinEntity;
import com.shioh.sengoku.entity.DragonTailEntity;
import com.shioh.sengoku.entity.GakiEntity;
import com.shioh.sengoku.entity.GoryoEntity;
import com.shioh.sengoku.entity.HitotsumeNyudoEntity;
import com.shioh.sengoku.entity.IkuchiEndEntity;
import com.shioh.sengoku.entity.IkuchiEntity;
import com.shioh.sengoku.entity.IkuchiPartEntity;
import com.shioh.sengoku.entity.KamiikeHimeEntity;
import com.shioh.sengoku.entity.KobayakawaAshigaruEntity;
import com.shioh.sengoku.entity.KobayakawaSamuraiEntity;
import com.shioh.sengoku.entity.KobayakawaSoheiEntity;
import com.shioh.sengoku.entity.KojinEntity;
import com.shioh.sengoku.entity.KunaiEntity;
import com.shioh.sengoku.entity.MacaqueEntity;
import com.shioh.sengoku.entity.MaikubiEntity;
import com.shioh.sengoku.entity.NingyoEntity;
import com.shioh.sengoku.entity.OmukadeEndEntity;
import com.shioh.sengoku.entity.OmukadeEntity;
import com.shioh.sengoku.entity.OmukadePartEntity;
import com.shioh.sengoku.entity.OniBruteEntity;
import com.shioh.sengoku.entity.OnikumaEntity;
import com.shioh.sengoku.entity.RedCrownedCraneEntity;
import com.shioh.sengoku.entity.RoninEntity;
import com.shioh.sengoku.entity.SarugamiEntity;
import com.shioh.sengoku.entity.SatomiAshigaruEntity;
import com.shioh.sengoku.entity.SatomiSamuraiEntity;
import com.shioh.sengoku.entity.SatomiSoheiEntity;
import com.shioh.sengoku.entity.ShinobiLordEntity;
import com.shioh.sengoku.entity.ShiryoEntity;
import com.shioh.sengoku.entity.TakedaAshigaruEntity;
import com.shioh.sengoku.entity.TakedaSamuraiEntity;
import com.shioh.sengoku.entity.TakedaSoheiEntity;
import com.shioh.sengoku.entity.UmiBozuEntity;
import com.shioh.sengoku.entity.UmiInuEntity;
import com.shioh.sengoku.entity.UmiNyoboEntity;
import com.shioh.sengoku.entity.WarlordEntity;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.FluidState;

public class ModEntities {
   private static <T extends Entity> EntityType<T> register(String name, Builder<T> builder) {
      ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", name));
      return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
   }

   public static final EntityType<KunaiEntity> KUNAI = register(
      "kunai",
      Builder.<KunaiEntity>of(KunaiEntity::new, MobCategory.MISC)
         .sized(0.5F, 0.5F)
         .clientTrackingRange(4)
         .updateInterval(20)
   );
   public static final EntityType<BanditEntity> BANDIT = register(
      "bandit",
      Builder.<BanditEntity>of(BanditEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<RoninEntity> RONIN = register(
      "ronin",
      Builder.<RoninEntity>of(RoninEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<GoryoEntity> GORYO = register(
      "goryo",
      Builder.<GoryoEntity>of(GoryoEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
         .fireImmune()
   );
   public static final EntityType<ShiryoEntity> SHIRYO = register(
      "shiryo",
      Builder.<ShiryoEntity>of(ShiryoEntity::new, MobCategory.CREATURE)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
         .fireImmune()
   );
   public static final EntityType<UmiNyoboEntity> UMI_NYOBO = register(
      "umi_nyobo",
      Builder.<UmiNyoboEntity>of(UmiNyoboEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<OniBruteEntity> ONI_BRUTE = register(
      "oni_brute",
      Builder.<OniBruteEntity>of(OniBruteEntity::new, MobCategory.MONSTER)
         .sized(1.2F, 3.6F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<MaikubiEntity> MAIKUBI = register(
      "maikubi",
      Builder.<MaikubiEntity>of(MaikubiEntity::new, MobCategory.MONSTER)
         .sized(0.9F, 3.5F)
         .clientTrackingRange(10)
         .updateInterval(3)
         .fireImmune()
   );
   public static final EntityType<WarlordEntity> WARLORD = register(
      "warlord",
      Builder.<WarlordEntity>of(WarlordEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<ShinobiLordEntity> SHINOBI_LORD = register(
      "shinobi_lord",
      Builder.<ShinobiLordEntity>of(ShinobiLordEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<KobayakawaAshigaruEntity> KOBAYAKAWA_ASHIGARU = register(
      "kobayakawa_ashigaru",
      Builder.<KobayakawaAshigaruEntity>of(KobayakawaAshigaruEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<KobayakawaSamuraiEntity> KOBAYAKAWA_SAMURAI = register(
      "kobayakawa_samurai",
      Builder.<KobayakawaSamuraiEntity>of(KobayakawaSamuraiEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<KobayakawaSoheiEntity> KOBAYAKAWA_SOHEI = register(
      "kobayakawa_sohei",
      Builder.<KobayakawaSoheiEntity>of(KobayakawaSoheiEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<TakedaAshigaruEntity> TAKEDA_ASHIGARU = register(
      "takeda_ashigaru",
      Builder.<TakedaAshigaruEntity>of(TakedaAshigaruEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<TakedaSamuraiEntity> TAKEDA_SAMURAI = register(
      "takeda_samurai",
      Builder.<TakedaSamuraiEntity>of(TakedaSamuraiEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<TakedaSoheiEntity> TAKEDA_SOHEI = register(
      "takeda_sohei",
      Builder.<TakedaSoheiEntity>of(TakedaSoheiEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<SatomiAshigaruEntity> SATOMI_ASHIGARU = register(
      "satomi_ashigaru",
      Builder.<SatomiAshigaruEntity>of(SatomiAshigaruEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<SatomiSamuraiEntity> SATOMI_SAMURAI = register(
      "satomi_samurai",
      Builder.<SatomiSamuraiEntity>of(SatomiSamuraiEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<SatomiSoheiEntity> SATOMI_SOHEI = register(
      "satomi_sohei",
      Builder.<SatomiSoheiEntity>of(SatomiSoheiEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<YukiOnnaEntity> YUKI_ONNA = register(
      "yuki_onna",
      Builder.<YukiOnnaEntity>of(YukiOnnaEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.8F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<OnikumaEntity> ONIKUMA = register(
      "onikuma",
      Builder.<OnikumaEntity>of(OnikumaEntity::new, MobCategory.MONSTER)
         .sized(1.2F, 2.8F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<GakiEntity> GAKI = register(
      "gaki",
      Builder.<GakiEntity>of(GakiEntity::new, MobCategory.MONSTER)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<KojinEntity> KOJIN = register(
      "kojin",
      Builder.<KojinEntity>of(KojinEntity::new, MobCategory.WATER_CREATURE)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<NingyoEntity> NINGYO = register(
      "ningyo",
      Builder.<NingyoEntity>of(NingyoEntity::new, MobCategory.WATER_CREATURE)
         .sized(0.6F, 1.95F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<KamiikeHimeEntity> KAMIIKE_HIME = register(
      "kamiike_hime",
      Builder.<KamiikeHimeEntity>of(KamiikeHimeEntity::new, MobCategory.WATER_CREATURE)
         .sized(0.85F, 0.85F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<AkugyoEntity> AKUGYO = register(
      "akugyo",
      Builder.<AkugyoEntity>of(AkugyoEntity::new, MobCategory.WATER_CREATURE)
         .sized(4.2F, 4.2F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<UmiInuEntity> UMI_INU = register(
      "umi_inu",
      Builder.<UmiInuEntity>of(UmiInuEntity::new, MobCategory.WATER_CREATURE)
         .sized(0.85F, 0.85F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<IkuchiEntity> IKUCHI = register(
      "ikuchi",
      Builder.<IkuchiEntity>of(IkuchiEntity::new, MobCategory.WATER_CREATURE)
         .sized(3.0F, 3.0F)
         .clientTrackingRange(10)
         .updateInterval(3)
   );
   public static final EntityType<IkuchiPartEntity> IKUCHI_PART = register(
      "ikuchi_part",
      Builder.<IkuchiPartEntity>of(IkuchiPartEntity::new, MobCategory.WATER_CREATURE)
         .sized(2.4F, 2.0F)
         .clientTrackingRange(10)
         .updateInterval(3)
   );
   public static final EntityType<IkuchiEndEntity> IKUCHI_END = register(
      "ikuchi_end",
      Builder.<IkuchiEndEntity>of(IkuchiEndEntity::new, MobCategory.WATER_CREATURE)
         .sized(2.4F, 1.8F)
         .clientTrackingRange(10)
         .updateInterval(3)
   );
   public static final EntityType<UmiBozuEntity> UMI_BOZU = register(
      "umi_bozu",
      Builder.<UmiBozuEntity>of(UmiBozuEntity::new, MobCategory.WATER_CREATURE)
         .sized(3.5F, 8.0F)
         .clientTrackingRange(12)
         .updateInterval(3)
   );
   public static final EntityType<SarugamiEntity> SARUGAMI = register(
      "sarugami",
      Builder.<SarugamiEntity>of(SarugamiEntity::new, MobCategory.MONSTER)
         .sized(0.65F, 2.05F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<HitotsumeNyudoEntity> HITOTSUME_NYUDO = register(
      "hitotsume_nyudo",
      Builder.<HitotsumeNyudoEntity>of(HitotsumeNyudoEntity::new, MobCategory.MONSTER)
         .sized(1.8F, 4.5F)
         .clientTrackingRange(10)
         .updateInterval(3)
   );
   public static final EntityType<RedCrownedCraneEntity> RED_CROWNED_CRANE = register(
      "red_crowned_crane",
      Builder.<RedCrownedCraneEntity>of(RedCrownedCraneEntity::new, MobCategory.CREATURE)
         .sized(0.7F, 1.4F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<MacaqueEntity> MACAQUE = register(
      "macaque",
      Builder.<MacaqueEntity>of(MacaqueEntity::new, MobCategory.CREATURE)
         .sized(0.6F, 0.9F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<CrowEntity> CROW = register(
      "crow",
      Builder.<CrowEntity>of(CrowEntity::new, MobCategory.CREATURE)
         .sized(0.5F, 0.9F)
         .clientTrackingRange(8)
         .updateInterval(3)
   );
   public static final EntityType<OmukadeEntity> OMUKADE = register(
      "omukade",
      Builder.<OmukadeEntity>of(OmukadeEntity::new, MobCategory.MONSTER)
         .sized(2.15F, 1.3F)
         .clientTrackingRange(10)
         .updateInterval(3)
   );
   public static final EntityType<OmukadePartEntity> OMUKADE_PART = register(
      "omukade_part",
      Builder.<OmukadePartEntity>of(OmukadePartEntity::new, MobCategory.MONSTER)
         .sized(1.6F, 1.0F)
         .clientTrackingRange(10)
         .updateInterval(3)
   );
   public static final EntityType<OmukadeEndEntity> OMUKADE_END = register(
      "omukade_end",
      Builder.<OmukadeEndEntity>of(OmukadeEndEntity::new, MobCategory.MONSTER)
         .sized(1.6F, 1.0F)
         .clientTrackingRange(10)
         .updateInterval(3)
   );
   public static final EntityType<DragonPartEntity> DRAGON_PART = register(
      "dragon_part",
      Builder.<DragonPartEntity>of(DragonPartEntity::new, MobCategory.MONSTER)
         .sized(2.0F, 1.0F)
         .clientTrackingRange(12)
         .updateInterval(1)
   );
   public static final EntityType<DragonHeadEntity> DRAGON_HEAD = register(
      "dragon_head",
      Builder.<DragonHeadEntity>of(DragonHeadEntity::new, MobCategory.MONSTER)
         .sized(2.8F, 1.2F)
         .clientTrackingRange(12)
         .updateInterval(1)
   );
   public static final EntityType<DragonPartThinEntity> DRAGON_PART_THIN = register(
      "dragon_part_thin",
      Builder.<DragonPartThinEntity>of(DragonPartThinEntity::new, MobCategory.MONSTER)
         .sized(1.6F, 0.8F)
         .clientTrackingRange(12)
         .updateInterval(1)
   );
   public static final EntityType<DragonNeckEntity> DRAGON_NECK = register(
      "dragon_neck",
      Builder.<DragonNeckEntity>of(DragonNeckEntity::new, MobCategory.MONSTER)
         .sized(1.6F, 0.9F)
         .clientTrackingRange(12)
         .updateInterval(1)
   );
   public static final EntityType<DragonArmsEntity> DRAGON_ARMS = register(
      "dragon_arms",
      Builder.<DragonArmsEntity>of(DragonArmsEntity::new, MobCategory.MONSTER)
         .sized(2.4F, 1.0F)
         .clientTrackingRange(12)
         .updateInterval(1)
   );
   public static final EntityType<DragonPartEndEntity> DRAGON_PART_END = register(
      "dragon_part_end",
      Builder.<DragonPartEndEntity>of(DragonPartEndEntity::new, MobCategory.MONSTER)
         .sized(1.4F, 0.9F)
         .clientTrackingRange(12)
         .updateInterval(1)
   );
   public static final EntityType<DragonTailEntity> DRAGON_TAIL = register(
      "dragon_tail",
      Builder.<DragonTailEntity>of(DragonTailEntity::new, MobCategory.MONSTER)
         .sized(1.1F, 0.7F)
         .clientTrackingRange(12)
         .updateInterval(1)
   );

   public static void register() {
      sengokuFabric.LOGGER.info("Registered Kunai entity: {}", KUNAI);
      sengokuFabric.LOGGER.info("Registered Bandit entity: {}", BANDIT);
      sengokuFabric.LOGGER.info("Registered Ronin entity: {}", RONIN);
      sengokuFabric.LOGGER.info("Registered Goryo entity: {}", GORYO);
      sengokuFabric.LOGGER.info("Registered Shiryo entity: {}", SHIRYO);
      sengokuFabric.LOGGER.info("Registered Umi Nyobo entity: {}", UMI_NYOBO);
      sengokuFabric.LOGGER.info("Registered Maikubi entity: {}", MAIKUBI);
      sengokuFabric.LOGGER.info("Registered Warlord entity: {}", WARLORD);
      sengokuFabric.LOGGER.info("Registered Shinobi Lord entity: {}", SHINOBI_LORD);
      sengokuFabric.LOGGER.info("Registered Yuki Onna entity: {}", YUKI_ONNA);
      sengokuFabric.LOGGER.info("Registered Onikuma entity: {}", ONIKUMA);
      sengokuFabric.LOGGER.info("Registered Gaki entity: {}", GAKI);
      sengokuFabric.LOGGER.info("Registered Sarugami entity: {}", SARUGAMI);
      sengokuFabric.LOGGER.info("Registered Hitotsume Nyudo entity: {}", HITOTSUME_NYUDO);
      sengokuFabric.LOGGER.info("Registered Oni Brute entity: {}", ONI_BRUTE);
      sengokuFabric.LOGGER.info("Registered Ningyo entity: {}", NINGYO);
      sengokuFabric.LOGGER.info("Registered Omukade entity: {}", OMUKADE);
      sengokuFabric.LOGGER.info("Registered Dragon Part entity: {}", DRAGON_PART);
      sengokuFabric.LOGGER.info("Registered Dragon Head entity: {}", DRAGON_HEAD);
      sengokuFabric.LOGGER.info("Registered Dragon Part Thin entity: {}", DRAGON_PART_THIN);
      sengokuFabric.LOGGER.info("Registered Dragon Neck entity: {}", DRAGON_NECK);
      sengokuFabric.LOGGER.info("Registered Dragon Arms entity: {}", DRAGON_ARMS);
      sengokuFabric.LOGGER.info("Registered Dragon Part End entity: {}", DRAGON_PART_END);
      sengokuFabric.LOGGER.info("Registered Dragon Tail entity: {}", DRAGON_TAIL);
      sengokuFabric.LOGGER.info("Registered Umi Bozu entity: {}", UMI_BOZU);
      FabricDefaultAttributeRegistry.register(BANDIT, BanditEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(EntityTypes.ZOMBIE, Zombie.createAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).build());
      FabricDefaultAttributeRegistry.register(RONIN, RoninEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(GORYO, GoryoEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(SHIRYO, Villager.createAttributes().build());
      FabricDefaultAttributeRegistry.register(UMI_NYOBO, UmiNyoboEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(MAIKUBI, MaikubiEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(WARLORD, WarlordEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(SHINOBI_LORD, ShinobiLordEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(ONI_BRUTE, OniBruteEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(KOBAYAKAWA_ASHIGARU, Pillager.createAttributes().build());
      FabricDefaultAttributeRegistry.register(KOBAYAKAWA_SAMURAI, Vindicator.createAttributes().add(Attributes.MAX_HEALTH, 40.0).build());
      FabricDefaultAttributeRegistry.register(KOBAYAKAWA_SOHEI, Evoker.createAttributes().build());
      FabricDefaultAttributeRegistry.register(TAKEDA_ASHIGARU, Pillager.createAttributes().build());
      FabricDefaultAttributeRegistry.register(TAKEDA_SAMURAI, Vindicator.createAttributes().add(Attributes.MAX_HEALTH, 40.0).build());
      FabricDefaultAttributeRegistry.register(TAKEDA_SOHEI, Evoker.createAttributes().build());
      FabricDefaultAttributeRegistry.register(SATOMI_ASHIGARU, Pillager.createAttributes().build());
      FabricDefaultAttributeRegistry.register(SATOMI_SAMURAI, Vindicator.createAttributes().add(Attributes.MAX_HEALTH, 40.0).build());
      FabricDefaultAttributeRegistry.register(SATOMI_SOHEI, Evoker.createAttributes().build());
      FabricDefaultAttributeRegistry.register(YUKI_ONNA, YukiOnnaEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(ONIKUMA, OnikumaEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(GAKI, GakiEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(KOJIN, KojinEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(NINGYO, NingyoEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(KAMIIKE_HIME, KamiikeHimeEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(AKUGYO, AkugyoEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(UMI_INU, UmiInuEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(IKUCHI, IkuchiEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(IKUCHI_PART, IkuchiPartEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(IKUCHI_END, IkuchiEndEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(UMI_BOZU, UmiBozuEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(SARUGAMI, SarugamiEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(HITOTSUME_NYUDO, HitotsumeNyudoEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(RED_CROWNED_CRANE, RedCrownedCraneEntity.createAttributes().build());

      try {
         FabricDefaultAttributeRegistry.register(MACAQUE, MacaqueEntity.createAttributes().build());
      } catch (Throwable var27) {
      }

      FabricDefaultAttributeRegistry.register(CROW, CrowEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(OMUKADE, OmukadeEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(OMUKADE_PART, OmukadePartEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(OMUKADE_END, OmukadePartEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(DRAGON_PART, DragonPartEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(DRAGON_HEAD, DragonPartEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(DRAGON_PART_THIN, DragonPartEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(DRAGON_NECK, DragonPartEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(DRAGON_ARMS, DragonPartEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(DRAGON_PART_END, DragonPartEntity.createAttributes().build());
      FabricDefaultAttributeRegistry.register(DRAGON_TAIL, DragonPartEntity.createAttributes().build());

      try {
         Class<?> spClass = SpawnPlacements.class;
         Class<?> placementEnum = null;

         for (Class<?> c : spClass.getDeclaredClasses()) {
            if (c.isEnum()) {
               try {
                  Object onGroundConst = Enum.valueOf((Class)c, "ON_GROUND");
                  if (onGroundConst != null) {
                     placementEnum = c;
                     break;
                  }
               } catch (IllegalArgumentException var28) {
               }
            }
         }

         Method registerMethod = null;

         for (Method m : spClass.getMethods()) {
            if (m.getName().equals("register") && m.getParameterCount() == 4) {
               registerMethod = m;
               break;
            }
         }

         if (placementEnum != null && registerMethod != null) {
            Class<?> predType = registerMethod.getParameterTypes()[3];
            Object onGroundConst = Enum.valueOf((Class)placementEnum, "ON_GROUND");
            Object onikumaPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> OnikumaEntity.checkOnikumaSpawnRules(
                  (EntityType<OnikumaEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object sarugamiPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> SarugamiEntity.checkSarugamiSpawnRules(
                  (EntityType<SarugamiEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object umiNyoboPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> UmiNyoboEntity.checkUmiNyoboSpawnRules(
                  (EntityType<UmiNyoboEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object gakiPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> GakiEntity.checkGakiSpawnRules(
                  (EntityType<GakiEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object kojinPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> {
                  try {
                     LevelAccessor la = (LevelAccessor)args[1];
                     BlockPos bp = (BlockPos)args[3];
                     FluidState fs = la.getFluidState(bp);
                     FluidState fsBelow = la.getFluidState(bp.below());
                     if (!fs.is(FluidTags.WATER)) {
                        return false;
                     }

                     if (!fsBelow.is(FluidTags.WATER)) {
                        return false;
                     }
                  } catch (Throwable t) {
                     return false;
                  }

                  return KojinEntity.checkKojinSpawnRules(
                     (EntityType<KojinEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
                  );
               }
            );
            Object ningyoPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> {
                  try {
                     LevelAccessor la = (LevelAccessor)args[1];
                     BlockPos bp = (BlockPos)args[3];
                     FluidState fs = la.getFluidState(bp);
                     FluidState fsBelow = la.getFluidState(bp.below());
                     if (!fs.is(FluidTags.WATER)) {
                        return false;
                     }

                     if (!fsBelow.is(FluidTags.WATER)) {
                        return false;
                     }
                  } catch (Throwable t) {
                     return false;
                  }

                  return NingyoEntity.checkNingyoSpawnRules(
                     (EntityType<NingyoEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
                  );
               }
            );
            Object kamiikeHimePred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> {
                  try {
                     LevelAccessor la = (LevelAccessor)args[1];
                     BlockPos bp = (BlockPos)args[3];
                     FluidState fs = la.getFluidState(bp);
                     FluidState fsBelow = la.getFluidState(bp.below());
                     if (!fs.is(FluidTags.WATER)) {
                        return false;
                     }

                     if (!fsBelow.is(FluidTags.WATER)) {
                        return false;
                     }
                  } catch (Throwable t) {
                     return false;
                  }

                  return KamiikeHimeEntity.checkKamiikeHimeSpawnRules(
                     (EntityType<KamiikeHimeEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
                  );
               }
            );
            Object akugyoPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> {
                  try {
                     LevelAccessor la = (LevelAccessor)args[1];
                     BlockPos bp = (BlockPos)args[3];
                     FluidState fs = la.getFluidState(bp);
                     FluidState fsBelow = la.getFluidState(bp.below());
                     if (!fs.is(FluidTags.WATER)) {
                        return false;
                     }

                     if (!fsBelow.is(FluidTags.WATER)) {
                        return false;
                     }
                  } catch (Throwable t) {
                     return false;
                  }

                  return AkugyoEntity.checkAkugyoSpawnRules(
                     (EntityType<AkugyoEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
                  );
               }
            );
            Object umiinuPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> {
                  try {
                     LevelAccessor la = (LevelAccessor)args[1];
                     BlockPos bp = (BlockPos)args[3];
                     FluidState fs = la.getFluidState(bp);
                     FluidState fsBelow = la.getFluidState(bp.below());
                     if (!fs.is(FluidTags.WATER)) {
                        return false;
                     }

                     if (!fsBelow.is(FluidTags.WATER)) {
                        return false;
                     }
                  } catch (Throwable t) {
                     return false;
                  }

                  return UmiInuEntity.checkUmiInuSpawnRules(
                     (EntityType<UmiInuEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
                  );
               }
            );
            Object ikuchiPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> {
                  try {
                     LevelAccessor la = (LevelAccessor)args[1];
                     BlockPos bp = (BlockPos)args[3];
                     if (!la.getFluidState(bp).is(FluidTags.WATER)) {
                        return false;
                     }

                     if (!la.getFluidState(bp.below()).is(FluidTags.WATER)) {
                        return false;
                     }
                  } catch (Throwable t) {
                     return false;
                  }

                  return IkuchiEntity.checkIkuchiSpawnRules(
                     (EntityType<IkuchiEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
                  );
               }
            );
            Object umiBozuPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> {
                  try {
                     LevelAccessor la = (LevelAccessor)args[1];
                     BlockPos bp = (BlockPos)args[3];
                     if (!la.getFluidState(bp).is(FluidTags.WATER)) {
                        return false;
                     }

                     if (!la.getFluidState(bp.below()).is(FluidTags.WATER)) {
                        return false;
                     }
                  } catch (Throwable t) {
                     return false;
                  }

                  return UmiBozuEntity.checkUmiBozuSpawnRules(
                     (EntityType<UmiBozuEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
                  );
               }
            );
            Object hitotsumePred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> HitotsumeNyudoEntity.checkHitotsumeNyudoSpawnRules(
                  (EntityType<HitotsumeNyudoEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object cranePred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> RedCrownedCraneEntity.checkRedCrownedCraneSpawnRules(
                  (EntityType<RedCrownedCraneEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object omukadePred = Proxy.newProxyInstance(predType.getClassLoader(), new Class[]{predType}, (proxy, method, args) -> {
               try {
                  LevelAccessor la = (LevelAccessor)args[1];
                  BlockPos bp = (BlockPos)args[3];
                  BlockState ground = la.getBlockState(bp.below());
                  if (ground.isAir()) {
                     return false;
                  }

                  if (!ground.getFluidState().isEmpty()) {
                     return false;
                  }

                  if (ground.getCollisionShape(la, bp.below()).isEmpty()) {
                     return false;
                  }
               } catch (Throwable t) {
                  return false;
               }

               return Mob.checkMobSpawnRules((EntityType)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]);
            });
            Object crowPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> CrowEntity.checkCrowSpawnRules(
                  (EntityType<Parrot>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object macaquePred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> MacaqueEntity.checkMacaqueSpawnRules(
                  (EntityType<MacaqueEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object goryoPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> GoryoEntity.checkGoryoSpawnRules(
                  (EntityType<GoryoEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object shiryoPred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> ShiryoEntity.checkShiryoSpawnRules(
                  (EntityType<? extends Mob>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            Object oniBrutePred = Proxy.newProxyInstance(
               predType.getClassLoader(),
               new Class[]{predType},
               (proxy, method, args) -> OniBruteEntity.checkOniBruteSpawnRules(
                  (EntityType<OniBruteEntity>)args[0], (LevelAccessor)args[1], (EntitySpawnReason)args[2], (BlockPos)args[3], (RandomSource)args[4]
               )
            );
            registerMethod.invoke(null, ONIKUMA, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, onikumaPred);
            registerMethod.invoke(null, UMI_NYOBO, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, umiNyoboPred);
            registerMethod.invoke(null, GAKI, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, gakiPred);
            registerMethod.invoke(null, SARUGAMI, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, sarugamiPred);
            registerMethod.invoke(null, HITOTSUME_NYUDO, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, hitotsumePred);
            registerMethod.invoke(null, RED_CROWNED_CRANE, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, cranePred);
            registerMethod.invoke(null, OMUKADE, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, omukadePred);
            registerMethod.invoke(null, CROW, onGroundConst, Types.MOTION_BLOCKING, crowPred);
            registerMethod.invoke(null, MACAQUE, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, macaquePred);
            registerMethod.invoke(null, GORYO, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, goryoPred);
            registerMethod.invoke(null, SHIRYO, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, shiryoPred);
            Object inWaterConst = null;

            try {
               inWaterConst = Enum.valueOf((Class)placementEnum, "IN_WATER");
            } catch (IllegalArgumentException e) {
               sengokuFabric.LOGGER.warn("IN_WATER placement enum not found; skipping aquatic spawn registrations (KOJIN,NINGYO,KAMIIKE_HIME,AKUGYO)");
               inWaterConst = null;
            }

            if (inWaterConst != null) {
               registerMethod.invoke(null, KOJIN, inWaterConst, Types.OCEAN_FLOOR, kojinPred);
               registerMethod.invoke(null, NINGYO, inWaterConst, Types.OCEAN_FLOOR, ningyoPred);
               registerMethod.invoke(null, KAMIIKE_HIME, inWaterConst, Types.OCEAN_FLOOR, kamiikeHimePred);
               registerMethod.invoke(null, AKUGYO, inWaterConst, Types.OCEAN_FLOOR, akugyoPred);
               registerMethod.invoke(null, IKUCHI, inWaterConst, Types.OCEAN_FLOOR, ikuchiPred);
               registerMethod.invoke(null, UMI_INU, inWaterConst, Types.OCEAN_FLOOR, umiinuPred);
               registerMethod.invoke(null, UMI_BOZU, inWaterConst, Types.OCEAN_FLOOR, umiBozuPred);
            } else {
               sengokuFabric.LOGGER.warn("Skipped aquatic spawn placement registration for KOJIN, NINGYO, KAMIIKE_HIME, AKUGYO due to missing IN_WATER");
            }

            registerMethod.invoke(null, ONI_BRUTE, onGroundConst, Types.MOTION_BLOCKING_NO_LEAVES, oniBrutePred);
         }
      } catch (Throwable t) {
         sengokuFabric.LOGGER.warn("Failed to register spawn placements reflectively", t);
      }

      sengokuFabric.LOGGER.info("Registered all clan entities");
   }
}
