package com.shioh.sengoku.registry;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.CoarseFarmlandBlock;
import com.shioh.sengoku.block.PaperLanternBlock;
import com.shioh.sengoku.block.ShideBlock;
import com.shioh.sengoku.block.ShojiDoorBlock;
import com.shioh.sengoku.block.ShojiDoubleDoorBlock;
import com.shioh.sengoku.block.ShojiFrameBlock;
import com.shioh.sengoku.block.ShojiFrameVariantBlock;
import com.shioh.sengoku.block.ShojiTrapdoorBlock;
import com.shioh.sengoku.block.ShojiTripleDoorBlock;
import com.shioh.sengoku.block.StoneLanternBlock;
import com.shioh.sengoku.block.TatamiBlock;
import com.shioh.sengoku.block.TatamiMatBlock;
import com.shioh.sengoku.block.VoidAirBlock;
import com.shioh.sengoku.worldgen.GinkgoTreeGrower;
import com.shioh.sengoku.worldgen.MapleTreeGrower;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;

public class SengokuBlocks {
   public static final Map<String, Block> SHOJI_DOORS = new HashMap<>();
   public static final Map<String, Block> SHOJI_PANELS = new HashMap<>();
   public static final Map<String, Block> SHOJI_FRAMES = new HashMap<>();
   public static final Map<String, Block> TATAMI_BLOCKS = new HashMap<>();
   public static final Map<String, Block> TATAMI_MATS = new HashMap<>();
   public static final Map<String, Block> SHIRASU_WALLS = new HashMap<>();
   public static final Map<String, Block> SHIRASU_YELLOWS = new HashMap<>();
   public static final Map<String, Block> SHIKKUI_BLOCKS = new HashMap<>();
   public static final Map<String, Block> LACQUERED_LOGS = new HashMap<>();
   public static final Map<String, Block> LACQUERED_WOODS = new HashMap<>();
   public static Block AUTUMNAL_BIRCH_LEAVES;
   public static Block AUTUMNAL_OAK_LEAVES;
   public static Block AUTUMNAL_BLACK_PINE_LEAVES;
   public static Block AUTUMNAL_DARK_CEDAR_LEAVES;
   public static Block AUTUMNAL_KEYAKI_LEAVES;
   public static Block AUTUMNAL_KISO_LEAVES;
   public static Block AUTUMNAL_MANGROVE_LEAVES;
   public static Block BLOODGOOD_LEAVES;
   public static Block WEEPING_WILLOW_LEAVES;
   public static Block WEEPING_BLOSSOM_LEAVES;
   public static Block GINKGO_LEAVES;
   public static Block MAPLE_LEAVES;
   public static Block WEEPING_WILLOW_VINES;
   public static Block MANGROVE_VINES;
   public static Block SAKURA_VINES;
   public static Block GINKGO_SAPLING;
   public static Block MAPLE_SAPLING;
   public static Block POTTED_GINKGO_SAPLING;
   public static Block POTTED_MAPLE_SAPLING;
   public static Block PALE_REEDS_BLOCK;
   public static Block DARK_REEDS_BLOCK;
   public static Block COARSE_FARMLAND;
   public static Block PAPER_LANTERN;
   public static Block SOUL_PAPER_LANTERN;
   public static Block STONE_LANTERN;
   public static Block SOUL_STONE_LANTERN;
   public static Block COBBLESTONE_LANTERN;
   public static Block MOSSY_COBBLESTONE_LANTERN;
   public static Block COBBLED_DEEPSLATE_LANTERN;
   public static Block ANDESITE_LANTERN;
   public static Block DIORITE_LANTERN;
   public static Block TUFF_LANTERN;
   public static Block STONE_BRICK_LANTERN;
   public static Block MOSSY_STONE_BRICK_LANTERN;
   public static Block LIMESTONE_COAL_ORE;
   public static Block LIMESTONE_IRON_ORE;
   public static Block LIMESTONE_COPPER_ORE;
   public static Block LIMESTONE_GOLD_ORE;
   public static Block LIMESTONE_DIAMOND_ORE;
   public static Block LIMESTONE_JADE_ORE;
   public static Block LIMESTONE_LAPIS_ORE;
   public static Block LIMESTONE_REDSTONE_ORE;
   public static Block SHIDE;
   public static Block STRAW_ORNAMENT;
   public static Block VOID_AIR;

   public static void init() {
      registerShojiTrapdoorSet("oak", BlockSetType.OAK, Blocks.OAK_TRAPDOOR);
      registerShojiFrameSet("oak", BlockSetType.OAK, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("oak", BlockSetType.OAK, Blocks.GLASS_PANE);
      registerShojiSet("oak", BlockSetType.OAK, Blocks.OAK_DOOR);
      registerShojiDoubleSet("oak", BlockSetType.OAK, Blocks.OAK_DOOR);
      registerShojiTripleSet("oak", BlockSetType.OAK, Blocks.OAK_DOOR);
      registerShojiTrapdoorSet("birch", BlockSetType.BIRCH, Blocks.BIRCH_TRAPDOOR);
      registerShojiFrameSet("birch", BlockSetType.BIRCH, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("birch", BlockSetType.BIRCH, Blocks.GLASS_PANE);
      registerShojiSet("birch", BlockSetType.BIRCH, Blocks.BIRCH_DOOR);
      registerShojiDoubleSet("birch", BlockSetType.BIRCH, Blocks.BIRCH_DOOR);
      registerShojiTripleSet("birch", BlockSetType.BIRCH, Blocks.BIRCH_DOOR);
      registerShojiTrapdoorSet("black_pine", BlockSetType.SPRUCE, Blocks.SPRUCE_TRAPDOOR);
      registerShojiFrameSet("black_pine", BlockSetType.SPRUCE, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("black_pine", BlockSetType.SPRUCE, Blocks.GLASS_PANE);
      registerShojiSet("black_pine", BlockSetType.SPRUCE, Blocks.SPRUCE_DOOR);
      registerShojiDoubleSet("black_pine", BlockSetType.SPRUCE, Blocks.SPRUCE_DOOR);
      registerShojiTripleSet("black_pine", BlockSetType.SPRUCE, Blocks.SPRUCE_DOOR);
      registerShojiTrapdoorSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.DARK_OAK_TRAPDOOR);
      registerShojiFrameSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.GLASS_PANE);
      registerShojiSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.DARK_OAK_DOOR);
      registerShojiDoubleSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.DARK_OAK_DOOR);
      registerShojiTripleSet("dark_cedar", BlockSetType.DARK_OAK, Blocks.DARK_OAK_DOOR);
      registerShojiTrapdoorSet("keyaki", BlockSetType.ACACIA, Blocks.ACACIA_TRAPDOOR);
      registerShojiFrameSet("keyaki", BlockSetType.ACACIA, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("keyaki", BlockSetType.ACACIA, Blocks.GLASS_PANE);
      registerShojiSet("keyaki", BlockSetType.ACACIA, Blocks.ACACIA_DOOR);
      registerShojiDoubleSet("keyaki", BlockSetType.ACACIA, Blocks.ACACIA_DOOR);
      registerShojiTripleSet("keyaki", BlockSetType.ACACIA, Blocks.ACACIA_DOOR);
      registerShojiTrapdoorSet("kiso", BlockSetType.JUNGLE, Blocks.JUNGLE_TRAPDOOR);
      registerShojiFrameSet("kiso", BlockSetType.JUNGLE, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("kiso", BlockSetType.JUNGLE, Blocks.GLASS_PANE);
      registerShojiSet("kiso", BlockSetType.JUNGLE, Blocks.JUNGLE_DOOR);
      registerShojiDoubleSet("kiso", BlockSetType.JUNGLE, Blocks.JUNGLE_DOOR);
      registerShojiTripleSet("kiso", BlockSetType.JUNGLE, Blocks.JUNGLE_DOOR);
      registerShojiTrapdoorSet("mangrove", BlockSetType.MANGROVE, Blocks.MANGROVE_TRAPDOOR);
      registerShojiFrameSet("mangrove", BlockSetType.MANGROVE, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("mangrove", BlockSetType.MANGROVE, Blocks.GLASS_PANE);
      registerShojiSet("mangrove", BlockSetType.MANGROVE, Blocks.MANGROVE_DOOR);
      registerShojiDoubleSet("mangrove", BlockSetType.MANGROVE, Blocks.MANGROVE_DOOR);
      registerShojiTripleSet("mangrove", BlockSetType.MANGROVE, Blocks.MANGROVE_DOOR);
      registerShojiTrapdoorSet("bamboo", BlockSetType.BAMBOO, Blocks.BAMBOO_TRAPDOOR);
      registerShojiFrameSet("bamboo", BlockSetType.BAMBOO, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("bamboo", BlockSetType.BAMBOO, Blocks.GLASS_PANE);
      registerShojiSet("bamboo", BlockSetType.BAMBOO, Blocks.BAMBOO_DOOR);
      registerShojiDoubleSet("bamboo", BlockSetType.BAMBOO, Blocks.BAMBOO_DOOR);
      registerShojiTripleSet("bamboo", BlockSetType.BAMBOO, Blocks.BAMBOO_DOOR);
      registerShojiTrapdoorSet("sakura", BlockSetType.CHERRY, Blocks.CHERRY_TRAPDOOR);
      registerShojiFrameSet("sakura", BlockSetType.CHERRY, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("sakura", BlockSetType.CHERRY, Blocks.GLASS_PANE);
      registerShojiSet("sakura", BlockSetType.CHERRY, Blocks.CHERRY_DOOR);
      registerShojiDoubleSet("sakura", BlockSetType.CHERRY, Blocks.CHERRY_DOOR);
      registerShojiTripleSet("sakura", BlockSetType.CHERRY, Blocks.CHERRY_DOOR);
      registerShojiTrapdoorSet("bloodgood", BlockSetType.CRIMSON, Blocks.CRIMSON_TRAPDOOR);
      registerShojiFrameSet("bloodgood", BlockSetType.CRIMSON, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("bloodgood", BlockSetType.CRIMSON, Blocks.GLASS_PANE);
      registerShojiSet("bloodgood", BlockSetType.CRIMSON, Blocks.CRIMSON_DOOR);
      registerShojiDoubleSet("bloodgood", BlockSetType.CRIMSON, Blocks.CRIMSON_DOOR);
      registerShojiTripleSet("bloodgood", BlockSetType.CRIMSON, Blocks.CRIMSON_DOOR);
      registerShojiTrapdoorSet("weeping_willow", BlockSetType.WARPED, Blocks.WARPED_TRAPDOOR);
      registerShojiFrameSet("weeping_willow", BlockSetType.WARPED, Blocks.GLASS_PANE);
      registerCoveredShojiFrameSet("weeping_willow", BlockSetType.WARPED, Blocks.GLASS_PANE);
      registerShojiSet("weeping_willow", BlockSetType.WARPED, Blocks.WARPED_DOOR);
      registerShojiDoubleSet("weeping_willow", BlockSetType.WARPED, Blocks.WARPED_DOOR);
      registerShojiTripleSet("weeping_willow", BlockSetType.WARPED, Blocks.WARPED_DOOR);
      registerLacqueredSet("oak", Blocks.OAK_LOG, Blocks.OAK_WOOD);
      registerLacqueredSet("birch", Blocks.BIRCH_LOG, Blocks.BIRCH_WOOD);
      registerLacqueredSet("black_pine", Blocks.SPRUCE_LOG, Blocks.SPRUCE_WOOD);
      registerLacqueredSet("dark_cedar", Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_WOOD);
      registerLacqueredSet("keyaki", Blocks.ACACIA_LOG, Blocks.ACACIA_WOOD);
      registerLacqueredSet("kiso", Blocks.JUNGLE_LOG, Blocks.JUNGLE_WOOD);
      registerLacqueredSet("mangrove", Blocks.MANGROVE_LOG, Blocks.MANGROVE_WOOD);
      registerLacqueredSet("bamboo", Blocks.BAMBOO_BLOCK, Blocks.BAMBOO_BLOCK);
      registerLacqueredSet("sakura", Blocks.CHERRY_LOG, Blocks.CHERRY_WOOD);
      registerLacqueredSet("bloodgood", Blocks.CRIMSON_STEM, Blocks.CRIMSON_HYPHAE);
      registerLacqueredSet("weeping_willow", Blocks.WARPED_STEM, Blocks.WARPED_HYPHAE);
      registerShirasuSet("oak");
      registerShirasuSet("birch");
      registerShirasuSet("black_pine");
      registerShirasuSet("dark_cedar");
      registerShirasuSet("keyaki");
      registerShirasuSet("kiso");
      registerShirasuSet("mangrove");
      registerShirasuSet("bamboo");
      registerShirasuSet("sakura");
      registerShirasuSet("bloodgood");
      registerShirasuSet("weeping_willow");
      registerShirasuYellowSet("oak");
      registerShirasuYellowSet("black_pine");
      registerShirasuYellowSet("dark_cedar");
      registerShirasuYellowSet("kiso");
      registerShirasuYellowSet("bamboo");
      registerShirasuYellowSet("mangrove");
      registerShikkuiSet("oak");
      registerShikkuiSet("birch");
      registerShikkuiSet("black_pine");
      registerShikkuiSet("keyaki");
      registerShikkuiSet("kiso");
      registerShikkuiSet("mangrove");
      registerShikkuiSet("bamboo");
      registerShikkuiSet("sakura");
      registerShikkuiSet("bloodgood");
      registerShikkuiSet("weeping_willow");
      registerTatamiSet("oak");
      registerTatamiSet("birch");
      registerTatamiSet("black_pine");
      registerTatamiSet("dark_cedar");
      registerTatamiSet("keyaki");
      registerTatamiSet("kiso");
      registerTatamiSet("mangrove");
      registerTatamiSet("bamboo");
      registerTatamiSet("sakura");
      registerTatamiSet("bloodgood");
      registerTatamiSet("weeping_willow");
      registerTatamiMatSet("oak");
      registerTatamiMatSet("birch");
      registerTatamiMatSet("black_pine");
      registerTatamiMatSet("dark_cedar");
      registerTatamiMatSet("keyaki");
      registerTatamiMatSet("kiso");
      registerTatamiMatSet("mangrove");
      registerTatamiMatSet("bamboo");
      registerTatamiMatSet("sakura");
      registerTatamiMatSet("bloodgood");
      registerTatamiMatSet("weeping_willow");
      BLOODGOOD_LEAVES = register(
         "bloodgood_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("bloodgood_leaves")).mapColor(MapColor.CRIMSON_NYLIUM))
      );
      WEEPING_WILLOW_LEAVES = register(
         "weeping_willow_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("weeping_willow_leaves")).mapColor(MapColor.WARPED_WART_BLOCK))
      );
      WEEPING_BLOSSOM_LEAVES = register(
         "weeping_blossom_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("weeping_blossom_leaves")).mapColor(MapColor.WARPED_WART_BLOCK))
      );
      AUTUMNAL_OAK_LEAVES = register(
         "autumnal_oak_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("autumnal_oak_leaves")).mapColor(MapColor.TERRACOTTA_ORANGE))
      );
      AUTUMNAL_BLACK_PINE_LEAVES = register(
         "autumnal_black_pine_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("autumnal_black_pine_leaves")).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY))
      );
      AUTUMNAL_DARK_CEDAR_LEAVES = register(
         "autumnal_dark_cedar_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("autumnal_dark_cedar_leaves")).mapColor(MapColor.COLOR_ORANGE))
      );
      AUTUMNAL_KEYAKI_LEAVES = register(
         "autumnal_keyaki_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("autumnal_keyaki_leaves")).mapColor(MapColor.TERRACOTTA_ORANGE))
      );
      AUTUMNAL_KISO_LEAVES = register(
         "autumnal_kiso_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("autumnal_kiso_leaves")).mapColor(MapColor.TERRACOTTA_RED))
      );
      AUTUMNAL_MANGROVE_LEAVES = register(
         "autumnal_mangrove_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("autumnal_mangrove_leaves")).mapColor(MapColor.TERRACOTTA_ORANGE))
      );
      GINKGO_LEAVES = register(
         "ginkgo_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("ginkgo_leaves")).mapColor(MapColor.GOLD))
      );
      AUTUMNAL_BIRCH_LEAVES = register(
         "autumnal_birch_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("autumnal_birch_leaves")).mapColor(MapColor.TERRACOTTA_YELLOW))
      );
      MAPLE_LEAVES = register(
         "maple_leaves", new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(blockKey("maple_leaves")).mapColor(MapColor.COLOR_RED))
      );
      WEEPING_WILLOW_VINES = register("weeping_willow_vines", new VineBlock(Properties.ofFullCopy(Blocks.VINE).setId(blockKey("weeping_willow_vines"))));
      MANGROVE_VINES = register("mangrove_vines", new VineBlock(Properties.ofFullCopy(Blocks.VINE).setId(blockKey("mangrove_vines"))));
      SAKURA_VINES = register("sakura_vines", new VineBlock(Properties.ofFullCopy(Blocks.VINE).setId(blockKey("sakura_vines"))));
      GINKGO_SAPLING = register("ginkgo_sapling", new SaplingBlock(GinkgoTreeGrower.GINKGO, Properties.ofFullCopy(Blocks.OAK_SAPLING).setId(blockKey("ginkgo_sapling"))));
      MAPLE_SAPLING = register("maple_sapling", new SaplingBlock(MapleTreeGrower.MAPLE, Properties.ofFullCopy(Blocks.OAK_SAPLING).setId(blockKey("maple_sapling"))));
      POTTED_GINKGO_SAPLING = registerBlockOnly("potted_ginkgo_sapling", new FlowerPotBlock(GINKGO_SAPLING, Properties.ofFullCopy(Blocks.FLOWER_POT).setId(blockKey("potted_ginkgo_sapling"))));
      POTTED_MAPLE_SAPLING = registerBlockOnly("potted_maple_sapling", new FlowerPotBlock(MAPLE_SAPLING, Properties.ofFullCopy(Blocks.FLOWER_POT).setId(blockKey("potted_maple_sapling"))));
      PALE_REEDS_BLOCK = register("pale_reeds_block", new Block(Properties.ofFullCopy(Blocks.HAY_BLOCK).setId(blockKey("pale_reeds_block")).mapColor(MapColor.STONE)));
      DARK_REEDS_BLOCK = register("dark_reeds_block", new Block(Properties.ofFullCopy(Blocks.HAY_BLOCK).setId(blockKey("dark_reeds_block")).mapColor(MapColor.PODZOL)));
      COARSE_FARMLAND = register("coarse_farmland", new CoarseFarmlandBlock(Properties.ofFullCopy(Blocks.COARSE_DIRT).setId(blockKey("coarse_farmland"))));
      SoundEvent paintPlace = SoundEvents.PAINTING_PLACE;
      SoundEvent paintBreak = SoundEvents.PAINTING_BREAK;
      SoundType paperSound = new SoundType(1.0F, 1.0F, paintBreak, SoundEvents.WOOL_STEP, paintPlace, SoundEvents.WOOL_HIT, SoundEvents.WOOL_FALL);
      PAPER_LANTERN = register("paper_lantern", new PaperLanternBlock(Properties.ofFullCopy(Blocks.LANTERN).setId(blockKey("paper_lantern")).strength(0.2F).sound(paperSound)));
      SOUL_PAPER_LANTERN = register("soul_paper_lantern", new PaperLanternBlock(Properties.ofFullCopy(Blocks.SOUL_LANTERN).setId(blockKey("soul_paper_lantern")).strength(0.2F).sound(paperSound)));
      STONE_LANTERN = register(
         "stone_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.STONE)
               .setId(blockKey("stone_lantern"))
               .strength(1.5F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0)
               .sound(SoundType.STONE)
         )
      );
      SOUL_STONE_LANTERN = register(
         "soul_stone_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.STONE)
               .setId(blockKey("soul_stone_lantern"))
               .strength(1.5F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 10 : 0)
               .sound(SoundType.STONE)
         )
      );
      COBBLESTONE_LANTERN = register(
         "cobblestone_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.COBBLESTONE)
               .setId(blockKey("cobblestone_lantern"))
               .strength(1.5F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0)
               .sound(SoundType.STONE)
         )
      );
      MOSSY_COBBLESTONE_LANTERN = register(
         "mossy_cobblestone_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.MOSSY_COBBLESTONE)
               .setId(blockKey("mossy_cobblestone_lantern"))
               .strength(1.5F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0)
               .sound(SoundType.STONE)
         )
      );
      LIMESTONE_COAL_ORE = register(
         "limestone_coal_ore", new DropExperienceBlock(UniformInt.of(0, 2), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).setId(blockKey("limestone_coal_ore")).requiresCorrectToolForDrops())
      );
      LIMESTONE_IRON_ORE = register(
         "limestone_iron_ore", new DropExperienceBlock(UniformInt.of(0, 0), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).setId(blockKey("limestone_iron_ore")).requiresCorrectToolForDrops())
      );
      LIMESTONE_COPPER_ORE = register(
         "limestone_copper_ore", new DropExperienceBlock(UniformInt.of(0, 2), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).setId(blockKey("limestone_copper_ore")).requiresCorrectToolForDrops())
      );
      LIMESTONE_GOLD_ORE = register(
         "limestone_gold_ore", new DropExperienceBlock(UniformInt.of(0, 0), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).setId(blockKey("limestone_gold_ore")).requiresCorrectToolForDrops())
      );
      LIMESTONE_DIAMOND_ORE = register(
         "limestone_diamond_ore",
         new DropExperienceBlock(UniformInt.of(3, 7), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).setId(blockKey("limestone_diamond_ore")).requiresCorrectToolForDrops())
      );
      LIMESTONE_JADE_ORE = register(
         "limestone_jade_ore", new DropExperienceBlock(UniformInt.of(3, 7), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).setId(blockKey("limestone_jade_ore")).requiresCorrectToolForDrops())
      );
      LIMESTONE_LAPIS_ORE = register(
         "limestone_lapis_ore", new DropExperienceBlock(UniformInt.of(2, 5), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).setId(blockKey("limestone_lapis_ore")).requiresCorrectToolForDrops())
      );
      LIMESTONE_REDSTONE_ORE = register(
         "limestone_redstone_ore",
         new DropExperienceBlock(UniformInt.of(1, 5), Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE).setId(blockKey("limestone_redstone_ore")).requiresCorrectToolForDrops())
      );
      COBBLED_DEEPSLATE_LANTERN = register(
         "cobbled_deepslate_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.COBBLED_DEEPSLATE)
               .setId(blockKey("cobbled_deepslate_lantern"))
               .strength(3.0F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0)
               .sound(SoundType.DEEPSLATE)
         )
      );
      STONE_BRICK_LANTERN = register(
         "stone_brick_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.STONE_BRICKS)
               .setId(blockKey("stone_brick_lantern"))
               .strength(2.0F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0)
               .sound(SoundType.STONE)
         )
      );
      MOSSY_STONE_BRICK_LANTERN = register(
         "mossy_stone_brick_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.MOSSY_STONE_BRICKS)
               .setId(blockKey("mossy_stone_brick_lantern"))
               .strength(2.0F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0)
               .sound(SoundType.STONE)
         )
      );
      ANDESITE_LANTERN = register(
         "andesite_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.ANDESITE)
               .setId(blockKey("andesite_lantern"))
               .strength(1.5F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0)
               .sound(SoundType.STONE)
         )
      );
      DIORITE_LANTERN = register(
         "diorite_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.DIORITE)
               .setId(blockKey("diorite_lantern"))
               .strength(1.5F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0)
               .sound(SoundType.STONE)
         )
      );
      TUFF_LANTERN = register(
         "tuff_lantern",
         new StoneLanternBlock(
            Properties.ofFullCopy(Blocks.TUFF)
               .setId(blockKey("tuff_lantern"))
               .strength(1.5F, 6.0F)
               .requiresCorrectToolForDrops()
               .noOcclusion()
               .lightLevel(state -> state.getValue(StoneLanternBlock.LIT) ? 15 : 0)
               .sound(SoundType.STONE)
         )
      );
      SHIDE = registerBlockOnly("shide", new ShideBlock(Properties.ofFullCopy(Blocks.BANNER.white()).setId(blockKey("shide")).strength(0.1F).noCollision().sound(paperSound)));
      STRAW_ORNAMENT = registerBlockOnly(
         "straw_ornament", new ShideBlock(Properties.ofFullCopy(Blocks.HAY_BLOCK).setId(blockKey("straw_ornament")).strength(0.1F).noCollision().sound(paperSound))
      );
      VOID_AIR = registerBlockOnly("void_air", new VoidAirBlock(Properties.of().setId(blockKey("void_air")).noCollision().noLootTable().air()));
      Constants.LOG
         .info(
            "Registered "
               + SHOJI_DOORS.size()
               + " Shoji doors, "
               + SHOJI_PANELS.size()
               + " Shoji panels, "
               + SHOJI_FRAMES.size()
               + " Shoji frames, "
               + TATAMI_BLOCKS.size()
               + " Tatami blocks, "
               + TATAMI_MATS.size()
               + " Tatami mats, "
               + SHIRASU_WALLS.size()
               + " White Shirasu-kabe blocks, "
               + SHIRASU_YELLOWS.size()
               + " Yellow Shirasu-kabe blocks, "
               + SHIKKUI_BLOCKS.size()
               + " Shikkui blocks, "
               + LACQUERED_LOGS.size()
               + " Lacquered logs, "
               + LACQUERED_WOODS.size()
               + " Lacquered woods, plus custom leaves, reeds, and furniture!"
         );
   }

   private static void registerShojiDoubleSet(String woodName, BlockSetType setType, Block baseDoor) {
      String name = woodName + "_double_shoji_door";
      Block block = new ShojiDoubleDoorBlock(setType, Properties.ofFullCopy(baseDoor).setId(blockKey(name)));
      register(name, block);
      SHOJI_DOORS.put(name, block);
      String checkName = woodName + "_checkered_double_shoji_door";
      Block checkBlock = new ShojiDoubleDoorBlock(setType, Properties.ofFullCopy(baseDoor).setId(blockKey(checkName)));
      register(checkName, checkBlock);
      SHOJI_DOORS.put(checkName, checkBlock);
      String palyName = woodName + "_paly_double_shoji_door";
      Block palyBlock = new ShojiDoubleDoorBlock(setType, Properties.ofFullCopy(baseDoor).setId(blockKey(palyName)));
      register(palyName, palyBlock);
      SHOJI_DOORS.put(palyName, palyBlock);
   }

   private static void registerShojiTripleSet(String woodName, BlockSetType setType, Block baseDoor) {
      registerShojiTriple(woodName + "_triple_shoji_door", setType, baseDoor);
      registerShojiTriple(woodName + "_checkered_triple_shoji_door", setType, baseDoor);
      registerShojiTriple(woodName + "_paly_triple_shoji_door", setType, baseDoor);
   }

   private static void registerShojiTriple(String name, BlockSetType setType, Block baseDoor) {
      Block block = new ShojiTripleDoorBlock(setType, Properties.ofFullCopy(baseDoor).setId(blockKey(name)));
      register(name, block);
      SHOJI_DOORS.put(name, block);
   }

   private static void registerShojiSet(String woodName, BlockSetType setType, Block baseDoor) {
      registerShoji(woodName + "_shoji_door", setType, baseDoor);
      registerShoji(woodName + "_checkered_shoji_door", setType, baseDoor);
      registerShoji(woodName + "_paly_shoji_door", setType, baseDoor);
   }

   private static void registerShoji(String name, BlockSetType setType, Block baseDoor) {
      Block block = new ShojiDoorBlock(setType, Properties.ofFullCopy(baseDoor).setId(blockKey(name)));
      register(name, block);
      SHOJI_DOORS.put(name, block);
   }

   private static void registerShojiTrapdoorSet(String woodName, BlockSetType setType, Block baseTrapdoor) {
      registerShojiTrapdoor(woodName + "_shoji_panel", setType, baseTrapdoor);
      registerShojiTrapdoor(woodName + "_checkered_shoji_panel", setType, baseTrapdoor);
      registerShojiTrapdoor(woodName + "_paly_shoji_panel", setType, baseTrapdoor);
   }

   private static void registerShojiTrapdoor(String name, BlockSetType setType, Block baseTrapdoor) {
      Block block = new ShojiTrapdoorBlock(setType, Properties.ofFullCopy(baseTrapdoor).setId(blockKey(name)).noOcclusion());
      register(name, block);
      SHOJI_PANELS.put(name, block);
   }

   private static void registerShojiFrameSet(String woodName, BlockSetType setType, Block basePane) {
      registerShojiFrame(woodName + "_shoji_frame", setType, basePane);
      registerShojiFrame(woodName + "_checkered_shoji_frame", setType, basePane);
      registerShojiFrame(woodName + "_paly_shoji_frame", setType, basePane);
   }

   private static void registerShojiFrame(String name, BlockSetType setType, Block basePane) {
      Block block = new ShojiFrameVariantBlock(Properties.ofFullCopy(basePane).setId(blockKey(name)).noOcclusion(), shouldPlaceAsMaxDamaged(name));
      register(name, block);
      SHOJI_FRAMES.put(name, block);
   }

   private static boolean shouldPlaceAsMaxDamaged(String frameName) {
      return switch (frameName) {
         case "bamboo_shoji_frame", "bamboo_checkered_shoji_frame", "bamboo_paly_shoji_frame", "mangrove_checkered_shoji_frame", "mangrove_paly_shoji_frame", "dark_cedar_paly_shoji_frame", "kiso_paly_shoji_frame", "oak_paly_shoji_frame", "weeping_willow_shoji_frame", "weeping_willow_paly_shoji_frame", "black_pine_checkered_shoji_frame", "bloodgood_checkered_shoji_frame", "keyaki_checkered_shoji_frame" -> true;
         default -> false;
      };
   }

   private static void registerCoveredShojiFrameSet(String woodName, BlockSetType setType, Block basePane) {
      registerCoveredShojiFrame(woodName + "_covered_shoji_frame", setType, basePane);
   }

   private static void registerCoveredShojiFrame(String name, BlockSetType setType, Block basePane) {
      Block block = new ShojiFrameBlock(Properties.ofFullCopy(basePane).setId(blockKey(name)).noOcclusion().strength(0.2F));
      register(name, block);
      SHOJI_FRAMES.put(name, block);
   }

   private static void registerTatamiSet(String woodName) {
      String name = woodName + "_tatami_block";
      Block block = new TatamiBlock(Properties.ofFullCopy(Blocks.OAK_PLANKS).setId(blockKey(name)));
      register(name, block);
      TATAMI_BLOCKS.put(name, block);
   }

   private static void registerTatamiMatSet(String woodName) {
      String name = woodName + "_tatami_mat";
      Block block = new TatamiMatBlock(Properties.ofFullCopy(Blocks.OAK_SLAB).setId(blockKey(name)));
      register(name, block);
      TATAMI_MATS.put(name, block);
   }

   private static void registerShirasuSet(String woodName) {
      String name = woodName + "_white_shirasu_kabe";
      Block block = new Block(Properties.ofFullCopy(Blocks.TERRACOTTA).setId(blockKey(name)));
      register(name, block);
      SHIRASU_WALLS.put(name, block);
   }

   private static void registerShirasuYellowSet(String woodName) {
      String name = woodName + "_yellow_shirasu_kabe";
      Block block = new Block(Properties.ofFullCopy(Blocks.DYED_TERRACOTTA.yellow()).setId(blockKey(name)));
      register(name, block);
      SHIRASU_YELLOWS.put(name, block);
   }

   private static void registerShikkuiSet(String woodName) {
      String name = woodName + "_shikkui";
      Block block = new Block(Properties.ofFullCopy(Blocks.QUARTZ_BLOCK).setId(blockKey(name)));
      register(name, block);
      SHIKKUI_BLOCKS.put(name, block);
   }

   private static ResourceKey<Block> blockKey(String name) {
      return ResourceKey.create(Registries.BLOCK, sengokuFabric.asId(name));
   }

   private static ResourceKey<Item> itemKey(String name) {
      return ResourceKey.create(Registries.ITEM, sengokuFabric.asId(name));
   }

   private static Block register(String name, Block block) {
      sengokuFabric.REGISTRARS.get(Registries.BLOCK).register(name, () -> block);
      sengokuFabric.ITEM_REGISTRAR.register(name, () -> new BlockItem(block, new net.minecraft.world.item.Item.Properties().setId(itemKey(name)).useBlockDescriptionPrefix()));
      return block;
   }

   private static Block registerBlockOnly(String name, Block block) {
      sengokuFabric.REGISTRARS.get(Registries.BLOCK).register(name, () -> block);
      return block;
   }

   private static void registerLacqueredSet(String woodName, Block baseLog, Block baseWood) {
      String logName = "lacquered_" + woodName + "_log";
      Block lacqueredLog = new RotatedPillarBlock(Properties.ofFullCopy(baseLog).setId(blockKey(logName)));
      register(logName, lacqueredLog);
      LACQUERED_LOGS.put(logName, lacqueredLog);
      String woodNameFull = "lacquered_" + woodName + "_wood";
      Block lacqueredWood = new RotatedPillarBlock(Properties.ofFullCopy(baseWood).setId(blockKey(woodNameFull)));
      register(woodNameFull, lacqueredWood);
      LACQUERED_WOODS.put(woodNameFull, lacqueredWood);
   }
}
