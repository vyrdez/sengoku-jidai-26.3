package com.shioh.sengoku.client.config;

import com.shioh.sengoku.sengokuClient;
import com.shioh.sengoku.config.SengokuConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class ModMenuIntegrationAlt implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return parent -> createConfigScreen(parent);
   }

   private static Screen createConfigScreen(Screen parent) {
      SengokuConfig config = SengokuConfig.getInstance();
      ConfigBuilder builder = ConfigBuilder.create()
         .setParentScreen(parent)
         .setTitle(Component.literal("Sengoku Jidai Configuration"))
         .setSavingRunnable(config::save);
      ConfigEntryBuilder entryBuilder = builder.entryBuilder();
      ConfigCategory spawningCategory = builder.getOrCreateCategory(Component.literal("Spawning"));
      spawningCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Allow clan patrols"), config.clanPatrolsEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable or disable clan patrol spawning entirely. Default: enabled")})
            .setSaveConsumer(value -> config.clanPatrolsEnabled = value)
            .build()
      );
      spawningCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Allow bandit patrols"), config.banditPatrolsEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable or disable bandit patrol spawning entirely. Default: enabled")})
            .setSaveConsumer(value -> config.banditPatrolsEnabled = value)
            .build()
      );
      spawningCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Allow Yuki Onna"), config.yukiOnnaEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable or disable Yuki Onna spawning entirely. Default: enabled")})
            .setSaveConsumer(value -> config.yukiOnnaEnabled = value)
            .build()
      );
      spawningCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Allow night oni patrols"), config.nightZombiePatrolCheckInterval > 0)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable or disable night oni patrol spawning. Default: enabled")})
            .setSaveConsumer(value -> config.nightZombiePatrolCheckInterval = value ? Math.max(1, config.nightZombiePatrolCheckInterval) : 0)
            .build()
      );
      spawningCategory.addEntry(
         entryBuilder.startDoubleField(Component.literal("Night oni spawn chance"), config.nightZombiePatrolSpawnChance)
            .setDefaultValue(0.45)
            .setMin(0.0)
            .setMax(1.0)
            .setTooltip(new Component[]{Component.literal("Chance to spawn when checked (0.0 - 1.0). Default: 0.45")})
            .setSaveConsumer(value -> config.nightZombiePatrolSpawnChance = value)
            .build()
      );
      spawningCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Allow Kuchisaka Onna"), config.kuchisakaOnnaCheckInterval > 0)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable or disable Kuchisaka Onna spawning. Default: enabled")})
            .setSaveConsumer(value -> config.kuchisakaOnnaCheckInterval = value ? Math.max(1, config.kuchisakaOnnaCheckInterval) : 0)
            .build()
      );
      spawningCategory.addEntry(
         entryBuilder.startDoubleField(Component.literal("Kuchisaka spawn chance"), config.kuchisakaOnnaSpawnChance)
            .setDefaultValue(0.35)
            .setMin(0.0)
            .setMax(1.0)
            .setTooltip(new Component[]{Component.literal("Chance to spawn when checked (0.0 - 1.0). Default: 0.35")})
            .setSaveConsumer(value -> config.kuchisakaOnnaSpawnChance = value)
            .build()
      );
      ConfigCategory miscCategory = builder.getOrCreateCategory(Component.literal("Misc"));
      miscCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Enable boar neutral behavior"), config.pigBoarBehaviorEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable or disable boar behavior (calls for help/retaliation). Default: enabled")})
            .setSaveConsumer(value -> config.pigBoarBehaviorEnabled = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startDoubleField(Component.literal("Boar call-for-help radius"), config.pigCallForHelpRadius)
            .setDefaultValue(16.0)
            .setMin(0.0)
            .setMax(64.0)
            .setTooltip(new Component[]{Component.literal("Radius in blocks for nearby boars to be alerted. Default: 16.0")})
            .setSaveConsumer(value -> config.pigCallForHelpRadius = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startIntField(Component.literal("Boar retaliation duration (ticks)"), config.pigRetaliationDurationTicks)
            .setDefaultValue(200)
            .setMin(0)
            .setMax(2000)
            .setTooltip(new Component[]{Component.literal("How long (ticks) boars will keep retaliating. Default: 200")})
            .setSaveConsumer(value -> config.pigRetaliationDurationTicks = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Realistic guns mode (evil mode)"), config.realisticGunsMode)
            .setDefaultValue(false)
            .setTooltip(
               new Component[]{
                  Component.literal("A gun will never be as beautiful as a sword, but with a gun, you can take any sword you want. Default: disabled")
               }
            )
            .setSaveConsumer(value -> config.realisticGunsMode = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startDoubleField(Component.literal("Spectral bullet speed multiplier (balanced)"), config.spectralBulletMultiplier)
            .setDefaultValue(1.5)
            .setMin(1.0)
            .setMax(8.0)
            .setTooltip(
               new Component[]{
                  Component.literal("Velocity multiplier for bullets when Realistic Guns Mode is off. Vanilla crossbow speed is 1.0. Default: 1.5")
               }
            )
            .setSaveConsumer(value -> config.spectralBulletMultiplier = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startDoubleField(Component.literal("Bullet damage multiplier"), config.spectralBulletDamageMultiplier)
            .setDefaultValue(0.7)
            .setMin(0.1)
            .setMax(2.0)
            .setTooltip(
               new Component[]{
                  Component.literal("Scales musket ball hit damage independently of speed. Lower this if bullets are one-shotting things. Default: 0.7")
               }
            )
            .setSaveConsumer(value -> config.spectralBulletDamageMultiplier = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Yokai avoid Shide blocks"), config.monstersAvoidShideEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable or disable yokai avoiding Shide blocks. Default: enabled")})
            .setSaveConsumer(value -> config.monstersAvoidShideEnabled = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Deer flee from players"), config.llamasFleeEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable/disable deer fleeing from players. Default: enabled")})
            .setSaveConsumer(value -> config.llamasFleeEnabled = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Birds flee from players"), config.parrotsFleeEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable/disable birds fleeing from players. Default: enabled")})
            .setSaveConsumer(value -> config.parrotsFleeEnabled = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Crows flee from players"), config.crowsFleeEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable/disable crows fleeing from players. Default: enabled")})
            .setSaveConsumer(value -> config.crowsFleeEnabled = value)
            .build()
      );
      miscCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Cranes flee from players"), config.cranesFleeEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable/disable cranes fleeing from players. Default: enabled")})
            .setSaveConsumer(value -> config.cranesFleeEnabled = value)
            .build()
      );
      ConfigCategory visualsCategory = builder.getOrCreateCategory(Component.literal("Visuals"));
      visualsCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Enable ambient butterflies"), config.butterflyParticlesEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable or disable ambient butterfly particles entirely. Default: enabled")})
            .setSaveConsumer(value -> config.butterflyParticlesEnabled = value)
            .build()
      );
      visualsCategory.addEntry(
         entryBuilder.startDoubleField(Component.literal("Butterfly spawn rate multiplier"), config.butterflySpawnRateMultiplier)
            .setDefaultValue(1.0)
            .setMin(0.1)
            .setMax(5.0)
            .setTooltip(new Component[]{Component.literal("Scales how often butterflies spawn. 1.0 = default, 2.0 = twice as common, 0.5 = half as common.")})
            .setSaveConsumer(value -> config.butterflySpawnRateMultiplier = value)
            .build()
      );
      visualsCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Concealment vignette (hide in grass)"), config.concealmentVignetteEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable subtle vignette overlay when hiding in tall grass or certain flowers.")})
            .setSaveConsumer(value -> config.concealmentVignetteEnabled = value)
            .build()
      );
      visualsCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Weather ground fog particles (rain/storm)"), config.fogParticlesEnabled)
            .setDefaultValue(true)
            .setTooltip(new Component[]{Component.literal("Enable or disable the client-side ground fog particles that appear after rain or storms.")})
            .setSaveConsumer(value -> config.fogParticlesEnabled = value)
            .build()
      );
      visualsCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Mist weather volumetric fog particles"), config.mistFogParticlesEnabled)
            .setDefaultValue(true)
            .setTooltip(
               new Component[]{
                  Component.literal(
                     "Enable or disable larger fog particles during the mist weather event only. Very experiental, may cause performance issues on lower-end machines."
                  )
               }
            )
            .setSaveConsumer(value -> config.mistFogParticlesEnabled = value)
            .build()
      );
      visualsCategory.addEntry(
         entryBuilder.startIntSlider(Component.literal("Mist weather fog max range (blocks)"), config.mistFogMaxRange, 8, 128)
            .setDefaultValue(38)
            .setTooltip(
               new Component[]{
                  Component.literal("Maximum spawn radius for the larger fog particles during mist weather. Higher values spread fog farther out.")
               }
            )
            .setSaveConsumer(value -> config.mistFogMaxRange = value)
            .build()
      );
      visualsCategory.addEntry(
         entryBuilder.startIntSlider(Component.literal("Mist weather fog density"), (int)Math.round(config.mistFogDensityMultiplier * 100.0), 10, 300)
            .setDefaultValue(100)
            .setTextGetter(value -> Component.literal(value + "%"))
            .setTooltip(
               new Component[]{
                  Component.literal(
                     "Scales how many volumetric mist particles (not the ground fog) spawn and stay active at once. 100% = default. Lower for better performance, higher for denser mist."
                  )
               }
            )
            .setSaveConsumer(value -> config.mistFogDensityMultiplier = value.intValue() / 100.0)
            .build()
      );
      visualsCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Distant Horizons mist compatibility mode"), config.mistDistantHorizonsMode)
            .setDefaultValue(false)
            .setTooltip(
               new Component[]{
                  Component.literal(
                     "Uses renderer-based mist fog instead of sky fog so they can cover Distant Horizons LOD's. Will probably not work with shaders :( Default: disabled."
                  )
               }
            )
            .setSaveConsumer(value -> config.mistDistantHorizonsMode = value)
            .build()
      );
      visualsCategory.addEntry(
         entryBuilder.startBooleanToggle(Component.literal("Enable warm water (onsen) features"), config.warmWaterEnabled)
            .setDefaultValue(true)
            .setTooltip(
               new Component[]{Component.literal("Enable or disable all warm water features (particles, server checks, ice melting). Default: enabled")}
            )
            .setSaveConsumer(value -> config.warmWaterEnabled = value)
            .build()
      );
      visualsCategory.addEntry(
         entryBuilder.startIntSlider(Component.literal("Warm water particle radius (blocks)"), config.warmWaterParticleRadius, 8, 128)
            .setDefaultValue(32)
            .setTooltip(
               new Component[]{
                  Component.literal("How far from the spring fog and flat-fog particles are visible. Lower = fewer particles, better performance. Default: 32")
               }
            )
            .setSaveConsumer(value -> {
               config.warmWaterParticleRadius = value;
               sengokuClient.invalidateWarmWaterCache();
            })
            .build()
      );
      return builder.build();
   }
}
