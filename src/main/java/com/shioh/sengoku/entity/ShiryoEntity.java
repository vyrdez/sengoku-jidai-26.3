package com.shioh.sengoku.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.shioh.sengoku.registry.SoundRegistry;
import com.shioh.sengoku.villager.VillagerTradeLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import com.shioh.sengoku.villager.VillagerTradeLoader.ItemListing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class ShiryoEntity extends Villager {
   private static final int SHIRYO_TRADE_MAX_USES = 12;
   private static final long SHIRYO_TRADE_REFRESH_INTERVAL = 12000L;
   private static final String SHIRYO_REFRESH_TAG = "ShiryoTradeRefreshTick";
   private static final TagKey<Block> SPAWNABLE_ON = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("sengoku", "shiryo_spawnable_on"));
   private long nextTradeRefreshTick;
   private static final ItemListing[][] SHIRYO_TRADES = new ItemListing[][]{
      {
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.NETHER_WART, 18, 1, 12, 2),
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.NETHERRACK, 32, 1, 12, 2),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.SOUL_TORCH, 8), 1, 8, 12, 1, 0.05F),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.NETHER_BRICKS, 12), 1, 12, 12, 1, 0.05F)
      },
      {
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.MAGMA_CREAM, 5, 1, 12, 5),
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.SOUL_SAND, 16, 1, 12, 5),
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.WITHER_ROSE, 4, 1, 12, 5),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.FIRE_CHARGE, 3), 2, 3, 12, 5, 0.05F),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.GLOWSTONE, 8), 2, 8, 12, 5, 0.05F)
      },
      {
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.BLAZE_ROD, 4, 1, 12, 10),
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.BLACKSTONE, 24, 1, 12, 10),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.RABBIT_FOOT, 8), 3, 8, 12, 10, 0.05F),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.SOUL_LANTERN), 3, 1, 12, 10, 0.05F)
      },
      {
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.CRYING_OBSIDIAN, 2, 1, 12, 15),
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.GHAST_TEAR, 1, 2, 12, 15),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.OBSIDIAN, 4), 3, 4, 12, 15, 0.05F),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.IRON_CHAIN, 6), 4, 6, 12, 15, 0.05F)
      },
      {
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.GOLD_INGOT, 12, 1, 12, 30),
            new VillagerTradeLoader.EmeraldsForItemsTrade(Items.ANCIENT_DEBRIS, 1, 8, 12, 30),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.RESPAWN_ANCHOR), 12, 1, 12, 30, 0.05F),
            new VillagerTradeLoader.ItemsForEmeraldsTrade(new ItemStack(Items.ENDER_PEARL, 2), 5, 2, 12, 30, 0.05F)
      }
   };

   public ShiryoEntity(EntityType<? extends Villager> entityType, Level level) {
      super(entityType, level);
      VillagerData data = this.getVillagerData();
      super.setVillagerData(data.withProfession(BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NITWIT)));
   }

   public void setVillagerData(VillagerData villagerData) {
      super.setVillagerData(villagerData.withProfession(BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NITWIT)));
   }

   public boolean canRestock() {
      return true;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.35));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnData) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnData);
      this.setVillagerData(this.getVillagerData().withProfession(BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NITWIT)));
      this.nextTradeRefreshTick = this.level().getGameTime() + 12000L;
      return data;
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide() && this.nextTradeRefreshTick > 0L && this.level().getGameTime() >= this.nextTradeRefreshTick) {
         this.refreshShiryoTrades();
         this.nextTradeRefreshTick = this.level().getGameTime() + 12000L;
      }
   }

   @Override
   protected void updateTrades(ServerLevel serverLevel) {
      this.updateTrades();
   }

   protected void updateTrades() {
      int level = this.getVillagerData().level();
      if (level >= 1 && level <= SHIRYO_TRADES.length) {
         MerchantOffers offers = this.getOffers();
         ItemListing[] listings = SHIRYO_TRADES[level - 1];
         for (ItemListing listing : listings) {
            offers.add(listing.getOffer(this, this.random));
         }
      }
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float amount) {
      return damageSource.is(DamageTypes.WITHER) ? false : super.hurtServer(serverLevel, damageSource, amount);
   }

   public boolean canBeAffected(MobEffectInstance effectInstance) {
      return effectInstance.is(MobEffects.WITHER) ? false : super.canBeAffected(effectInstance);
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (!this.isAlive() || this.isSleeping() || this.isTrading() || player.isSecondaryUseActive()) {
         return InteractionResult.PASS;
      }

      if (this.isBaby()) {
         return InteractionResult.SUCCESS;
      }

      if (this.level().isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      MerchantOffers offers = this.getOffers();
      if (offers.isEmpty()) {
         this.updateTrades();
         offers = this.getOffers();
      }

      if (offers.isEmpty()) {
         this.playSound(SoundRegistry.SHIRYO_AMBIENT, 0.7F, 1.1F);
         return InteractionResult.CONSUME;
      } else {
         player.awardStat(Stats.TALKED_TO_VILLAGER);
         this.setTradingPlayer(player);
         this.openTradingScreen(player, this.getDisplayName(), this.getVillagerData().level());
         return InteractionResult.CONSUME;
      }
   }

   protected SoundEvent getAmbientSound() {
      return SoundRegistry.SHIRYO_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundRegistry.SHIRYO_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundRegistry.SHIRYO_DEATH;
   }

   protected SoundEvent getTradeUpdatedSound(boolean sold) {
      return sold ? SoundRegistry.SHIRYO_AMBIENT : SoundRegistry.SHIRYO_HURT;
   }

   protected void addAdditionalSaveData(ValueOutput tag) {
      super.addAdditionalSaveData(tag);
      tag.putLong("ShiryoTradeRefreshTick", this.nextTradeRefreshTick);
   }

   public void readAdditionalSaveData(ValueInput tag) {
      super.readAdditionalSaveData(tag);
      this.nextTradeRefreshTick = tag.getLong("ShiryoTradeRefreshTick").orElse(this.level().getGameTime() + 12000L);
   }

   private void refreshShiryoTrades() {
      for (MerchantOffer offer : this.getOffers()) {
         offer.resetUses();
      }
   }

   public static boolean checkShiryoSpawnRules(
      EntityType<? extends Mob> entityType, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos, RandomSource random
   ) {
      return level instanceof ServerLevel serverLevel && serverLevel.dimension() != Level.NETHER
         ? false
         : level.getBlockState(pos.below()).is(SPAWNABLE_ON)
            && level.getBlockState(pos).isAir()
            && level.getBlockState(pos.above()).isAir()
            && Mob.checkMobSpawnRules(entityType, level, spawnType, pos, random);
   }
}
