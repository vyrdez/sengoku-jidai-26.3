package net.minecraft.world.item;

public interface Tier {
    default int getUses() { return 100; }
    default float getSpeed() { return 1.0F; }
    default float getAttackDamageBonus() { return 1.0F; }
    default int getLevel() { return 3; }
    default int getEnchantmentValue() { return 10; }
    default net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() { return null; }
    default net.minecraft.world.item.crafting.Ingredient getRepairIngredient() { return null; }
}
