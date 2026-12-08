package com.shioh.sengoku.util;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.registry.ModEntities;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;

public final class RaidSpawnSuppressionUtil {
   private static final Set<EntityType<?>> RAID_PARTICIPANT_TYPES = Set.of(
      EntityTypes.PILLAGER,
      EntityTypes.VINDICATOR,
      EntityTypes.EVOKER,
      EntityTypes.RAVAGER,
      EntityTypes.WITCH,
      EntityTypes.ILLUSIONER,
      ModEntities.BANDIT,
      ModEntities.RONIN
   );
   private static final double SUPPRESSION_RADIUS_SQR = 9216.0;

   private RaidSpawnSuppressionUtil() {
   }

   public static boolean allowedDuringRaid(LevelAccessor level, BlockPos pos, EntityType<?> type) {
      if (RAID_PARTICIPANT_TYPES.contains(type)) {
         return true;
      }

      if (level instanceof ServerLevelAccessor sla && sla.getLevel() instanceof ServerLevel serverLevel) {
         Raid raid = serverLevel.getRaidAt(pos);
         if (raid == null) {
            return true;
         } else if (!raid.isActive()) {
            sengokuFabric.LOGGER.debug("[sengoku] raidSuppression: raid at {} found but not active, allowing {}", pos, type);
            return true;
         } else {
            double distSqr = pos.distSqr(raid.getCenter());
            boolean suppressed = distSqr <= 9216.0;
            sengokuFabric.LOGGER
               .debug(
                  "[sengoku] raidSuppression: type={} pos={} raidCenter={} distSqr={} threshold={} suppressed={}",
                  new Object[]{type, pos, raid.getCenter(), distSqr, 9216.0, suppressed}
               );
            return !suppressed;
         }
      } else {
         sengokuFabric.LOGGER.debug("[sengoku] raidSuppression: not a ServerLevel, allowing {}", type);
         return true;
      }
   }
}
