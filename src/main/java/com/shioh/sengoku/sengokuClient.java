package com.shioh.sengoku;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shioh.sengoku.client.BlockClashParticle;
import com.shioh.sengoku.client.MistWeatherClientHandler;
import com.shioh.sengoku.client.MusicController;
import com.shioh.sengoku.client.model.AkugyoModel;
import com.shioh.sengoku.client.model.DragonArmsModel;
import com.shioh.sengoku.client.model.DragonHeadModel;
import com.shioh.sengoku.client.model.DragonNeckModel;
import com.shioh.sengoku.client.model.DragonPartEndModel;
import com.shioh.sengoku.client.model.DragonPartModel;
import com.shioh.sengoku.client.model.DragonPartThinModel;
import com.shioh.sengoku.client.model.DragonTailModel;
import com.shioh.sengoku.client.model.GoryoModel;
import com.shioh.sengoku.client.model.HitotsumeNyudoModel;
import com.shioh.sengoku.client.model.IkuchiEndModel;
import com.shioh.sengoku.client.model.IkuchiModel;
import com.shioh.sengoku.client.model.IkuchiPartModel;
import com.shioh.sengoku.client.model.KojinModel;
import com.shioh.sengoku.client.model.KunaiModel;
import com.shioh.sengoku.client.model.MacaqueModel;
import com.shioh.sengoku.client.model.MaikubiModel;
import com.shioh.sengoku.client.model.NingyoModel;
import com.shioh.sengoku.client.model.OmukadeEndModel;
import com.shioh.sengoku.client.model.OmukadeModel;
import com.shioh.sengoku.client.model.OmukadePartModel;
import com.shioh.sengoku.client.model.OniBruteModel;
import com.shioh.sengoku.client.model.OnikumaModel;
import com.shioh.sengoku.client.model.RedCrownedCraneModel;
import com.shioh.sengoku.client.model.RoninModel;
import com.shioh.sengoku.client.model.SamuraiModel;
import com.shioh.sengoku.client.model.SarugamiModel;
import com.shioh.sengoku.client.model.UmiBozuModel;
import com.shioh.sengoku.client.model.UmiInuModel;
import com.shioh.sengoku.client.model.UmiNyoboModel;
import com.shioh.sengoku.client.model.WarlordModel;
import com.shioh.sengoku.client.model.YukiOnnaModel;
import com.shioh.sengoku.client.render.MistWallRenderer;
import com.shioh.sengoku.client.renderer.AkugyoRenderer;
import com.shioh.sengoku.client.renderer.BanditRenderer;
import com.shioh.sengoku.client.renderer.CrowRenderer;
import com.shioh.sengoku.client.renderer.DragonArmsRenderer;
import com.shioh.sengoku.client.renderer.DragonHeadRenderer;
import com.shioh.sengoku.client.renderer.DragonNeckRenderer;
import com.shioh.sengoku.client.renderer.DragonPartEndRenderer;
import com.shioh.sengoku.client.renderer.DragonPartRenderer;
import com.shioh.sengoku.client.renderer.DragonPartThinRenderer;
import com.shioh.sengoku.client.renderer.DragonTailRenderer;
import com.shioh.sengoku.client.renderer.GakiRenderer;
import com.shioh.sengoku.client.renderer.GoryoRenderer;
import com.shioh.sengoku.client.renderer.HitotsumeNyudoRenderer;
import com.shioh.sengoku.client.renderer.IkuchiEndRenderer;
import com.shioh.sengoku.client.renderer.IkuchiPartRenderer;
import com.shioh.sengoku.client.renderer.IkuchiRenderer;
import com.shioh.sengoku.client.renderer.KamiikeHimeRenderer;
import com.shioh.sengoku.client.renderer.KobayakawaAshigaruRenderer;
import com.shioh.sengoku.client.renderer.KobayakawaSamuraiRenderer;
import com.shioh.sengoku.client.renderer.KobayakawaSoheiRenderer;
import com.shioh.sengoku.client.renderer.KojinRenderer;
import com.shioh.sengoku.client.renderer.KunaiRenderer;
import com.shioh.sengoku.client.renderer.MacaqueRenderer;
import com.shioh.sengoku.client.renderer.MaikubiRenderer;
import com.shioh.sengoku.client.renderer.NingyoRenderer;
import com.shioh.sengoku.client.renderer.OmukadeEndRenderer;
import com.shioh.sengoku.client.renderer.OmukadePartRenderer;
import com.shioh.sengoku.client.renderer.OmukadeRenderer;
import com.shioh.sengoku.client.renderer.OniBruteRenderer;
import com.shioh.sengoku.client.renderer.OnikumaRenderer;
import com.shioh.sengoku.client.renderer.RedCrownedCraneRenderer;
import com.shioh.sengoku.client.renderer.RoninRenderer;
import com.shioh.sengoku.client.renderer.SarugamiRenderer;
import com.shioh.sengoku.client.renderer.SatomiAshigaruRenderer;
import com.shioh.sengoku.client.renderer.SatomiSamuraiRenderer;
import com.shioh.sengoku.client.renderer.SatomiSoheiRenderer;
import com.shioh.sengoku.client.renderer.ShinobiLordRenderer;
import com.shioh.sengoku.client.renderer.ShiryoRenderer;
import com.shioh.sengoku.client.renderer.TakedaAshigaruRenderer;
import com.shioh.sengoku.client.renderer.TakedaSamuraiRenderer;
import com.shioh.sengoku.client.renderer.TakedaSoheiRenderer;
import com.shioh.sengoku.client.renderer.UmiBozuRenderer;
import com.shioh.sengoku.client.renderer.UmiInuRenderer;
import com.shioh.sengoku.client.renderer.UmiNyoboRenderer;
import com.shioh.sengoku.client.renderer.WarlordRenderer;
import com.shioh.sengoku.client.renderer.YukiOnnaRenderer;
import com.shioh.sengoku.config.SengokuConfig;
import com.shioh.sengoku.entity.YukiOnnaEntity;
import com.shioh.sengoku.init.KenseiItemReg;
import com.shioh.sengoku.init.TansuBlockReg;
import com.shioh.sengoku.network.CastleCombatMusicPayload;
import com.shioh.sengoku.network.CastleMusicPayload;
import com.shioh.sengoku.network.CombatBasicMusicPayload;
import com.shioh.sengoku.network.CombatRyuguMusicPayload;
import com.shioh.sengoku.network.CombatYomiMusicPayload;
import com.shioh.sengoku.network.DebugDataPayload;
import com.shioh.sengoku.network.DebugTogglePayload;
import com.shioh.sengoku.network.PatrolMusicPayload;
import com.shioh.sengoku.network.PlayerPoisePayload;
import com.shioh.sengoku.network.RaidMusicPayload;
import com.shioh.sengoku.network.ShinobiLordMusicPayload;
import com.shioh.sengoku.network.ShinobiMusicPayload;
import com.shioh.sengoku.network.TatarigamiMusicPayload;
import com.shioh.sengoku.network.VillageMusicPayload;
import com.shioh.sengoku.network.WarlordMusicPayload;
import com.shioh.sengoku.network.WarmWaterConfigPayload;
import com.shioh.sengoku.network.YukiOnnaMusicPayload;
import com.shioh.sengoku.particle.BloodParticle;
import com.shioh.sengoku.particle.ButterflyParticle;
import com.shioh.sengoku.particle.ButterflyParticleSpawner;
import com.shioh.sengoku.particle.DragonSplashParticle;
import com.shioh.sengoku.particle.FireflyParticle;
import com.shioh.sengoku.particle.FireflyParticleSpawner;
import com.shioh.sengoku.particle.FlowingLeavesParticle;
import com.shioh.sengoku.particle.GunfireFlashParticle;
import com.shioh.sengoku.particle.ModParticles;
import com.shioh.sengoku.particle.MusketSmokeParticle;
import com.shioh.sengoku.registry.ModDataComponents;
import com.shioh.sengoku.registry.ModEntities;
import com.shioh.sengoku.registry.ModMenuTypes;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.registry.SengokuBlocks;
import com.shioh.sengoku.registry.WeaponRegistry;
import com.shioh.sengoku.screen.BoilingPotMenu;
import com.shioh.sengoku.screen.BoilingPotScreen;
import com.shioh.sengoku.screen.BoilingPotScreenFallback;
import com.shioh.sengoku.client.screen.SakeBreweryScreen;
import com.shioh.sengoku.struct.WeaponType;
import com.shioh.sengoku.system.MistWeatherSystem;
import com.shioh.sengoku.util.BedShapeState;
import java.awt.Color;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.AxisAngle4d;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public class sengokuClient implements ClientModInitializer {
   private static final Identifier BLOCKING = Identifier.withDefaultNamespace("blocking");
   private static final Identifier YUKI_ONNA_VIGNETTE = Identifier.withDefaultNamespace("textures/misc/vignette.png");
   private static final Identifier STEALTH_VIGNETTE = sengokuFabric.asId("textures/misc/stealth_vignette.png");
   private static boolean stealthVignetteLogged = false;
   private static float yukiOnnaStalkOverlayStrength = 0.0F;
   private static boolean yukiOnnaStalkActive = false;
   private static int yukiOnnaStalkCheckCooldown = 0;
   private static boolean yukiOnnaStalkCachedResult = false;
   private static float concealVignetteStrength = 0.0F;
   private static boolean concealVignetteActive = false;
   private static float playerPoiseCurrent = 0.0F;
   private static float playerPoiseMax = 20.0F;
   private static final List<String> DEBUG_LINES = new ArrayList<>();
   private static boolean DEBUG_ENABLED = false;
   private static final boolean SHOW_POISE_WHEN_DAMAGED_ONLY = true;
   private static final int MAGMA_DETECTION_RADIUS = 3;
   private static boolean isPlayerInWarmWater = false;
   private static int warmWaterCheckCooldown = 0;
   private static volatile it.unimi.dsi.fastutil.longs.LongSet warmWaterSurfaceCache = it.unimi.dsi.fastutil.longs.LongSets.EMPTY_SET;
   private static BlockPos warmWaterCacheCenter = null;
   private static int warmWaterCacheCountdown = 0;
   private static final int WARM_WATER_CACHE_REFRESH_TICKS = 40;
   private static final int WARM_WATER_CACHE_INVALIDATE_SQ = 256;
   private static volatile boolean endDragonAlive = false;
   private static int endDragonCheckCooldown = 0;

   public static boolean isEndDragonAlive() {
      return endDragonAlive;
   }

   private static void endDragonClientTick() {
      Minecraft client = Minecraft.getInstance();
      ClientLevel level = client.level;
      if (level == null || !level.dimension().equals(Level.END)) {
         endDragonAlive = false;
         endDragonCheckCooldown = 0;
         return;
      }
      if (--endDragonCheckCooldown <= 0) {
         endDragonCheckCooldown = 10;
         boolean found = false;
         for (net.minecraft.world.entity.Entity e : level.entitiesForRendering()) {
            if (e instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon && e.isAlive()) {
               found = true;
               break;
            }
         }
         endDragonAlive = found;
      }
   }

   private static void renderFullScreenOverlay(GuiGraphicsExtractor guiGraphics, Identifier texture, float r, float g, float b, float alpha) {
      if (alpha <= 0.001F) {
         return;
      }
      Minecraft client = Minecraft.getInstance();
      int width = client.getWindow().getGuiScaledWidth();
      int height = client.getWindow().getGuiScaledHeight();
      int color = net.minecraft.util.ARGB.colorFromFloat(
         Mth.clamp(alpha, 0.0F, 1.0F),
         Mth.clamp(r, 0.0F, 1.0F),
         Mth.clamp(g, 0.0F, 1.0F),
         Mth.clamp(b, 0.0F, 1.0F)
      );
      guiGraphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, width, height, width, height, color);
   }

   private static void registerWeaponPostureTooltips() {
      ItemTooltipCallback.EVENT
         .register(
            (ItemTooltipCallback)(stack, context, type, tooltip) -> {
               int postureDamage = 0;
               Integer componentValue = (Integer)stack.get(ModDataComponents.WEAPON_POSTURE_DAMAGE);
               if (componentValue != null && componentValue > 0) {
                  postureDamage = componentValue;
               } else if (stack.getItem() instanceof SwordItem
                  || stack.is(net.minecraft.tags.ItemTags.SWORDS)
                  || stack.getItem() instanceof AxeItem
                  || stack.is(net.minecraft.tags.ItemTags.AXES)
                  || stack.getItem() instanceof TridentItem
                  || stack.getItem() instanceof MaceItem) {
                  String namespace = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
                  if ("minecraft".equals(namespace)) {
                     postureDamage = getVanillaWeaponPostureDamage(stack);
                  }
               }

               if (postureDamage > 0) {
                  tooltip.add(Component.translatable("item.sengoku.posture_damage", new Object[]{postureDamage}).withStyle(ChatFormatting.GREEN));
               }
            }
         );
   }

   private static int getVanillaWeaponPostureDamage(ItemStack stack) {
      if (stack.getItem() instanceof TridentItem) {
         return 34;
      }

      if (stack.getItem() instanceof MaceItem) {
         return 58;
      }

      int base = 0;
      if (stack.getItem() instanceof TieredItem tieredItem) {
         base = getTierBasePosture(tieredItem.getTier());
      } else {
         String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
         if (path.startsWith("wooden_") || path.startsWith("golden_")) {
            base = 12;
         } else if (path.startsWith("stone_")) {
            base = 18;
         } else if (path.startsWith("iron_") || path.startsWith("copper_")) {
            base = 24;
         } else if (path.startsWith("diamond_")) {
            base = 30;
         } else if (path.startsWith("netherite_")) {
            base = 36;
         }
      }
      if (base <= 0) {
         return 0;
      } else {
         boolean isAxe = stack.getItem() instanceof AxeItem || stack.is(net.minecraft.tags.ItemTags.AXES);
         return isAxe ? base + 6 : base;
      }
   }

   private static int getTierBasePosture(Tier tier) {
      if (tier == Tiers.WOOD || tier == Tiers.GOLD) {
         return 12;
      } else if (tier == Tiers.STONE) {
         return 18;
      } else if (tier == Tiers.IRON) {
         return 24;
      } else if (tier == Tiers.DIAMOND) {
         return 30;
      } else {
         return tier == Tiers.NETHERITE ? 36 : 0;
      }
   }

   public void onInitializeClient() {
      registerWeaponPostureTooltips();

      try {
         PayloadTypeRegistry.clientboundPlay().register(VillageMusicPayload.TYPE, VillageMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(RaidMusicPayload.TYPE, RaidMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(YukiOnnaMusicPayload.TYPE, YukiOnnaMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CastleMusicPayload.TYPE, CastleMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(ShinobiMusicPayload.TYPE, ShinobiMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(ShinobiLordMusicPayload.TYPE, ShinobiLordMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(WarlordMusicPayload.TYPE, WarlordMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CastleCombatMusicPayload.TYPE, CastleCombatMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CombatBasicMusicPayload.TYPE, CombatBasicMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CombatYomiMusicPayload.TYPE, CombatYomiMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(CombatRyuguMusicPayload.TYPE, CombatRyuguMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(TatarigamiMusicPayload.TYPE, TatarigamiMusicPayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(PlayerPoisePayload.TYPE, PlayerPoisePayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(DebugTogglePayload.TYPE, DebugTogglePayload.CODEC);
         PayloadTypeRegistry.clientboundPlay().register(DebugDataPayload.TYPE, DebugDataPayload.CODEC);
      } catch (Throwable var26) {
      }

      try {
         ClientPlayNetworking.registerGlobalReceiver(
            DebugTogglePayload.TYPE, (payload, context) -> context.client().execute(() -> DEBUG_ENABLED = payload.enabled())
         );
         ClientPlayNetworking.registerGlobalReceiver(DebugDataPayload.TYPE, (payload, context) -> context.client().execute(() -> {
            synchronized (DEBUG_LINES) {
               DEBUG_LINES.clear();
               DEBUG_LINES.addAll(payload.lines());
            }
         }));
         HudElementRegistry.addLast(sengokuFabric.asId("debug_overlay"), (matrices, tickDelta) -> {
            if (DEBUG_ENABLED) {
               Minecraft mc = Minecraft.getInstance();
               int left = 14;
               int maxWidth = mc.getWindow().getGuiScaledWidth() - left - 8;
               int y = 10;
               synchronized (DEBUG_LINES) {
                  for (String s : DEBUG_LINES) {
                     for (FormattedCharSequence line : mc.font.split(Component.literal(s), maxWidth)) {
                        matrices.text(mc.font, line, left, y, 16777215);
                        y += 9 + 2;
                     }
                  }
               }

               String musicCategory = MusicController.getCurrentMusicCategoryLabel();
               matrices.text(mc.font, "Music: " + musicCategory, 10, y, 16777215);
            }
         });
      } catch (Throwable var25) {
      }

      ModelLayerRegistry.registerModelLayer(KunaiModel.LAYER_LOCATION, KunaiModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(MacaqueModel.LAYER_LOCATION, MacaqueModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(YukiOnnaModel.LAYER_LOCATION, YukiOnnaModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(OnikumaModel.LAYER_LOCATION, OnikumaModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(SarugamiModel.LAYER_LOCATION, SarugamiModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(HitotsumeNyudoModel.LAYER_LOCATION, HitotsumeNyudoModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(UmiNyoboModel.LAYER_LOCATION, UmiNyoboModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(UmiInuModel.LAYER_LOCATION, UmiInuModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(IkuchiModel.LAYER_LOCATION, IkuchiModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(IkuchiPartModel.LAYER_LOCATION, IkuchiPartModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(IkuchiEndModel.LAYER_LOCATION, IkuchiEndModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(OmukadeModel.LAYER_LOCATION, OmukadeModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(OmukadePartModel.LAYER_LOCATION, OmukadePartModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(OmukadeEndModel.LAYER_LOCATION, OmukadeEndModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(DragonPartModel.LAYER_LOCATION, DragonPartModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(DragonHeadModel.LAYER_LOCATION, DragonHeadModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(DragonPartThinModel.LAYER_LOCATION, DragonPartThinModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(DragonPartEndModel.LAYER_LOCATION, DragonPartEndModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(DragonNeckModel.LAYER_LOCATION, DragonNeckModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(DragonArmsModel.LAYER_LOCATION, DragonArmsModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(DragonTailModel.LAYER_LOCATION, DragonTailModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(WarlordModel.LAYER_LOCATION, WarlordModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(RoninModel.LAYER_LOCATION, WarlordModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(GoryoModel.LAYER_LOCATION, GoryoModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(SamuraiModel.LAYER_LOCATION, SamuraiModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(UmiBozuModel.LAYER_LOCATION, UmiBozuModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(KojinModel.LAYER_LOCATION, KojinModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(NingyoModel.LAYER_LOCATION, NingyoModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(AkugyoModel.LAYER_LOCATION, AkugyoModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(OniBruteModel.LAYER_LOCATION, OniBruteModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(RedCrownedCraneModel.LAYER_LOCATION, RedCrownedCraneModel::createBodyLayer);
      ModelLayerRegistry.registerModelLayer(MaikubiModel.LAYER_LOCATION, MaikubiModel::createBodyLayer);
      EntityRendererRegistry.register(ModEntities.KUNAI, KunaiRenderer::new);
      EntityRendererRegistry.register(ModEntities.IKUCHI, IkuchiRenderer::new);
      EntityRendererRegistry.register(ModEntities.IKUCHI_PART, IkuchiPartRenderer::new);
      EntityRendererRegistry.register(ModEntities.IKUCHI_END, IkuchiEndRenderer::new);
      EntityRendererRegistry.register(ModEntities.UMI_BOZU, UmiBozuRenderer::new);
      EntityRendererRegistry.register(ModEntities.BANDIT, BanditRenderer::new);
      EntityRendererRegistry.register(ModEntities.RONIN, RoninRenderer::new);
      EntityRendererRegistry.register(ModEntities.GORYO, GoryoRenderer::new);
      EntityRendererRegistry.register(ModEntities.SHIRYO, ShiryoRenderer::new);
      EntityRendererRegistry.register(ModEntities.UMI_NYOBO, UmiNyoboRenderer::new);
      EntityRendererRegistry.register(ModEntities.UMI_INU, UmiInuRenderer::new);
      EntityRendererRegistry.register(ModEntities.MAIKUBI, MaikubiRenderer::new);
      EntityRendererRegistry.register(ModEntities.WARLORD, WarlordRenderer::new);
      EntityRendererRegistry.register(ModEntities.SHINOBI_LORD, ShinobiLordRenderer::new);
      EntityRendererRegistry.register(ModEntities.YUKI_ONNA, YukiOnnaRenderer::new);
      EntityRendererRegistry.register(ModEntities.KOBAYAKAWA_ASHIGARU, KobayakawaAshigaruRenderer::new);
      EntityRendererRegistry.register(ModEntities.KOBAYAKAWA_SAMURAI, KobayakawaSamuraiRenderer::new);
      EntityRendererRegistry.register(ModEntities.KOBAYAKAWA_SOHEI, KobayakawaSoheiRenderer::new);
      EntityRendererRegistry.register(ModEntities.TAKEDA_ASHIGARU, TakedaAshigaruRenderer::new);
      EntityRendererRegistry.register(ModEntities.TAKEDA_SAMURAI, TakedaSamuraiRenderer::new);
      EntityRendererRegistry.register(ModEntities.TAKEDA_SOHEI, TakedaSoheiRenderer::new);
      EntityRendererRegistry.register(ModEntities.SATOMI_ASHIGARU, SatomiAshigaruRenderer::new);
      EntityRendererRegistry.register(ModEntities.SATOMI_SAMURAI, SatomiSamuraiRenderer::new);
      EntityRendererRegistry.register(ModEntities.SATOMI_SOHEI, SatomiSoheiRenderer::new);
      EntityRendererRegistry.register(ModEntities.ONIKUMA, OnikumaRenderer::new);
      EntityRendererRegistry.register(ModEntities.GAKI, GakiRenderer::new);
      EntityRendererRegistry.register(ModEntities.KOJIN, KojinRenderer::new);
      EntityRendererRegistry.register(ModEntities.NINGYO, NingyoRenderer::new);
      EntityRendererRegistry.register(ModEntities.KAMIIKE_HIME, KamiikeHimeRenderer::new);
      EntityRendererRegistry.register(ModEntities.AKUGYO, AkugyoRenderer::new);
      EntityRendererRegistry.register(ModEntities.ONI_BRUTE, OniBruteRenderer::new);
      EntityRendererRegistry.register(ModEntities.SARUGAMI, SarugamiRenderer::new);
      EntityRendererRegistry.register(ModEntities.HITOTSUME_NYUDO, HitotsumeNyudoRenderer::new);
      EntityRendererRegistry.register(ModEntities.RED_CROWNED_CRANE, RedCrownedCraneRenderer::new);
      EntityRendererRegistry.register(ModEntities.MACAQUE, MacaqueRenderer::new);
      EntityRendererRegistry.register(ModEntities.CROW, CrowRenderer::new);
      EntityRendererRegistry.register(ModEntities.OMUKADE, OmukadeRenderer::new);
      EntityRendererRegistry.register(ModEntities.OMUKADE_PART, OmukadePartRenderer::new);
      EntityRendererRegistry.register(ModEntities.OMUKADE_END, OmukadeEndRenderer::new);
      EntityRendererRegistry.register(ModEntities.DRAGON_PART, DragonPartRenderer::new);
      EntityRendererRegistry.register(ModEntities.DRAGON_HEAD, DragonHeadRenderer::new);
      EntityRendererRegistry.register(ModEntities.DRAGON_PART_THIN, DragonPartThinRenderer::new);
      EntityRendererRegistry.register(ModEntities.DRAGON_PART_END, DragonPartEndRenderer::new);
      EntityRendererRegistry.register(ModEntities.DRAGON_NECK, DragonNeckRenderer::new);
      EntityRendererRegistry.register(ModEntities.DRAGON_ARMS, DragonArmsRenderer::new);
      EntityRendererRegistry.register(ModEntities.DRAGON_TAIL, DragonTailRenderer::new);
      if (FabricLoader.getInstance().isModLoaded("enhancedblockentities")) {
         ResourceManagerHelper.registerBuiltinResourcePack(
            sengokuFabric.asId("enhanced-beds-lighting-fix"),
            (ModContainer)FabricLoader.getInstance().getModContainer("sengoku").orElseThrow(),
            Component.translatable("resourcePack.sengoku.enhanced-beds-lighting-fix.name"),
            ResourcePackActivationType.ALWAYS_ENABLED
         );
      }

      ResourceManagerHelper.registerBuiltinResourcePack(
         sengokuFabric.asId("more-pillowed-bed-variants"),
         (ModContainer)FabricLoader.getInstance().getModContainer("sengoku").orElseThrow(),
         Component.translatable("resourcePack.sengoku.more-pillowed-bed-variants.name"),
         ResourcePackActivationType.NORMAL
      );
      ResourceManagerHelper.registerBuiltinResourcePack(
         sengokuFabric.asId("more-pillowed-connected-bed-variants"),
         (ModContainer)FabricLoader.getInstance().getModContainer("sengoku").orElseThrow(),
         Component.translatable("resourcePack.sengoku.more-pillowed-connected-bed-variants.name"),
         ResourcePackActivationType.NORMAL
      );
      ResourceManagerHelper.registerBuiltinResourcePack(
         sengokuFabric.asId("for_sodium_users"),
         (ModContainer)FabricLoader.getInstance().getModContainer("sengoku").orElseThrow(),
         Component.literal("For Sodium Users"),
         ResourcePackActivationType.NORMAL
      );
      ResourceManagerHelper.registerBuiltinResourcePack(
         sengokuFabric.asId("sengoku_optimizer"),
         (ModContainer)FabricLoader.getInstance().getModContainer("sengoku").orElseThrow(),
         Component.literal("Optimized Leaves"),
         ResourcePackActivationType.NORMAL
      );
      ResourceManagerHelper.registerBuiltinResourcePack(
         sengokuFabric.asId("sengoku_old_leaf_color"),
         (ModContainer)FabricLoader.getInstance().getModContainer("sengoku").orElseThrow(),
         Component.literal("Pre 2.1.5 Leaf Colors"),
         ResourcePackActivationType.NORMAL
      );
      ResourceManagerHelper.registerBuiltinResourcePack(
         sengokuFabric.asId("sengoku_glowing_ore"),
         (ModContainer)FabricLoader.getInstance().getModContainer("sengoku").orElseThrow(),
         Component.literal("Glowing Ore"),
         ResourcePackActivationType.NORMAL
      );
      ResourceManagerHelper.registerBuiltinResourcePack(
         sengokuFabric.asId("sengoku_msg_alert_sound"),
         (ModContainer)FabricLoader.getInstance().getModContainer("sengoku").orElseThrow(),
         Component.literal("MSG Alert Sound (For Fun)"),
         ResourcePackActivationType.NORMAL
      );
      ResourceManagerHelper.get(PackType.CLIENT_RESOURCES)
         .registerReloadListener(
            new IdentifiableResourceReloadListener() {
               final Identifier mBedVListener = sengokuFabric.asId("resource_reload_listener");

               public Identifier getFabricId() {
                  return this.mBedVListener;
               }

               @NotNull
               @Override
               public CompletableFuture<Void> reload(
                  SharedState sharedState,
                  Executor backgroundExecutor,
                  PreparationBarrier preparationBarrier,
                  Executor gameExecutor
               ) {
                  return CompletableFuture.runAsync(() -> {}, backgroundExecutor)
                     .thenCompose(preparationBarrier::wait)
                     .thenRunAsync(() -> BedShapeState.needsToBeChecked = true, gameExecutor);
               }

               @NotNull
               @Override
               public String getName() {
                  return this.mBedVListener.toString();
               }
            }
         );
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.POSTURE_SPARK, sengokuClient.SparkParticleProvider::new);
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.BLOCK_PARTICLE, BlockClashParticle.Provider::new);
      MistWallRenderer.register();
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.FOG, sengokuClient.FogParticleProvider::new);
      MistWeatherClientHandler.registerParticleFactory();
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.FOG_FLAT, sengokuClient.FogFlatParticleProvider::new);
      ParticleProviderRegistry.getInstance().register(ModParticles.MUSKET_SMOKE, MusketSmokeParticle.Provider::new);

      try {
         ParticleProviderRegistry.getInstance().register(ModParticles.DRAGON_SPLASH, DragonSplashParticle.Provider::new);
         sengokuFabric.LOGGER.info("Registered DRAGON_SPLASH particle factory");
      } catch (Throwable var24) {
      }

      ParticleProviderRegistry.getInstance().register(ModParticles.GUNFIRE_FLASH, GunfireFlashParticle.Provider::new);
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.BLOOD_PARTICLE, BloodParticle.Provider::new);

      try {
         ParticleProviderRegistry.getInstance().register(ParticleRegistry.DETECTION_PARTICLE, sengokuClient.DetectionParticle.Provider::new);
      } catch (Throwable var23) {
      }

      ParticleProviderRegistry.getInstance().register(ParticleRegistry.FLOWING_LEAVES, FlowingLeavesParticle.Provider::new);
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.BUTTERFLY_YELLOW, ButterflyParticle.Provider::new);
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.MOTH, ButterflyParticle.Provider::new);
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.BUTTERFLY_ORANGE, ButterflyParticle.Provider::new);
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.BUTTERFLY_BLACK, ButterflyParticle.Provider::new);
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.BUTTERFLY_BLUE, ButterflyParticle.Provider::new);
      ParticleProviderRegistry.getInstance().register(ParticleRegistry.FIREFLY, FireflyParticle.Provider::new);
      FireflyParticleSpawner.init();
      ButterflyParticleSpawner.init();
      this.registerBlocking(Items.DIAMOND_SWORD);
      this.registerBlocking(Items.NETHERITE_SWORD);
      this.registerBlocking(Items.STONE_SWORD);
      this.registerBlocking(Items.WOODEN_SWORD);
      this.registerBlocking(Items.IRON_SWORD);
      this.registerBlocking(Items.GOLDEN_SWORD);
      this.registerBlocking(Items.MACE);
      this.registerBlocking(Items.DIAMOND_AXE);
      this.registerBlocking(Items.NETHERITE_AXE);
      this.registerBlocking(Items.STONE_AXE);
      this.registerBlocking(Items.WOODEN_AXE);
      this.registerBlocking(Items.IRON_AXE);
      this.registerBlocking(Items.GOLDEN_AXE);
      this.registerBlocking(Items.DIAMOND_HOE);
      this.registerBlocking(Items.NETHERITE_HOE);
      this.registerBlocking(Items.STONE_HOE);
      this.registerBlocking(Items.WOODEN_HOE);
      this.registerBlocking(Items.IRON_HOE);
      this.registerBlocking(Items.GOLDEN_HOE);

      for (Item odachi : WeaponRegistry.getItemsByType(WeaponType.ODACHI)) {
         this.registerBlocking(odachi);
      }

      for (Item yari : WeaponRegistry.getItemsByType(WeaponType.YARI)) {
         this.registerBlocking(yari);
      }

      for (Item naginata : WeaponRegistry.getItemsByType(WeaponType.NAGINATA)) {
         this.registerBlocking(naginata);
      }

      for (Item tanto : WeaponRegistry.getItemsByType(WeaponType.TANTO)) {
         this.registerBlocking(tanto);
      }

      for (Item kanabo : WeaponRegistry.getItemsByType(WeaponType.KANABO)) {
         this.registerBlocking(kanabo);
      }

      for (Item tetsubo : WeaponRegistry.getItemsByType(WeaponType.TETSUBO)) {
         this.registerBlocking(tetsubo);
      }

      this.registerBlocking(KenseiItemReg.BLADE_OF_THE_KENSEI);
      this.registerBlocking(KenseiItemReg.NETHERITE_BLADE_OF_THE_KENSEI);
      this.registerBlocking(KenseiItemReg.SPLITTING_AXE_OF_KINTARO);
      this.registerBlocking(KenseiItemReg.NETHERITE_SPLITTING_AXE_OF_KINTARO);
      this.registerBlocking(KenseiItemReg.NAGINATA_OF_THE_NOBUSHI);
      this.registerBlocking(KenseiItemReg.NETHERITE_NAGINATA_OF_THE_NOBUSHI);
      this.registerBlocking(KenseiItemReg.KANABO_OF_OTAKEMARU);
      this.registerBlocking(KenseiItemReg.NETHERITE_KANABO_OF_OTAKEMARU);
      this.registerBlocking(KenseiItemReg.TETSUBO_OF_THE_HATAMOTO);
      this.registerBlocking(KenseiItemReg.NETHERITE_TETSUBO_OF_THE_HATAMOTO);
      this.registerBlocking(KenseiItemReg.ODACHI_OF_THE_SHUGODAI);
      this.registerBlocking(KenseiItemReg.NETHERITE_ODACHI_OF_THE_SHUGODAI);
      this.registerBlocking(KenseiItemReg.YARI_OF_THE_TAISHO);
      this.registerBlocking(KenseiItemReg.NETHERITE_YARI_OF_THE_TAISHO);
      this.registerBlocking(KenseiItemReg.TANTO_OF_TAMATORI_HIME);
      this.registerBlocking(KenseiItemReg.NETHERITE_TANTO_OF_TAMATORI_HIME);

      try {
         MenuScreens.register(ModMenuTypes.SAKE_BREWERY, SakeBreweryScreen::new);
         MenuScreens.register(ModMenuTypes.BOILING_POT, new ScreenConstructor<BoilingPotMenu, AbstractContainerScreen<BoilingPotMenu>>() {
            public AbstractContainerScreen<BoilingPotMenu> create(BoilingPotMenu menu, Inventory inv, Component title) {
               try {
                  return new BoilingPotScreen(menu, inv, title);
               } catch (Throwable t) {
                  sengokuFabric.LOGGER.warn("BoilingPotScreen construction failed, falling back to minimal safe screen", t);
                  return new BoilingPotScreenFallback(menu, inv, title);
               }
            }
         });
      } catch (Throwable var22) {
      }

      // MC 26.3 derives block cutout/translucent chunk layers automatically from texture alpha.

      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         endDragonClientTick();
         warmWaterClientTick();
         MistWeatherClientHandler.clientTick();
         yukiOnnaStalkClientTick();
         concealClientTick();
         MusicController.clientTick();
      });

      try {
         ClientPlayNetworking.registerGlobalReceiver(VillageMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.inside();
            context.client().execute(() -> MusicController.setVillageStructureFlag(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(CastleMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.inside();
            context.client().execute(() -> MusicController.setCastleStructureFlag(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(RaidMusicPayload.TYPE, (payload, context) -> {
            int state = payload.state();
            context.client().execute(() -> MusicController.setRaidState(state));
         });
         ClientPlayNetworking.registerGlobalReceiver(YukiOnnaMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.active();
            context.client().execute(() -> MusicController.setYukiOnnaServerActive(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(ShinobiMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.active();
            context.client().execute(() -> MusicController.setShinobiServerActive(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(ShinobiLordMusicPayload.TYPE, (payload, context) -> {
            int phase = payload.phase();
            context.client().execute(() -> MusicController.setShinobiLordServerPhase(phase));
         });
         ClientPlayNetworking.registerGlobalReceiver(WarlordMusicPayload.TYPE, (payload, context) -> {
            int phase = payload.phase();
            context.client().execute(() -> MusicController.setWarlordServerPhase(phase));
         });
         ClientPlayNetworking.registerGlobalReceiver(CastleCombatMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.active();
            context.client().execute(() -> MusicController.setCastleCombatServerActive(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(CombatBasicMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.active();
            context.client().execute(() -> MusicController.setCombatBasicServerActive(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(CombatYomiMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.active();
            context.client().execute(() -> MusicController.setCombatYomiServerActive(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(CombatRyuguMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.active();
            context.client().execute(() -> MusicController.setCombatRyuguServerActive(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(TatarigamiMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.active();
            context.client().execute(() -> MusicController.setTatarigamiServerActive(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(PatrolMusicPayload.TYPE, (payload, context) -> {
            boolean flag = payload.active();
            context.client().execute(() -> MusicController.setPatrolServerActive(flag));
         });
         ClientPlayNetworking.registerGlobalReceiver(WarmWaterConfigPayload.TYPE, (payload, context) -> {
            boolean enabled = payload.enabled();
            context.client().execute(() -> {
               try {
                  SengokuConfig.getInstance().warmWaterEnabled = enabled;
               } catch (Throwable var2x) {
               }
            });
         });
         ClientPlayNetworking.registerGlobalReceiver(PlayerPoisePayload.TYPE, (payload, context) -> context.client().execute(() -> {
            playerPoiseCurrent = Math.max(0.0F, payload.current());
            playerPoiseMax = Math.max(0.001F, payload.max());
         }));
      } catch (Throwable var17) {
      }

      HudElementRegistry.addLast(sengokuFabric.asId("yuki_onna_overlay"), (graphics, tracker) -> renderYukiOnnaStalkOverlay(graphics));
      HudElementRegistry.addLast(sengokuFabric.asId("conceal_overlay"), (graphics, tracker) -> renderConcealOverlay(graphics));
      HudElementRegistry.addLast(sengokuFabric.asId("poise_meter"), (graphics, tracker) -> renderPoiseMeter(graphics));
      BlockColorRegistry.register((state, view, pos, out) -> {
         int color = 4159204;
         if (view != null && pos != null) {
            try {
               if (!warmWaterSurfaceCache.isEmpty() && warmWaterSurfaceCache.contains(pos.asLong())) {
                  color = getWarmWaterColor();
               } else {
                  color = BiomeColors.getAverageWaterColor(view, pos);
               }
            } catch (Throwable var5x) {
            }
         }
         out.add(color);
      }, Blocks.WATER);
   }

   private void registerBlocking(Item item) {
   }

   private static void yukiOnnaStalkClientTick() {
      Minecraft client = Minecraft.getInstance();
      LocalPlayer player = client.player;
      float target = 0.0F;
      if (!client.isPaused() && player != null) {
         if (--yukiOnnaStalkCheckCooldown <= 0) {
            yukiOnnaStalkCheckCooldown = 10;
            yukiOnnaStalkCachedResult = isPlayerBeingStalked(player);
         }
         if (yukiOnnaStalkCachedResult) {
            target = 1.0F;
         }
      } else {
         yukiOnnaStalkCachedResult = false;
      }

      boolean shouldBeActive = target > 0.0F;
      if (shouldBeActive && !yukiOnnaStalkActive) {
         MusicController.setYukiOnnaLocalStalk(true);
      } else if (!shouldBeActive && yukiOnnaStalkActive) {
         MusicController.setYukiOnnaLocalStalk(false);
      }

      yukiOnnaStalkActive = shouldBeActive;
      float lerpSpeed = target > yukiOnnaStalkOverlayStrength ? 0.12F : 0.08F;
      yukiOnnaStalkOverlayStrength = Mth.lerp(lerpSpeed, yukiOnnaStalkOverlayStrength, target);
      if (yukiOnnaStalkOverlayStrength < 0.01F) {
         yukiOnnaStalkOverlayStrength = 0.0F;
      }
   }

   private static boolean isPlayerBeingStalked(LocalPlayer player) {
      if (player.level() instanceof ClientLevel clientLevel) {
         UUID var7 = player.getUUID();
         double searchRadius = 96.0;

         for (YukiOnnaEntity entity : clientLevel.getEntitiesOfClass(YukiOnnaEntity.class, player.getBoundingBox().inflate(searchRadius))) {
            if (!entity.isRemoved() && entity.isCreepy() && entity.getStalkingTargetUuid().filter(var7::equals).isPresent()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void renderYukiOnnaStalkOverlay(GuiGraphicsExtractor guiGraphics) {
      if (!(yukiOnnaStalkOverlayStrength <= 0.001F)) {
         Minecraft client = Minecraft.getInstance();
         LocalPlayer player = client.player;
         if (player != null && !player.isSpectator() && !client.gui.hud.isHidden()) {
            int width = client.getWindow().getGuiScaledWidth();
            int height = client.getWindow().getGuiScaledHeight();
            float alpha = yukiOnnaStalkOverlayStrength * 0.35F;
            renderFullScreenOverlay(guiGraphics, STEALTH_VIGNETTE, 0.92F, 0.92F, 0.92F, alpha);
         }
      }
   }

   private static void concealClientTick() {
      Minecraft client = Minecraft.getInstance();
      if (!client.isPaused()) {
         LocalPlayer player = client.player;
         if (player != null) {
            SengokuConfig cfg = SengokuConfig.getInstance();
            if (!cfg.concealmentVignetteEnabled) {
               concealVignetteStrength = 0.0F;
               concealVignetteActive = false;
            } else {
               float target = 0.0F;
               if (!player.isSpectator()) {
                  Level level = player.level();
                  BlockPos foot = player.blockPosition();
                  BlockPos head = foot.above();
                  boolean strong = false;

                  try {
                     BlockState footState = level.getBlockState(foot);
                     BlockState headState = level.getBlockState(head);
                     strong = footState.is(Blocks.LILAC)
                        || headState.is(Blocks.LILAC)
                        || footState.is(Blocks.PEONY)
                        || headState.is(Blocks.PEONY)
                        || footState.is(Blocks.ROSE_BUSH)
                        || headState.is(Blocks.ROSE_BUSH)
                        || footState.is(Blocks.SUNFLOWER)
                        || headState.is(Blocks.SUNFLOWER)
                        || footState.is(Blocks.TALL_GRASS)
                        || headState.is(Blocks.TALL_GRASS)
                        || footState.is(Blocks.LARGE_FERN)
                        || headState.is(Blocks.LARGE_FERN);
                     if (strong) {
                        target = 1.0F;
                     } else if (footState.is(Blocks.LILY_OF_THE_VALLEY)
                        || headState.is(Blocks.LILY_OF_THE_VALLEY)
                        || footState.is(Blocks.BLUE_ORCHID)
                        || headState.is(Blocks.BLUE_ORCHID)) {
                        target = 0.9F;
                     }
                  } catch (Throwable ignored) {
                     target = 0.0F;
                  }
               }

               try {
                  if (player.isInvisible()) {
                     target = Math.max(target, 1.0F);
                  }
               } catch (Throwable var10) {
               }

               boolean shouldBeActive = target > 0.0F;
               concealVignetteActive = shouldBeActive;
               float lerpSpeed = target > concealVignetteStrength ? 0.12F : 0.08F;
               concealVignetteStrength = Mth.lerp(lerpSpeed, concealVignetteStrength, target);
               if (concealVignetteStrength < 0.01F) {
                  concealVignetteStrength = 0.0F;
               }
            }
         }
      }
   }

   private static void renderConcealOverlay(GuiGraphicsExtractor guiGraphics) {
      if (SengokuConfig.getInstance().concealmentVignetteEnabled) {
         if (!(concealVignetteStrength <= 0.001F)) {
            Minecraft client = Minecraft.getInstance();
            LocalPlayer player = client.player;
            if (player != null && !player.isSpectator() && !client.gui.hud.isHidden()) {
               int width = client.getWindow().getGuiScaledWidth();
               int height = client.getWindow().getGuiScaledHeight();
               float maskAlpha = concealVignetteStrength * 0.18F;
               renderFullScreenOverlay(guiGraphics, STEALTH_VIGNETTE, 1.0F, 1.0F, 1.0F, maskAlpha);
            }
         }
      }
   }

   private static void renderPoiseMeter(GuiGraphicsExtractor guiGraphics) {
      Minecraft client = Minecraft.getInstance();
      LocalPlayer player = client.player;
      if (player != null && !player.isSpectator() && !client.gui.hud.isHidden()) {
         float damageRatio = Mth.clamp(playerPoiseCurrent / Math.max(playerPoiseMax, 0.001F), 0.0F, 1.0F);
         float ratio = damageRatio;
         if (!(damageRatio <= 0.001F)) {
            int width = client.getWindow().getGuiScaledWidth();
            int height = client.getWindow().getGuiScaledHeight();
            int centerX = width / 2;
            int barY = height - 54;
            int barHeight = 4;
            int halfBarWidth = 44;
            int minHalfFill = 2;
            int filledHalfWidth = minHalfFill + Math.round((halfBarWidth - minHalfFill) * ratio);
            int bgColor = -1879048192;
            int fillColor = -1445387;
            int centerColor = -590849;
            guiGraphics.fill(centerX - halfBarWidth, barY, centerX + halfBarWidth + 1, barY + barHeight, bgColor);
            if (filledHalfWidth > 0) {
               guiGraphics.fill(centerX - filledHalfWidth, barY, centerX + filledHalfWidth + 1, barY + barHeight, fillColor);
            }

            guiGraphics.fill(centerX, barY - 1, centerX + 1, barY + barHeight + 1, centerColor);
         }
      }
   }

   public static void invalidateWarmWaterCache() {
      warmWaterCacheCenter = null;
      warmWaterSurfaceCache = it.unimi.dsi.fastutil.longs.LongSets.EMPTY_SET;
   }

   private static void warmWaterClientTick() {
      Minecraft client = Minecraft.getInstance();
      if (SengokuConfig.getInstance().warmWaterEnabled) {
         if (!client.isPaused()) {
            LocalPlayer player = client.player;
            if (player != null) {
               if (--warmWaterCheckCooldown <= 0) {
                  warmWaterCheckCooldown = 20;
                  ClientLevel level = (ClientLevel)player.level();
                  if (level.dimension() == Level.NETHER) {
                     isPlayerInWarmWater = false;
                     invalidateWarmWaterCache();
                  } else {
                     BlockPos playerPos = player.blockPosition();
                     boolean cacheStale = warmWaterCacheCenter == null || warmWaterCacheCenter.distSqr(playerPos) > 256.0 || --warmWaterCacheCountdown <= 0;
                     if (cacheStale) {
                        warmWaterCacheCountdown = 80;
                        refreshWarmWaterCache(level, playerPos);
                     }

                     isPlayerInWarmWater = player.isInWater() && (!warmWaterSurfaceCache.isEmpty() && isNearMagmaBlock(level, playerPos));
                     if (!warmWaterSurfaceCache.isEmpty()) {
                        spawnAmbientWarmWaterParticles(level, player);
                     }
                  }
               }
            }
         }
      }
   }

   private static void refreshWarmWaterCache(ClientLevel level, BlockPos center) {
      if (level.dimension() == Level.NETHER) {
         warmWaterSurfaceCache = it.unimi.dsi.fastutil.longs.LongSets.EMPTY_SET;
         warmWaterCacheCenter = center.immutable();
      } else {
         it.unimi.dsi.fastutil.longs.LongOpenHashSet newCache = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
         int scanRadius = Math.min(12, Math.max(8, SengokuConfig.getInstance().warmWaterParticleRadius));
         int minY = Math.max(center.getY() - 20, level.getMinY());
         int maxY = Math.min(center.getY() + 6, level.getMaxY() - 1);
         List<BlockPos> magmaList = new ArrayList<>();
         BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

         for (int dx = -scanRadius; dx <= scanRadius; dx += 2) {
            for (int dz = -scanRadius; dz <= scanRadius; dz += 2) {
               for (int y = minY; y <= maxY; y++) {
                  cursor.set(center.getX() + dx, y, center.getZ() + dz);
                  if (level.isLoaded(cursor) && level.getBlockState(cursor).is(Blocks.MAGMA_BLOCK)) {
                     magmaList.add(cursor.immutable());
                  }
               }
            }
         }

         BlockPos.MutableBlockPos aboveCursor = new BlockPos.MutableBlockPos();
         for (BlockPos magma : magmaList) {
            for (int dx = -4; dx <= 4; dx++) {
               for (int dz = -4; dz <= 4; dz++) {
                  for (int dy = -2; dy <= 8; dy++) {
                     cursor.set(magma.getX() + dx, magma.getY() + dy, magma.getZ() + dz);
                     long packed = cursor.asLong();
                     if (newCache.contains(packed)) {
                        continue;
                     }
                     aboveCursor.set(cursor.getX(), cursor.getY() + 1, cursor.getZ());
                     if (level.isLoaded(cursor)
                        && level.getFluidState(cursor).getType() == Fluids.WATER
                        && level.getFluidState(aboveCursor).getType() != Fluids.WATER) {
                        newCache.add(packed);
                     }
                  }
               }
            }
         }

         warmWaterSurfaceCache = newCache.isEmpty()
            ? it.unimi.dsi.fastutil.longs.LongSets.EMPTY_SET
            : it.unimi.dsi.fastutil.longs.LongSets.unmodifiable(newCache);
         warmWaterCacheCenter = center.immutable();
      }
   }

   private static boolean isNearMagmaBlock(Level level, BlockPos centerPos) {
      if (level.dimension() == Level.NETHER) {
         return false;
      }

      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
      for (int x = -3; x <= 3; x++) {
         for (int y = -2; y <= 2; y++) {
            for (int z = -3; z <= 3; z++) {
               cursor.set(centerPos.getX() + x, centerPos.getY() + y, centerPos.getZ() + z);
               if (level.getBlockState(cursor).is(Blocks.MAGMA_BLOCK)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean isWarmWaterAt(Level level, BlockPos pos) {
      if (level.dimension() == Level.NETHER) {
         return false;
      } else {
         return !isPlayerInWarmWater ? false : warmWaterSurfaceCache.contains(pos.asLong());
      }
   }

   public static int getWarmWaterColor() {
      return 15267064;
   }

   public static float getWarmWaterOpacity() {
      return 0.85F;
   }

   public static boolean isPlayerInWarmWater() {
      return isPlayerInWarmWater;
   }

   private static void spawnAmbientWarmWaterParticles(ClientLevel level, LocalPlayer player) {
      it.unimi.dsi.fastutil.longs.LongSet cache = warmWaterSurfaceCache;
      if (!cache.isEmpty()) {
         double px = player.getX();
         double pz = player.getZ();
         int size = cache.size();
         long[] sorted = new long[size];
         double[] dists = new double[size];
         int idx = 0;

         it.unimi.dsi.fastutil.longs.LongIterator it = cache.iterator();
         while (it.hasNext()) {
            long packed = it.nextLong();
            double dx = BlockPos.getX(packed) + 0.5 - px;
            double dz = BlockPos.getZ(packed) + 0.5 - pz;
            sorted[idx] = packed;
            dists[idx] = dx * dx + dz * dz;
            idx++;
         }

         for (int i = 1; i < idx; i++) {
            long key = sorted[i];
            double kd = dists[i];
            int j = i - 1;
            while (j >= 0 && dists[j] > kd) {
               sorted[j + 1] = sorted[j];
               dists[j + 1] = dists[j];
               j--;
            }
            sorted[j + 1] = key;
            dists[j + 1] = kd;
         }

         int smokeSpawned = 0;
         int fogSpawned = 0;
         int fogFlatSpawned = 0;
         int maxSmokePerTick = 8;
         int maxFogPerTick = 20;
         int maxFogFlatPerTick = 12;

         for (int i = 0; i < idx && (smokeSpawned < 8 || fogSpawned < 20 || fogFlatSpawned < 12); i++) {
            BlockPos waterPos = BlockPos.of(sorted[i]);
            int hx = waterPos.getX();
            int hz = waterPos.getZ();
            double dxw = hx + 0.5 - px;
            double dzw = hz + 0.5 - pz;
            double dist2 = dxw * dxw + dzw * dzw;
            if (smokeSpawned < 8) {
               int selector = Math.floorMod(hx * 734287 ^ hz * 91273, 6);
               if (selector == 0 && level.random.nextInt(4) == 0) {
                  createCampfireSmokeAtSurfaceClient(level, waterPos);
                  smokeSpawned++;
               }
            }

            if (fogSpawned < 20) {
               int selector = Math.floorMod(hx * 193939 ^ hz * 75353, 3);
               if (selector == 0) {
                  createMistyFogAtSurfaceClient(level, waterPos);
                  fogSpawned++;
               }
            }

            if (fogFlatSpawned < 12) {
               int selector = Math.floorMod(hx * 31337 ^ hz * 17239, 4);
               if (selector == 0) {
                  createFlatFogAtSurfaceClient(level, waterPos);
                  fogFlatSpawned++;
               }
            }
         }
      }
   }

   private static void createCampfireSmokeAtSurfaceClient(ClientLevel level, BlockPos waterPos) {
      BlockPos surfacePos = waterPos;

      for (int y = 0; y < 64; y++) {
         BlockPos checkPos = waterPos.offset(0, y, 0);
         if (level.getFluidState(checkPos).getType() != Fluids.WATER) {
            surfacePos = checkPos.below();
            break;
         }
      }

      double sx = surfacePos.getX() + 0.5;
      double sy = surfacePos.getY() + 3.0;
      double sz = surfacePos.getZ() + 0.5;
      int segments = 3;

      for (int s = 0; s < segments; s++) {
         double py = sy + s * 0.9;
         double jx = sx + (level.random.nextDouble() - 0.5) * 0.2;
         double jz = sz + (level.random.nextDouble() - 0.5) * 0.2;
         double vx = (level.random.nextDouble() - 0.5) * 0.005;
         double vz = (level.random.nextDouble() - 0.5) * 0.005;
         double vy = 0.05 + level.random.nextDouble() * 0.05;
         level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, false, jx, py, jz, vx, vy, vz);
      }

      if (level.random.nextInt(3) == 0) {
         double baseVy = 0.015 + level.random.nextDouble() * 0.02;
         double baseJx = sx + (level.random.nextDouble() - 0.5) * 0.2;
         double baseJz = sz + (level.random.nextDouble() - 0.5) * 0.2;
         level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, false, baseJx, sy, baseJz, 0.0, baseVy, 0.0);
      }
   }

   private static void createMistyFogAtSurfaceClient(ClientLevel level, BlockPos waterPos) {
      if (SengokuConfig.getInstance().fogParticlesEnabled) {
         double x = waterPos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
         double y = waterPos.getY() + 0.9;
         double z = waterPos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
         BlockPos center = new BlockPos((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z));

         try {
            boolean foundLeaves = false;

            for (int dy = -1; dy <= 3; dy++) {
               BlockState bs = level.getBlockState(center.offset(0, dy, 0));
               if (bs.is(BlockTags.LEAVES) || bs.getBlock() instanceof LeavesBlock) {
                  foundLeaves = true;
                  break;
               }
            }

            if (foundLeaves) {
               return;
            }
         } catch (Throwable var12) {
         }

         level.addParticle(ParticleRegistry.FOG, true, false, x, y, z, 0.0, 0.0, 0.0);
      }
   }

   private static void createFlatFogAtSurfaceClient(ClientLevel level, BlockPos waterPos) {
      if (SengokuConfig.getInstance().fogParticlesEnabled) {
         int surfaceHeight = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, waterPos.getX(), waterPos.getZ());
         double x = waterPos.getX() + level.random.nextFloat();
         double y = surfaceHeight + level.random.nextFloat();
         double z = waterPos.getZ() + level.random.nextFloat();
         BlockPos checkPos = new BlockPos((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z));

         try {
            BlockState bs = level.getBlockState(checkPos);
            if (bs.is(BlockTags.LEAVES) || bs.getBlock() instanceof LeavesBlock) {
               return;
            }
         } catch (Throwable var11) {
         }

         level.addParticle(ParticleRegistry.FOG_FLAT, true, false, x, y, z, 0.0, 0.0, 0.0);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class DetectionParticle extends TextureSheetParticle {
      private final SpriteSet sprites;
      protected double vyField;

      protected DetectionParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteSet) {
         super(world, x, y, z, 0.0, 0.0, 0.0);
         this.sprites = spriteSet;
         this.xd = 0.0;
         this.zd = 0.0;
         this.vyField = velocityY;
         this.gravity = 0.0F;
         this.lifetime = 20;
         this.quadSize = 0.6F;
         this.setSpriteFromAge(spriteSet);
         this.rCol = 1.0F;
         this.gCol = 1.0F;
         this.bCol = 1.0F;
      }

      public void tick() {
         if (this.age++ >= this.lifetime) {
            this.remove();
         } else {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            this.y = this.y + this.vyField;
            this.vyField *= 0.96;
            this.setSpriteFromAge(this.sprites);
         }
      }

      @Override
      protected SingleQuadParticle.Layer getLayer() {
         return SingleQuadParticle.Layer.OPAQUE;
      }

      @Override
      protected int getLightCoords(float partialTick) {
         return 15728880;
      }

      @Environment(EnvType.CLIENT)
      public static class Provider implements ParticleProvider<SimpleParticleType> {
         private final SpriteSet spriteSet;

         public Provider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
         }

         @Override
         public Particle createParticle(
            SimpleParticleType type, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random
         ) {
            return new sengokuClient.DetectionParticle(world, x, y, z, 0.0, velocityY, 0.0, this.spriteSet);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static class FogFlatParticle extends TextureSheetParticle {
      private static final Quaternionf[] FLAT_ROTATIONS = new Quaternionf[]{
         new Quaternionf(new AxisAngle4d((float)(Math.PI / 2), -1.0, 0.0, 0.0)).rotateZ(0.0F),
         new Quaternionf(new AxisAngle4d((float)(Math.PI / 2), -1.0, 0.0, 0.0)).rotateZ((float)(Math.PI / 2)),
         new Quaternionf(new AxisAngle4d((float)(Math.PI / 2), -1.0, 0.0, 0.0)).rotateZ((float)Math.PI),
         new Quaternionf(new AxisAngle4d((float)(Math.PI / 2), -1.0, 0.0, 0.0)).rotateZ((float)(Math.PI * 1.5))
      };
      private final SpriteSet sprites;
      private float targetOpacity;
      private int animTicker = 0;
      private final int rollIndex;
      private static final int ANIM_DELAY = 6;

      protected FogFlatParticle(ClientLevel world, double x, double y, double z, SpriteSet spriteSet) {
         super(world, x, y, z, 0.0, 0.0, 0.0);
         this.sprites = spriteSet;
         this.setSpriteFromAge(spriteSet);
         this.quadSize = 4.0F + this.random.nextFloat() * 2.0F;
         this.lifetime = 300 + this.random.nextInt(200);
         this.targetOpacity = 0.4F + this.random.nextFloat() * 0.2F;
         this.alpha = 0.0F;
         BlockPos pos = BlockPos.containing(x, y, z);
         org.joml.Vector3fc fogColor = world.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.FOG_COLOR, pos);
         this.rCol = fogColor.x();
         this.gCol = fogColor.y();
         this.bCol = fogColor.z();
         this.rollIndex = world.random.nextInt(4);
         this.roll = (float) (Math.PI / 2) * this.rollIndex;
         this.oRoll = this.roll;
         this.xd = 0.0;
         this.yd = 0.0;
         this.zd = 0.0;
         this.gravity = 0.0F;
      }

      public void tick() {
         super.tick();
         this.animTicker++;
         if (this.animTicker % 6 == 0) {
            this.setSpriteFromAge(this.sprites);
         }

         int halfLife = this.lifetime / 2;
         if (this.age < halfLife) {
            this.alpha = (float)this.age / halfLife * this.targetOpacity;
         } else {
            this.alpha = (float)(this.lifetime - this.age) / halfLife * this.targetOpacity;
         }

         this.xd = 0.0;
         this.yd = 0.0;
         this.zd = 0.0;
      }

      @Override
      public void extract(QuadParticleRenderState state, Camera camera, float partialTicks) {
         this.extractRotatedQuad(state, camera, FLAT_ROTATIONS[this.rollIndex], partialTicks);
      }

      @Override
      protected SingleQuadParticle.Layer getLayer() {
         return SingleQuadParticle.Layer.TRANSLUCENT;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class FogFlatParticleProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public FogFlatParticleProvider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      @Override
      public Particle createParticle(
         SimpleParticleType type, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random
      ) {
         return new sengokuClient.FogFlatParticle(world, x, y, z, this.spriteSet);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class FogParticle extends TextureSheetParticle {
      private final SpriteSet sprites;
      private float targetOpacity;

      protected FogParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteSet) {
         super(world, x, y, z, 0.0, 0.0, 0.0);
         this.sprites = spriteSet;
         this.y = (int)y + this.random.nextFloat();
         this.gravity = -0.005F;
         this.lifetime = 100 + this.random.nextInt(60);
         float size = 3.0F + this.random.nextFloat() * 2.0F;
         this.quadSize = size;
         this.targetOpacity = 0.5F + this.random.nextFloat() * 0.2F;
         this.alpha = 0.0F;
         this.setSpriteFromAge(spriteSet);
         BlockPos pos = BlockPos.containing(x, y, z);
         org.joml.Vector3fc fogColor = world.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.FOG_COLOR, pos);
         this.rCol = fogColor.x();
         this.gCol = fogColor.y();
         this.bCol = fogColor.z();
         this.roll = (float) (Math.PI / 2) * world.random.nextInt(4);
         this.oRoll = this.roll;
         this.xd = (this.random.nextFloat() - 0.5F) * 0.005F;
         this.zd = (this.random.nextFloat() - 0.5F) * 0.005F;
         this.yd = 0.002F;
      }

      public void tick() {
         super.tick();
         this.setSpriteFromAge(this.sprites);
         int halfLife = this.lifetime / 2;
         if (this.age < halfLife) {
            this.alpha = (float)this.age / halfLife * this.targetOpacity;
         } else {
            this.alpha = (float)(this.lifetime - this.age) / halfLife * this.targetOpacity;
         }
      }

      @Override
      protected SingleQuadParticle.Layer getLayer() {
         return SingleQuadParticle.Layer.TRANSLUCENT;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class FogParticleProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public FogParticleProvider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      @Override
      public Particle createParticle(
         SimpleParticleType type, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random
      ) {
         return new sengokuClient.FogParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.spriteSet);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class GlowParticle extends TextureSheetParticle {
      private final SpriteSet sprites;

      protected GlowParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteSet) {
         super(world, x, y, z, velocityX, velocityY, velocityZ);
         this.sprites = spriteSet;
         this.gravity = 0.4F;
         this.lifetime = 15 + this.random.nextInt(5);
         this.scale(0.3F + this.random.nextFloat() * 0.1F);
         this.setSpriteFromAge(spriteSet);
         this.rCol = 1.0F;
         this.gCol = 0.8F + this.random.nextFloat() * 0.2F;
         this.bCol = 0.3F + this.random.nextFloat() * 0.2F;
      }

      public void tick() {
         super.tick();
      }

      @Override
      protected SingleQuadParticle.Layer getLayer() {
         return SingleQuadParticle.Layer.TRANSLUCENT;
      }

      @Override
      protected int getLightCoords(float partialTick) {
         return 15728880;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class SparkParticleProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public SparkParticleProvider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      @Override
      public Particle createParticle(
         SimpleParticleType type, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random
      ) {
         return new sengokuClient.GlowParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.spriteSet);
      }
   }
}
