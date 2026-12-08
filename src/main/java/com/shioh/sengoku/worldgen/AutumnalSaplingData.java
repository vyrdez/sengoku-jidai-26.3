package com.shioh.sengoku.worldgen;

import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class AutumnalSaplingData {
   public static final Map<Block, Identifier> AUTUMNAL_OVERRIDES = Map.of(
      Blocks.OAK_SAPLING,
      Identifier.parse("sengoku:autumnal_oak"),
      Blocks.BIRCH_SAPLING,
      Identifier.parse("sengoku:autumnal_birch"),
      Blocks.SPRUCE_SAPLING,
      Identifier.parse("sengoku:autumnal_spruce"),
      Blocks.ACACIA_SAPLING,
      Identifier.parse("sengoku:autumnal_keyaki"),
      Blocks.JUNGLE_SAPLING,
      Identifier.parse("sengoku:autumnal_kiso"),
      Blocks.DARK_OAK_SAPLING,
      Identifier.parse("sengoku:autumnal_dark_cedar")
   );
   public static final Map<Block, Identifier> AUTUMNAL_MEGA_OVERRIDES = Map.of(
      Blocks.JUNGLE_SAPLING,
      Identifier.parse("sengoku:autumnal_mega_kiso"),
      Blocks.SPRUCE_SAPLING,
      Identifier.parse("sengoku:autumnal_mega_pine"),
      Blocks.DARK_OAK_SAPLING,
      Identifier.parse("sengoku:autumnal_mega_dark_cedar")
   );
   public static final Map<Block, Identifier> GLOBAL_OVERRIDES = Map.of(Blocks.DARK_OAK_SAPLING, Identifier.parse("sengoku:dark_cedar"));

   private AutumnalSaplingData() {
   }
}
