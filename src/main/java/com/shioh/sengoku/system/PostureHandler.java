package com.shioh.sengoku.system;

import net.minecraft.tags.ItemTags;
import com.shioh.sengoku.entity.ai.WeaponBlockGoal;
import com.shioh.sengoku.item.BasicWeaponItem;
import com.shioh.sengoku.item.KanaboItem;
import com.shioh.sengoku.item.OdachiItem;
import com.shioh.sengoku.item.SweeplessItem;
import com.shioh.sengoku.item.TantoItem;
import com.shioh.sengoku.item.TetsuboItem;
import com.shioh.sengoku.item.YariItem;
import com.shioh.sengoku.registry.ParticleRegistry;
import com.shioh.sengoku.registry.SoundRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;

public class PostureHandler {
   private static final float PERFECT_PARRY_REDIRECT_MULTIPLIER = 0.3F;
   private static final float PERFECT_PARRY_DIAMOND_AND_ABOVE_RESISTANCE = 0.7F;
   private static final float PERFECT_PARRY_IRON_RESISTANCE = 0.7F;
   private static final float PERFECT_PARRY_STONE_AND_GOLD_RESISTANCE = 0.4F;
   private static final float PERFECT_PARRY_WOOD_RESISTANCE = 0.2F;
   private static final int GUARD_BREAK_COOLDOWN_TICKS = 60;
   private static final float HUNGER_RECOVERY_FLOOR = 0.3F;
   private static final int GUARD_BREAK_SLOW_TICKS = 24;
   private static final float SWORD_POSTURE_DAMAGE_MULTIPLIER = 0.85F;
   private static final float TANTO_POSTURE_DAMAGE_MULTIPLIER = 0.7F;
   private static final float YARI_POSTURE_DAMAGE_MULTIPLIER = 0.8F;
   private static final float TETSUBO_POSTURE_DAMAGE_MULTIPLIER = 0.95F;
   private static final float KANABO_POSTURE_DAMAGE_MULTIPLIER = 1.1F;
   private static final float ODACHI_POSTURE_DAMAGE_MULTIPLIER = 1.1F;
   private static final Identifier BROKEN_GUARD_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("sengoku", "broken_guard_speed");
   private static final AttributeModifier BROKEN_GUARD_SPEED_MODIFIER = new AttributeModifier(BROKEN_GUARD_SPEED_MODIFIER_ID, -0.2, Operation.ADD_MULTIPLIED_BASE);
   private static final double BROKEN_GUARD_SPEED_REDUCTION = -0.2;
   private static final Map<UUID, Float> postureMap = new HashMap<>();
   private static final Map<UUID, Long> guardBrokenPlayers = new HashMap<>();
   private static final Map<UUID, Long> guardBrokenSlowPlayers = new HashMap<>();
   private static final java.util.Set<UUID> activeBrokenGuardSlowModifiers = new java.util.HashSet<>();

   public static boolean applyPostureDamage(Player player, float damage, LivingEntity attacker) {
      return applyRawPostureDamage(player, computeIncomingPostureDamage(damage, attacker), attacker, true, false);
   }

   public static void redirectPerfectParryPostureDamage(LivingEntity attacker, float damage, LivingEntity defender) {
      float redirectedDamage = computeIncomingPostureDamage(damage, attacker) * 0.3F;
      if (!(redirectedDamage <= 0.0F) && attacker != null) {
         if (attacker instanceof Player playerAttacker) {
            applyRawPostureDamage(playerAttacker, redirectedDamage, defender, false, true);
         } else {
            if (attacker instanceof Mob mobAttacker) {
               WeaponBlockGoal.applyDirectPostureDamage(mobAttacker, Math.max(1, Math.round(redirectedDamage)), defender);
            }
         }
      }
   }

   public static boolean applyPerfectParryPostureDamage(Player player, float damage, LivingEntity attacker) {
      if (player == null) {
         return false;
      }

      float incomingPostureDamage = computeIncomingPostureDamage(damage, attacker);
      if (incomingPostureDamage <= 0.0F) {
         return false;
      }

      float resistance = getPerfectParryPostureResistance(getPostureWeapon(player));
      float reducedPostureDamage = incomingPostureDamage * (1.0F - resistance);
      return reducedPostureDamage <= 0.0F ? false : applyRawPostureDamage(player, reducedPostureDamage, attacker, false, true);
   }

   public static boolean applyPartialParryPostureDamage(Player player, float damage, LivingEntity attacker) {
      return applyRawPostureDamage(player, computeIncomingPostureDamage(damage, attacker), attacker, true, true);
   }

   public static int getPerfectParryWindowTicks(ItemStack stack, int baseWindow) {
      int clampedBaseWindow = Math.max(1, baseWindow);
      PostureHandler.PerfectParryTier tier = classifyPerfectParryTier(stack);

      return switch (tier) {
         case DIAMOND_AND_ABOVE -> clampedBaseWindow;
         case IRON -> Math.max(1, clampedBaseWindow - 1);
         case STONE_OR_GOLD -> Math.max(1, clampedBaseWindow - 1);
         case WOOD -> Math.max(1, clampedBaseWindow - 1);
         case UNKNOWN -> clampedBaseWindow;
      };
   }

   public static float computeIncomingPostureDamage(float damage, LivingEntity attacker) {
      return damage * getAttackerPostureDamageMultiplier(attacker);
   }

   private static boolean applyRawPostureDamage(Player player, float postureDamage, LivingEntity attacker, boolean damageBlockingItem, boolean isParry) {
      if (player == null) {
         return false;
      }

      UUID id = player.getUUID();
      float maxPosture = getMaxPostureValue(player);
      if (isGuardBroken(player)) {
         return false;
      }

      float current = Math.min(postureMap.getOrDefault(id, 0.0F), maxPosture);
      float newValue = current + postureDamage;
      postureMap.put(id, Math.min(newValue, maxPosture));
      ItemStack blockingItem = getPostureWeapon(player);
      boolean isWeaponBlock = (blockingItem.getItem() instanceof SwordItem || blockingItem.is(ItemTags.SWORDS))
         || (blockingItem.getItem() instanceof AxeItem || blockingItem.is(ItemTags.AXES))
         || blockingItem.getItem() instanceof SweeplessItem;
      if (isWeaponBlock && player.level() != null && !player.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
         serverPlayer.level().sendParticles(ParticleRegistry.POSTURE_SPARK, player.getX(), player.getY() + 1.5, player.getZ(), 8, 0.3, 0.3, 0.3, 0.1);
         double lookX = -Math.sin(Math.toRadians(player.getYRot())) * Math.cos(Math.toRadians(player.getXRot()));
         double lookY = -Math.sin(Math.toRadians(player.getXRot()));
         double lookZ = Math.cos(Math.toRadians(player.getYRot())) * Math.cos(Math.toRadians(player.getXRot()));
         if (isParry) {
            serverPlayer.level()
               .sendParticles(
                  ParticleRegistry.BLOCK_PARTICLE,
                  player.getX() + lookX * 1.5,
                  player.getEyeY() + lookY * 1.5,
                  player.getZ() + lookZ * 1.5,
                  1,
                  0.0,
                  0.0,
                  0.0,
                  0.0
               );
         }
      }

      if (damageBlockingItem && !blockingItem.isEmpty()) {
         int durabilityLoss = 1 + Mth.floor(postureDamage * 0.35F);
         durabilityLoss = Math.min(durabilityLoss, 2);
         blockingItem.hurtAndBreak(durabilityLoss, player, EquipmentSlot.MAINHAND);
      }

      if (newValue >= maxPosture) {
         guardBrokenPlayers.put(id, player.level().getGameTime() + 60L);
         guardBrokenSlowPlayers.put(id, player.level().getGameTime() + 24L);
         postureMap.put(id, maxPosture);
         player.stopUsingItem();
         if (!player.level().isClientSide() && !blockingItem.isEmpty()) {
            player.getCooldowns().addCooldown(blockingItem, 60);
         }

         player.level().playSound(null, player.blockPosition(), SoundRegistry.POSTURE_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
         if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.level().sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0, player.getZ(), 16, 1.0, 1.0, 1.0, 0.2);
         }

         return true;
      } else {
         return false;
      }
   }

   public static float getAttackerPostureDamageMultiplier(LivingEntity attacker) {
      if (attacker == null) {
         return 1.0F;
      } else {
         ItemStack weapon = attacker.getMainHandItem();
         if (weapon.isEmpty()) {
            return 1.0F;
         } else if (weapon.getItem() instanceof TetsuboItem) {
            return 0.95F;
         } else if (weapon.getItem() instanceof KanaboItem) {
            return 1.1F;
         } else if (weapon.getItem() instanceof OdachiItem) {
            return 1.1F;
         } else if (weapon.getItem() instanceof TantoItem) {
            return 0.7F;
         } else if (weapon.getItem() instanceof YariItem) {
            return 0.8F;
         } else {
            return !(weapon.getItem() instanceof SwordItem || weapon.is(ItemTags.SWORDS)) && !(weapon.getItem() instanceof BasicWeaponItem) ? 1.0F : 0.85F;
         }
      }
   }

   public static void tick(Player player) {
      if (player != null) {
         float maxPosture = getMaxPostureValue(player);
         UUID id = player.getUUID();
         float current = postureMap.getOrDefault(id, 0.0F);
         if (current > maxPosture) {
            postureMap.put(id, maxPosture);
         }

         syncBrokenGuardMovementModifier(player);
         if (isGuardBroken(player) && player.isUsingItem()) {
            player.stopUsingItem();
         }

         if (player.tickCount % 5 == 0) {
            current = postureMap.getOrDefault(id, 0.0F);
            if (!isGuardBroken(player)) {
               boolean blocking = player.isBlocking();
               float recoveryRate = blocking ? 1.0F : 2.0F;
               float hunger = player.getFoodData().getFoodLevel();
               float hungerFactor = Mth.clamp(hunger / 20.0F, 0.3F, 1.0F);
               recoveryRate *= hungerFactor;
               if (current > 0.0F) {
                  float newValue = Math.max(0.0F, current - recoveryRate);
                  postureMap.put(id, newValue);
               }
            }
         }
      }
   }

   public static boolean isGuardBroken(Player player) {
      if (player == null) {
         return false;
      } else {
         UUID id = player.getUUID();
         Long expiry = guardBrokenPlayers.get(id);
         if (expiry == null) {
            return false;
         } else if (player.level().getGameTime() > expiry) {
            guardBrokenPlayers.remove(id);
            return false;
         } else {
            return true;
         }
      }
   }

   public static float getCurrentPosture(Player player) {
      return player == null ? 0.0F : Math.min(postureMap.getOrDefault(player.getUUID(), 0.0F), getMaxPostureValue(player));
   }

   public static float getMaxPostureValue(Player player) {
      return player == null ? WeaponPostureStats.getMaxPosture(ItemStack.EMPTY) : WeaponPostureStats.getMaxPosture(getPostureWeapon(player));
   }

   public static void resetPosture(Player player) {
      if (player != null) {
         postureMap.remove(player.getUUID());
         guardBrokenPlayers.remove(player.getUUID());
         guardBrokenSlowPlayers.remove(player.getUUID());
         syncBrokenGuardMovementModifier(player);
      }
   }

   private static ItemStack getPostureWeapon(Player player) {
      if (player == null) {
         return ItemStack.EMPTY;
      }

      ItemStack useItem = player.getUseItem();
      if (isPostureWeapon(useItem)) {
         return useItem;
      }

      ItemStack mainHand = player.getMainHandItem();
      return isPostureWeapon(mainHand) ? mainHand : ItemStack.EMPTY;
   }

   private static boolean isPostureWeapon(ItemStack stack) {
      return stack != null
         && !stack.isEmpty()
         && (
            (stack.getItem() instanceof SwordItem || stack.is(ItemTags.SWORDS))
               || (stack.getItem() instanceof AxeItem || stack.is(ItemTags.AXES))
               || stack.getItem() instanceof TridentItem
               || stack.getItem() instanceof MaceItem
               || stack.getItem() instanceof SweeplessItem
               || stack.getItem() instanceof BasicWeaponItem
         );
   }

   private static float getPerfectParryPostureResistance(ItemStack stack) {
      PostureHandler.PerfectParryTier tier = classifyPerfectParryTier(stack);

      return switch (tier) {
         case DIAMOND_AND_ABOVE -> 0.7F;
         case IRON -> 0.7F;
         case STONE_OR_GOLD -> 0.4F;
         case WOOD -> 0.2F;
         case UNKNOWN -> 0.0F;
      };
   }

   private static PostureHandler.PerfectParryTier classifyPerfectParryTier(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.getItem() instanceof TieredItem tieredItem) {
            Tier tier = tieredItem.getTier();
            String tierName = tier == null ? "" : tier.toString().toLowerCase();
            if (tierName.contains("netherite") || tierName.contains("diamond")) {
               return PostureHandler.PerfectParryTier.DIAMOND_AND_ABOVE;
            }

            if (tierName.contains("iron")) {
               return PostureHandler.PerfectParryTier.IRON;
            }

            if (tierName.contains("gold")) {
               return PostureHandler.PerfectParryTier.STONE_OR_GOLD;
            }

            if (tierName.contains("stone")) {
               return PostureHandler.PerfectParryTier.STONE_OR_GOLD;
            }

            if (tierName.contains("wood")) {
               return PostureHandler.PerfectParryTier.WOOD;
            }

            int tierUses;
            try {
               tierUses = tier == null ? -1 : tier.getUses();
            } catch (Throwable ignored) {
               tierUses = -1;
            }

            if (tierUses >= 1500) {
               return PostureHandler.PerfectParryTier.DIAMOND_AND_ABOVE;
            } else if (tierUses >= 250) {
               return PostureHandler.PerfectParryTier.IRON;
            } else if (tierUses >= 100 || tierUses == 32) {
               return PostureHandler.PerfectParryTier.STONE_OR_GOLD;
            } else {
               return tierUses > 0 ? PostureHandler.PerfectParryTier.WOOD : PostureHandler.PerfectParryTier.DIAMOND_AND_ABOVE;
            }
         } else {
            String itemPath = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            if (itemPath.startsWith("wooden_") || itemPath.startsWith("wood_")) {
               return PostureHandler.PerfectParryTier.WOOD;
            }
            if (itemPath.startsWith("stone_") || itemPath.startsWith("golden_") || itemPath.startsWith("gold_")) {
               return PostureHandler.PerfectParryTier.STONE_OR_GOLD;
            }
            if (itemPath.startsWith("iron_") || itemPath.startsWith("copper_")) {
               return PostureHandler.PerfectParryTier.IRON;
            }
            return PostureHandler.PerfectParryTier.DIAMOND_AND_ABOVE;
         }
      } else {
         return PostureHandler.PerfectParryTier.UNKNOWN;
      }
   }

   private static void syncBrokenGuardMovementModifier(Player player) {
      if (player != null) {
         UUID uid = player.getUUID();
         boolean slowed = false;
         Long slowExpiry = guardBrokenSlowPlayers.get(uid);
         if (slowExpiry != null) {
            long now = player.level().getGameTime();
            if (now <= slowExpiry) {
               slowed = true;
            } else {
               guardBrokenSlowPlayers.remove(uid);
            }
         }

         if (!slowed && !activeBrokenGuardSlowModifiers.contains(uid)) {
            return;
         }

         try {
            AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movementSpeed == null) {
               return;
            }

            AttributeModifier existingModifier = movementSpeed.getModifier(BROKEN_GUARD_SPEED_MODIFIER_ID);
            if (slowed) {
               if (existingModifier == null) {
                  movementSpeed.addTransientModifier(BROKEN_GUARD_SPEED_MODIFIER);
               }
               activeBrokenGuardSlowModifiers.add(uid);
            } else {
               if (existingModifier != null) {
                  movementSpeed.removeModifier(BROKEN_GUARD_SPEED_MODIFIER_ID);
               }
               activeBrokenGuardSlowModifiers.remove(uid);
            }
         } catch (Throwable var5) {
         }
      }
   }

   private enum PerfectParryTier {
      DIAMOND_AND_ABOVE,
      IRON,
      STONE_OR_GOLD,
      WOOD,
      UNKNOWN;
   }
}
