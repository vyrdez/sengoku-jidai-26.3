package com.shioh.sengoku.init;

import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.block.Basket;
import com.shioh.sengoku.block.BoilingPot;
import com.shioh.sengoku.block.FishingNet;
import com.shioh.sengoku.block.RamieCropBlock;
import com.shioh.sengoku.block.RiceCropBlock;
import com.shioh.sengoku.block.SakeBarrel;
import com.shioh.sengoku.block.SakeBreweryBlock;
import com.shioh.sengoku.block.Tansu;
import com.shioh.sengoku.block.TeaCropBlock;
import com.shioh.sengoku.block.entity.BoilingPotEntity;
import com.shioh.sengoku.block.entity.SakeBarrelEntity;
import com.shioh.sengoku.block.entity.SakeBreweryEntity;
import com.shioh.sengoku.block.entity.TansuEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class TansuBlockReg {
   private static ResourceKey<Block> blockKey(String name) {
      return ResourceKey.create(Registries.BLOCK, sengokuFabric.asId(name));
   }

   private static ResourceKey<Item> itemKey(String name) {
      return ResourceKey.create(Registries.ITEM, sengokuFabric.asId(name));
   }

   public static final FishingNet FISHING_NET = new FishingNet(Properties.of().setId(blockKey("fishing_net")).strength(0.5F).noOcclusion().sound(SoundType.WOOD));
   public static final Basket BASKET = new Basket(Properties.of().setId(blockKey("basket")).strength(0.5F).noOcclusion().sound(SoundType.WOOD));
   public static final BoilingPot BOILING_POT = new BoilingPot();
   public static final Tansu OAK_TANSU = new Tansu(MapColor.WOOD, "oak");
   public static final Tansu SPRUCE_TANSU = new Tansu(MapColor.COLOR_GRAY, "black_pine");
   public static final Tansu BIRCH_TANSU = new Tansu(MapColor.SAND, "birch");
   public static final Tansu JUNGLE_TANSU = new Tansu(MapColor.DIRT, "kiso");
   public static final Tansu ACACIA_TANSU = new Tansu(MapColor.COLOR_ORANGE, "keyaki");
   public static final Tansu DARK_OAK_TANSU = new Tansu(MapColor.COLOR_BROWN, "dark_cedar");
   public static final Tansu MANGROVE_TANSU = new Tansu(MapColor.COLOR_RED, "mangrove");
   public static final Tansu CHERRY_TANSU = new Tansu(MapColor.TERRACOTTA_WHITE, SoundType.CHERRY_WOOD, "sakura");
   public static final Tansu BAMBOO_TANSU = new Tansu(MapColor.COLOR_YELLOW, SoundType.BAMBOO_WOOD, "bamboo");
   public static final Tansu CRIMSON_TANSU = new Tansu(MapColor.CRIMSON_STEM, SoundType.NETHER_WOOD, "bloodgood");
   public static final Tansu WARPED_TANSU = new Tansu(MapColor.WARPED_STEM, SoundType.NETHER_WOOD, "weeping_willow");
   public static final SakeBarrel SAKE_BARREL = new SakeBarrel(MapColor.STONE, SoundType.WOOD);
   public static final SakeBreweryBlock SAKE_BREWERY = new SakeBreweryBlock(
      Properties.of().setId(blockKey("sake_brewery")).mapColor(MapColor.STONE).strength(2.0F).sound(SoundType.WOOD).lightLevel(state -> state.getValue(SakeBreweryBlock.LIT) ? 13 : 0)
   );
   public static final RiceCropBlock RICE_CROP = new RiceCropBlock(
      Properties.of().setId(blockKey("rice_crop")).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.CROP)
   );
   public static final RamieCropBlock RAMIE_CROP = new RamieCropBlock(
      Properties.of().setId(blockKey("ramie_crop")).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.CROP)
   );
   public static final TeaCropBlock TEA_CROP = new TeaCropBlock(
      Properties.of().setId(blockKey("tea_crop")).mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(SoundType.CROP)
   );
   public static BlockEntityType<TansuEntity> MORE_TANSU_BLOCK_ENTITY;
   public static BlockEntityType<SakeBarrelEntity> SAKE_BARREL_BLOCK_ENTITY;
   public static BlockEntityType<SakeBreweryEntity> SAKE_BREWERY_BLOCK_ENTITY;
   public static BlockEntityType<BoilingPotEntity> BOILING_POT_BLOCK_ENTITY;
   public static final List<Block> tansus = new ArrayList<>();

   public static void registerBlocks() {
      registerTansuBlocks();
      MORE_TANSU_BLOCK_ENTITY = (BlockEntityType<TansuEntity>)Registry.register(
         BuiltInRegistries.BLOCK_ENTITY_TYPE, sengokuFabric.asId("tansu_cabinet"), new BlockEntityType<>(TansuEntity::new, Set.copyOf(tansus))
      );
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("sake_barrel"), SAKE_BARREL);
      SAKE_BARREL_BLOCK_ENTITY = (BlockEntityType<SakeBarrelEntity>)Registry.register(
         BuiltInRegistries.BLOCK_ENTITY_TYPE, sengokuFabric.asId("sake_barrel"), new BlockEntityType<>(SakeBarrelEntity::new, Set.of(SAKE_BARREL))
      );
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("sake_brewery"), SAKE_BREWERY);
      SAKE_BREWERY_BLOCK_ENTITY = (BlockEntityType<SakeBreweryEntity>)Registry.register(
         BuiltInRegistries.BLOCK_ENTITY_TYPE, sengokuFabric.asId("sake_brewery"), new BlockEntityType<>(SakeBreweryEntity::new, Set.of(SAKE_BREWERY))
      );
      Item sakeBreweryItem = new TansuBlockReg.SakeBreweryBlockItem(
         SAKE_BREWERY, new net.minecraft.world.item.Item.Properties().setId(itemKey("sake_brewery")).useBlockDescriptionPrefix()
      );
      Registry.register(BuiltInRegistries.ITEM, sengokuFabric.asId("sake_brewery"), sakeBreweryItem);
      CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
         .register(entries -> entries.insertAfter(Items.BREWING_STAND, new ItemLike[]{sakeBreweryItem}));
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("fishing_net"), FISHING_NET);
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("basket"), BASKET);
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("boiling_pot"), BOILING_POT);
      BOILING_POT_BLOCK_ENTITY = (BlockEntityType<BoilingPotEntity>)Registry.register(
         BuiltInRegistries.BLOCK_ENTITY_TYPE, sengokuFabric.asId("boiling_pot"), new BlockEntityType<>(BoilingPotEntity::new, Set.of(BOILING_POT))
      );
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("rice_crop"), RICE_CROP);
      Registry.register(
         BuiltInRegistries.ITEM,
         sengokuFabric.asId("rice_crop"),
         new TansuBlockReg.CropBlockItem(RICE_CROP, TansuItemReg.RICE_I, new net.minecraft.world.item.Item.Properties().setId(itemKey("rice_crop")).useBlockDescriptionPrefix())
      );
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("ramie_crop"), RAMIE_CROP);
      Registry.register(
         BuiltInRegistries.ITEM,
         sengokuFabric.asId("ramie_crop"),
         new TansuBlockReg.CropBlockItem(RAMIE_CROP, TansuItemReg.RAMIE_I, new net.minecraft.world.item.Item.Properties().setId(itemKey("ramie_crop")).useBlockDescriptionPrefix())
      );
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId("tea_crop"), TEA_CROP);
      Registry.register(
         BuiltInRegistries.ITEM,
         sengokuFabric.asId("tea_crop"),
         new TansuBlockReg.CropBlockItem(TEA_CROP, TansuItemReg.TEA_LEAF, new net.minecraft.world.item.Item.Properties().setId(itemKey("tea_crop")).useBlockDescriptionPrefix())
      );
   }

   private static void registerTansuBlocks() {
      registerBlock(OAK_TANSU);
      registerBlock(SPRUCE_TANSU);
      registerBlock(BIRCH_TANSU);
      registerBlock(JUNGLE_TANSU);
      registerBlock(ACACIA_TANSU);
      registerBlock(DARK_OAK_TANSU);
      registerBlock(MANGROVE_TANSU);
      registerBlock(CHERRY_TANSU);
      registerBlock(BAMBOO_TANSU);
      registerBlock(CRIMSON_TANSU);
      registerBlock(WARPED_TANSU);
   }

   private static void registerBlock(Tansu tansu) {
      Registry.register(BuiltInRegistries.BLOCK, sengokuFabric.asId(tansu.tansuWoodType + "_tansu_cabinet"), tansu);
      tansus.add(tansu);
   }

   public static class CropBlockItem extends BlockItem {
      private final Item cropItem;

      public CropBlockItem(Block block, Item cropItem, net.minecraft.world.item.Item.Properties settings) {
         super(block, settings);
         this.cropItem = cropItem;
      }

      public ItemStack getPickStack(BlockGetter world, BlockPos pos, BlockState state) {
         return new ItemStack(this.cropItem);
      }
   }

   public static class SakeBreweryBlockItem extends BlockItem {
      public SakeBreweryBlockItem(Block block, net.minecraft.world.item.Item.Properties settings) {
         super(block, settings);
      }

      public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
         super.appendHoverText(stack, context, display, tooltip, flag);

         try {
            tooltip.accept(Component.translatable("block.sengoku.sake_brewery.tooltip").withStyle(ChatFormatting.GRAY));
         } catch (Throwable var6) {
         }
      }
   }
}
