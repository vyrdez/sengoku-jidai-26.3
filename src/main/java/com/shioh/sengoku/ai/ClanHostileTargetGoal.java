package com.shioh.sengoku.ai;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class ClanHostileTargetGoal extends TargetGoal {
   private final Mob mob;
   private final String clanName;
   private final Identifier achievementId;
   private final TagKey<Structure> structureTag;
   private Player candidate;

   public ClanHostileTargetGoal(Mob mob, String clanName) {
      super(mob, false, true);
      this.mob = mob;
      this.clanName = clanName;
      this.achievementId = Identifier.fromNamespaceAndPath("shioh", "main/kill_" + clanName + "_sohei");
      this.structureTag = TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("minecraft", "samurai_will_guard"));
   }

   public boolean canUse() {
      LivingEntity current = this.mob.getTarget();
      if (current != null && current.isAlive()) {
         return false;
      }

      double followRange = this.mob.getAttributeValue(Attributes.FOLLOW_RANGE);
      if (Double.isNaN(followRange) || followRange <= 0.0) {
         followRange = 24.0;
      }

      double searchRange = Math.min(48.0, followRange + 8.0);
      TargetingConditions conditions = TargetingConditions.forCombat().range(searchRange).selector((entity, serverLevel) -> {
         if (entity instanceof Player p) {
            if (p.isCreative() || p.isSpectator()) {
               return false;
            } else {
               return !this.playerHasKilledClan(p) && !this.playerInClanGuardStructure(p) ? false : this.mob.getSensing().hasLineOfSight(p);
            }
         } else {
            return false;
         }
      });
      if (this.mob.level() instanceof ServerLevel serverLevel) {
         this.candidate = serverLevel.getNearestPlayer(conditions, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
      } else {
         this.candidate = null;
      }
      return this.candidate != null;
   }

   public void start() {
      if (this.candidate != null) {
         this.mob.setTarget(this.candidate);
      }

      super.start();
   }

   public boolean canContinueToUse() {
      LivingEntity target = this.mob.getTarget();
      if (target == null || !target.isAlive()) {
         return false;
      } else if (!(target instanceof Player player)) {
         return false;
      } else {
         if (player.isCreative() || player.isSpectator()) {
            return false;
         }

         if (!this.playerHasKilledClan(player) && !this.playerInClanGuardStructure(player)) {
            return false;
         }

         double followRange = this.mob.getAttributeValue(Attributes.FOLLOW_RANGE);
         if (Double.isNaN(followRange) || followRange <= 0.0) {
            followRange = 24.0;
         }

         return !(this.mob.distanceToSqr(player) > (followRange + 12.0) * (followRange + 12.0));
      }
   }

   private boolean playerHasKilledClan(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         try {
            MinecraftServer server = serverPlayer.level().getServer();
            if (server == null) {
               return false;
            }

            ServerAdvancementManager advancementRegistry = server.getAdvancements();

            for (AdvancementHolder holder : advancementRegistry.getAllAdvancements()) {
               if (holder.id().equals(this.achievementId)) {
                  return serverPlayer.getAdvancements().getOrStartProgress(holder).isDone();
               }
            }
         } catch (Exception var7) {
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean playerInClanGuardStructure(Player player) {
      if (this.mob.level() instanceof ServerLevel serverLevel) {
         try {
            Registry<Structure> structureRegistry = serverLevel.registryAccess().lookupOrThrow(Registries.STRUCTURE);
            StructureManager structureManager = serverLevel.structureManager();

            for (Holder<Structure> holder : structureRegistry.getTagOrEmpty(this.structureTag)) {
               Structure structure = (Structure)holder.value();
               StructureStart start = structureManager.getStructureAt(player.blockPosition(), structure);
               if (start != null && start.isValid() && start.getBoundingBox().isInside(player.blockPosition())) {
                  return true;
               }
            }

            return false;
         } catch (Throwable e) {
            return false;
         }
      } else {
         return false;
      }
   }
}
