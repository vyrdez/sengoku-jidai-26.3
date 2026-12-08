package com.shioh.sengoku.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class TerrainFillingWithWaterPoolElement extends SinglePoolElement {
   private final Optional<LiquidSettings> liquidSettings;
   public static final MapCodec<TerrainFillingWithWaterPoolElement> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            templateCodec(),
            processorsCodec(),
            projectionCodec(),
            LiquidSettings.CODEC.optionalFieldOf("liquid_settings").forGetter(element -> element.liquidSettings)
         )
         .apply(instance, TerrainFillingWithWaterPoolElement::new)
   );

   protected TerrainFillingWithWaterPoolElement(
      Either<Identifier, StructureTemplate> template,
      Holder<StructureProcessorList> processors,
      Projection projection,
      Optional<LiquidSettings> liquidSettings
   ) {
      super(template, processors, projection, liquidSettings);
      this.liquidSettings = liquidSettings;
   }

   public boolean place(
      StructureTemplateManager templateManager,
      WorldGenLevel level,
      StructureManager structureManager,
      ChunkGenerator chunkGenerator,
      BlockPos pos,
      BlockPos pivot,
      Rotation rotation,
      BoundingBox boundingBox,
      RandomSource random,
      LiquidSettings liquidSettings,
      boolean keepJigsaws
   ) {
      StructureTemplate template = (StructureTemplate)this.template.map(templateManager::getOrCreate, t -> t);
      if (template == null) {
         return false;
      }

      StructurePlaceSettings settings = this.getSettings(rotation, boundingBox, liquidSettings, keepJigsaws);
      Vec3i size = template.getSize(rotation);
      BlockPos adjustedPos = pos;
      BoundingBox structureBox = template.getBoundingBox(settings, adjustedPos);
      TerrainFillingWithWaterProjection.fillTerrainBeforePlacement(level, template, settings, adjustedPos, structureBox, boundingBox, random);
      return super.place(templateManager, level, structureManager, chunkGenerator, pos, pivot, rotation, boundingBox, random, liquidSettings, keepJigsaws);
   }

   public StructurePoolElementType<?> getType() {
      return ModStructurePoolElements.TERRAIN_FILLING_WITH_WATER;
   }

   public String toString() {
      return "TerrainFillingWithWaterPoolElement[" + this.template + "]";
   }
}
