package com.shioh.sengoku.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class SengokuConfig {
   private static final Path CONFIG_PATH = Paths.get("config", "sengoku.properties");
   private static final Path CLIENT_CONFIG_PATH = Paths.get("config", "sengoku-client.properties");
   private static SengokuConfig INSTANCE = null;
   public int banditPatrolCheckInterval = 1000;
   public boolean banditPatrolsEnabled = true;
   public int clanPatrolCheckInterval = 7200;
   public boolean clanPatrolsEnabled = true;
   public double clanPatrolSpawnChance = 0.5;
   public int yukiOnnaCheckInterval = 7200;
   public boolean yukiOnnaEnabled = true;
   public double yukiOnnaSpawnChance = 1.0;
   public int nightZombiePatrolCheckInterval = 600;
   public double nightZombiePatrolSpawnChance = 0.45;
   public int kuchisakaOnnaCheckInterval = 1200;
   public double kuchisakaOnnaSpawnChance = 0.35;
   public int shinobiPatrolCheckInterval = 1200;
   public boolean shinobiPatrolsEnabled = true;
   public double shinobiPatrolSpawnChance = 0.35;
   public boolean concealmentVignetteEnabled = true;
   public boolean fogParticlesEnabled = true;
   public boolean mistFogParticlesEnabled = true;
   public int mistFogMaxRange = 38;
   public double mistFogDensityMultiplier = 1.0;
   public boolean mistDistantHorizonsMode = false;
   public boolean warmWaterEnabled = true;
   public int warmWaterParticleRadius = 32;
   public boolean butterflyParticlesEnabled = true;
   public double butterflySpawnRateMultiplier = 1.0;
   public boolean monstersAvoidShideEnabled = true;
   public boolean llamasFleeEnabled = true;
   public boolean parrotsFleeEnabled = true;
   public boolean crowsFleeEnabled = true;
   public boolean cranesFleeEnabled = true;
   public boolean pigBoarBehaviorEnabled = true;
   public double pigCallForHelpRadius = 16.0;
   public int pigRetaliationDurationTicks = 200;
   public boolean realisticGunsMode = false;
   public double spectralBulletMultiplier = 1.5;
   public double spectralBulletDamageMultiplier = 0.7;

   public static SengokuConfig getInstance() {
      if (INSTANCE == null) {
         INSTANCE = load();
      }

      return INSTANCE;
   }

   private static SengokuConfig load() {
      SengokuConfig config = new SengokuConfig();
      if (Files.exists(CONFIG_PATH)) {
         try {
            Properties props = new Properties();
            props.load(Files.newInputStream(CONFIG_PATH));
            config.banditPatrolCheckInterval = Integer.parseInt(props.getProperty("banditPatrolCheckInterval", "1000"));
            config.banditPatrolsEnabled = Boolean.parseBoolean(props.getProperty("banditPatrolsEnabled", "true"));
            config.clanPatrolCheckInterval = Integer.parseInt(props.getProperty("clanPatrolCheckInterval", "7200"));
            config.clanPatrolsEnabled = Boolean.parseBoolean(props.getProperty("clanPatrolsEnabled", "true"));
            config.clanPatrolSpawnChance = Double.parseDouble(props.getProperty("clanPatrolSpawnChance", "0.50"));
            config.yukiOnnaCheckInterval = Integer.parseInt(props.getProperty("yukiOnnaCheckInterval", "7200"));
            config.yukiOnnaEnabled = Boolean.parseBoolean(props.getProperty("yukiOnnaEnabled", "true"));
            config.yukiOnnaSpawnChance = Double.parseDouble(props.getProperty("yukiOnnaSpawnChance", "1.0"));
            config.nightZombiePatrolCheckInterval = Integer.parseInt(props.getProperty("nightZombiePatrolCheckInterval", "600"));
            config.nightZombiePatrolSpawnChance = Double.parseDouble(props.getProperty("nightZombiePatrolSpawnChance", "0.45"));
            config.kuchisakaOnnaCheckInterval = Integer.parseInt(props.getProperty("kuchisakaOnnaCheckInterval", "1200"));
            config.kuchisakaOnnaSpawnChance = Double.parseDouble(props.getProperty("kuchisakaOnnaSpawnChance", "0.35"));
            config.shinobiPatrolCheckInterval = Integer.parseInt(props.getProperty("shinobiPatrolCheckInterval", "1200"));
            config.shinobiPatrolsEnabled = Boolean.parseBoolean(props.getProperty("shinobiPatrolsEnabled", "true"));
            config.shinobiPatrolSpawnChance = Double.parseDouble(props.getProperty("shinobiPatrolSpawnChance", "0.35"));
            config.concealmentVignetteEnabled = Boolean.parseBoolean(props.getProperty("concealmentVignetteEnabled", "true"));
            config.fogParticlesEnabled = Boolean.parseBoolean(props.getProperty("fogParticlesEnabled", "true"));
            config.mistFogParticlesEnabled = Boolean.parseBoolean(props.getProperty("mistFogParticlesEnabled", "true"));
            config.mistFogMaxRange = Integer.parseInt(props.getProperty("mistFogMaxRange", "38"));
            config.mistFogDensityMultiplier = Double.parseDouble(props.getProperty("mistFogDensityMultiplier", "1.0"));
            config.mistDistantHorizonsMode = Boolean.parseBoolean(props.getProperty("mistDistantHorizonsMode", "false"));
            config.warmWaterEnabled = Boolean.parseBoolean(props.getProperty("warmWaterEnabled", "true"));
            config.warmWaterParticleRadius = Integer.parseInt(props.getProperty("warmWaterParticleRadius", "32"));
            config.monstersAvoidShideEnabled = Boolean.parseBoolean(props.getProperty("monstersAvoidShideEnabled", "true"));
            config.llamasFleeEnabled = Boolean.parseBoolean(props.getProperty("llamasFleeEnabled", "true"));
            config.parrotsFleeEnabled = Boolean.parseBoolean(props.getProperty("parrotsFleeEnabled", "true"));
            config.crowsFleeEnabled = Boolean.parseBoolean(props.getProperty("crowsFleeEnabled", "true"));
            config.cranesFleeEnabled = Boolean.parseBoolean(props.getProperty("cranesFleeEnabled", "true"));
            config.pigBoarBehaviorEnabled = Boolean.parseBoolean(props.getProperty("pigBoarBehaviorEnabled", "true"));
            config.pigCallForHelpRadius = Double.parseDouble(props.getProperty("pigCallForHelpRadius", "16.0"));
            config.pigRetaliationDurationTicks = Integer.parseInt(props.getProperty("pigRetaliationDurationTicks", "200"));
            config.realisticGunsMode = Boolean.parseBoolean(props.getProperty("realisticGunsMode", "false"));
            config.spectralBulletMultiplier = Double.parseDouble(props.getProperty("spectralBulletMultiplier", "2.5"));
            config.spectralBulletDamageMultiplier = Double.parseDouble(props.getProperty("spectralBulletDamageMultiplier", "0.5"));
         } catch (IOException | NumberFormatException e) {
            System.err.println("Failed to load Sengoku config, using defaults: " + e.getMessage());
         }
      }

      if (Files.exists(CLIENT_CONFIG_PATH)) {
         try {
            Properties cprops = new Properties();
            cprops.load(Files.newInputStream(CLIENT_CONFIG_PATH));
            config.concealmentVignetteEnabled = Boolean.parseBoolean(
               cprops.getProperty("concealmentVignetteEnabled", String.valueOf(config.concealmentVignetteEnabled))
            );
            config.fogParticlesEnabled = Boolean.parseBoolean(cprops.getProperty("fogParticlesEnabled", String.valueOf(config.fogParticlesEnabled)));
            config.mistFogParticlesEnabled = Boolean.parseBoolean(cprops.getProperty("mistFogParticlesEnabled", String.valueOf(config.mistFogParticlesEnabled)));
            config.mistFogMaxRange = Integer.parseInt(cprops.getProperty("mistFogMaxRange", String.valueOf(config.mistFogMaxRange)));
            config.mistFogDensityMultiplier = Double.parseDouble(
               cprops.getProperty("mistFogDensityMultiplier", String.valueOf(config.mistFogDensityMultiplier))
            );
            config.mistDistantHorizonsMode = Boolean.parseBoolean(cprops.getProperty("mistDistantHorizonsMode", String.valueOf(config.mistDistantHorizonsMode)));
            config.warmWaterEnabled = Boolean.parseBoolean(cprops.getProperty("warmWaterEnabled", String.valueOf(config.warmWaterEnabled)));
            config.warmWaterParticleRadius = Integer.parseInt(cprops.getProperty("warmWaterParticleRadius", String.valueOf(config.warmWaterParticleRadius)));
            config.butterflyParticlesEnabled = Boolean.parseBoolean(
               cprops.getProperty("butterflyParticlesEnabled", String.valueOf(config.butterflyParticlesEnabled))
            );
            config.butterflySpawnRateMultiplier = Double.parseDouble(
               cprops.getProperty("butterflySpawnRateMultiplier", String.valueOf(config.butterflySpawnRateMultiplier))
            );
         } catch (IOException | NumberFormatException e) {
            System.err.println("Failed to load Sengoku client config, using defaults: " + e.getMessage());
         }
      }

      config.save();
      return config;
   }

   public void save() {
      try {
         Files.createDirectories(CONFIG_PATH.getParent());
         Properties props = new Properties();
         props.setProperty("banditPatrolCheckInterval", String.valueOf(this.banditPatrolCheckInterval));
         props.setProperty("banditPatrolsEnabled", String.valueOf(this.banditPatrolsEnabled));
         props.setProperty("clanPatrolCheckInterval", String.valueOf(this.clanPatrolCheckInterval));
         props.setProperty("clanPatrolsEnabled", String.valueOf(this.clanPatrolsEnabled));
         props.setProperty("clanPatrolSpawnChance", String.valueOf(this.clanPatrolSpawnChance));
         props.setProperty("yukiOnnaCheckInterval", String.valueOf(this.yukiOnnaCheckInterval));
         props.setProperty("yukiOnnaEnabled", String.valueOf(this.yukiOnnaEnabled));
         props.setProperty("yukiOnnaSpawnChance", String.valueOf(this.yukiOnnaSpawnChance));
         props.setProperty("nightZombiePatrolCheckInterval", String.valueOf(this.nightZombiePatrolCheckInterval));
         props.setProperty("nightZombiePatrolSpawnChance", String.valueOf(this.nightZombiePatrolSpawnChance));
         props.setProperty("kuchisakaOnnaCheckInterval", String.valueOf(this.kuchisakaOnnaCheckInterval));
         props.setProperty("kuchisakaOnnaSpawnChance", String.valueOf(this.kuchisakaOnnaSpawnChance));
         props.setProperty("shinobiPatrolCheckInterval", String.valueOf(this.shinobiPatrolCheckInterval));
         props.setProperty("shinobiPatrolsEnabled", String.valueOf(this.shinobiPatrolsEnabled));
         props.setProperty("shinobiPatrolSpawnChance", String.valueOf(this.shinobiPatrolSpawnChance));
         props.setProperty("concealmentVignetteEnabled", String.valueOf(this.concealmentVignetteEnabled));
         props.setProperty("fogParticlesEnabled", String.valueOf(this.fogParticlesEnabled));
         props.setProperty("mistFogParticlesEnabled", String.valueOf(this.mistFogParticlesEnabled));
         props.setProperty("mistFogMaxRange", String.valueOf(this.mistFogMaxRange));
         props.setProperty("mistFogDensityMultiplier", String.valueOf(this.mistFogDensityMultiplier));
         props.setProperty("mistDistantHorizonsMode", String.valueOf(this.mistDistantHorizonsMode));
         props.setProperty("warmWaterEnabled", String.valueOf(this.warmWaterEnabled));
         props.setProperty("warmWaterParticleRadius", String.valueOf(this.warmWaterParticleRadius));
         props.setProperty("monstersAvoidShideEnabled", String.valueOf(this.monstersAvoidShideEnabled));
         props.setProperty("llamasFleeEnabled", String.valueOf(this.llamasFleeEnabled));
         props.setProperty("parrotsFleeEnabled", String.valueOf(this.parrotsFleeEnabled));
         props.setProperty("crowsFleeEnabled", String.valueOf(this.crowsFleeEnabled));
         props.setProperty("cranesFleeEnabled", String.valueOf(this.cranesFleeEnabled));
         props.setProperty("pigBoarBehaviorEnabled", String.valueOf(this.pigBoarBehaviorEnabled));
         props.setProperty("pigCallForHelpRadius", String.valueOf(this.pigCallForHelpRadius));
         props.setProperty("pigRetaliationDurationTicks", String.valueOf(this.pigRetaliationDurationTicks));
         props.setProperty("realisticGunsMode", String.valueOf(this.realisticGunsMode));
         props.setProperty("spectralBulletMultiplier", String.valueOf(this.spectralBulletMultiplier));
         props.setProperty("spectralBulletDamageMultiplier", String.valueOf(this.spectralBulletDamageMultiplier));
         props.store(
            Files.newOutputStream(CONFIG_PATH),
            "Sengoku Jidai Configuration\nSpawn intervals are in ticks (20 ticks = 1 second)\nSpawn chances are percentages from 0.0 to 1.0"
         );
         Properties cprops = new Properties();
         cprops.setProperty("concealmentVignetteEnabled", String.valueOf(this.concealmentVignetteEnabled));
         cprops.setProperty("fogParticlesEnabled", String.valueOf(this.fogParticlesEnabled));
         cprops.setProperty("mistFogParticlesEnabled", String.valueOf(this.mistFogParticlesEnabled));
         cprops.setProperty("mistFogMaxRange", String.valueOf(this.mistFogMaxRange));
         cprops.setProperty("mistFogDensityMultiplier", String.valueOf(this.mistFogDensityMultiplier));
         cprops.setProperty("mistDistantHorizonsMode", String.valueOf(this.mistDistantHorizonsMode));
         cprops.setProperty("warmWaterEnabled", String.valueOf(this.warmWaterEnabled));
         cprops.setProperty("warmWaterParticleRadius", String.valueOf(this.warmWaterParticleRadius));
         cprops.setProperty("butterflyParticlesEnabled", String.valueOf(this.butterflyParticlesEnabled));
         cprops.setProperty("butterflySpawnRateMultiplier", String.valueOf(this.butterflySpawnRateMultiplier));
         Files.createDirectories(CLIENT_CONFIG_PATH.getParent());
         cprops.store(Files.newOutputStream(CLIENT_CONFIG_PATH), "Sengoku Jidai Client Configuration\nClient-side visual and input timing settings\n");
      } catch (IOException e) {
         System.err.println("Failed to save Sengoku config: " + e.getMessage());
      }
   }

   public static void reload() {
      INSTANCE = load();
   }
}
