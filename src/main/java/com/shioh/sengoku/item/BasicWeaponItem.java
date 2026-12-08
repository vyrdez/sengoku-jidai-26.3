package com.shioh.sengoku.item;

import com.shioh.sengoku.Constants;
import com.shioh.sengoku.sengokuFabric;
import com.shioh.sengoku.platform.ItemExtension;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderSet;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.ItemAttributeModifiers.Builder;
import net.minecraft.world.item.component.Tool.Rule;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BasicWeaponItem extends SwordItem implements ItemExtension {
   public BasicWeaponItem(Tier material, TagKey<Block> effectiveBlocks, float attackDamage, float attackSpeed, double extraReach, Properties properties) {
      super(
         material,
         properties.component(DataComponents.TOOL, createToolProperties(material, effectiveBlocks))
            .component(DataComponents.ATTRIBUTE_MODIFIERS, createAttributes(material, attackDamage, attackSpeed, extraReach))
      );
   }

   private static Tool createToolProperties(Tier material, TagKey<Block> effectiveBlocks) {
      HolderGetter<Block> blockLookup = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
      List<Rule> rules = new ArrayList<>();
      if (material.getIncorrectBlocksForDrops() != null) {
         rules.add(Rule.minesAndDrops(blockLookup.getOrThrow(material.getIncorrectBlocksForDrops()), material.getSpeed()));
      }
      if (effectiveBlocks != null) {
         rules.add(Rule.overrideSpeed(blockLookup.getOrThrow(effectiveBlocks), material.getSpeed()));
      }
      if (effectiveBlocks != null && effectiveBlocks.equals(BlockTags.SWORD_EFFICIENT)) {
         rules.add(Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F));
      }

      return new Tool(rules, 1.0F, 1, false);
   }

   private static ItemAttributeModifiers createAttributes(Tier tier, float attackDamage, float attackSpeed, double reach) {
      Builder builder = ItemAttributeModifiers.builder()
         .add(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(BASE_ATTACK_DAMAGE_ID, attackDamage + tier.getAttackDamageBonus(), Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, attackSpeed, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
      if (!sengokuFabric.bettercombat_mod_loaded) {
         builder.add(
            Attributes.ENTITY_INTERACTION_RANGE,
            new AttributeModifier(Constants.ID("74a196e4-cd9e-4c93-8606-8e7f0afdc959"), reach, Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         );
      }

      return builder.build();
   }

   public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
      return !player.isCreative();
   }

   public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
   }
}
