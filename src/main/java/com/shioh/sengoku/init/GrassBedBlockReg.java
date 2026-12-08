package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.BoundBambooBedBlockEntity;
import com.shioh.sengoku.block.GrassBedBlock;
import com.shioh.sengoku.block.GrassBedBlockEntity;
import com.shioh.sengoku.poi.GrassBedPointOfInterestTypes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class GrassBedBlockReg {
   public static final GrassBedBlock GRASS_BED = new GrassBedBlock(SoundType.GRASS, "grass");
   public static BlockEntityType<GrassBedBlockEntity> MORE_BED_VARIANT_BLOCK_ENTITY;
   public static BlockEntityType<BoundBambooBedBlockEntity> BOUND_BAMBOO_BED_BLOCK_ENTITY;
   public static final List<Block> more_beds = new ArrayList<>();
   public static final List<Block> more_grass_beds = new ArrayList<>();

   public static void registerBedBlocks() {
      registerGrassBedBlock(GRASS_BED);
      List<Block> planks_beds = more_beds;
      planks_beds.removeAll(more_grass_beds);
      MORE_BED_VARIANT_BLOCK_ENTITY = (BlockEntityType<GrassBedBlockEntity>)Registry.register(
         BuiltInRegistries.BLOCK_ENTITY_TYPE,
         sengokuFabric.asId("more_bed_variants"),
         new BlockEntityType<>(GrassBedBlockEntity::new, Set.copyOf(planks_beds))
      );
      BOUND_BAMBOO_BED_BLOCK_ENTITY = (BlockEntityType<BoundBambooBedBlockEntity>)Registry.register(
         BuiltInRegistries.BLOCK_ENTITY_TYPE,
         sengokuFabric.asId("more_grass_beds"),
         new BlockEntityType<>(BoundBambooBedBlockEntity::new, Set.copyOf(more_grass_beds))
      );
   }

   private static void registerBedBlock(GrassBedBlock bed) {
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId(bed.bedWoodType + "_bed"), bed);
      more_beds.add(bed);
      GrassBedPointOfInterestTypes.registerBedHeadAsPoiBlock(bed);
   }

   private static void registerGrassBedBlock(GrassBedBlock bed) {
      more_grass_beds.add(bed);
      registerBedBlock(bed);
   }
}
