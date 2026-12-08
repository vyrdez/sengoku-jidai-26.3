package net.minecraft.world.item;

public enum Tiers implements Tier {
    WOOD(ToolMaterial.WOOD),
    STONE(ToolMaterial.STONE),
    IRON(ToolMaterial.IRON),
    DIAMOND(ToolMaterial.DIAMOND),
    GOLD(ToolMaterial.GOLD),
    NETHERITE(ToolMaterial.NETHERITE);

    private final ToolMaterial material;

    Tiers(ToolMaterial material) {
        this.material = material;
    }

    public ToolMaterial getMaterial() {
        return this.material;
    }

    @Override
    public int getUses() { return this.material.durability(); }
    @Override
    public float getSpeed() { return this.material.speed(); }
    @Override
    public float getAttackDamageBonus() { return this.material.attackDamageBonus(); }
    @Override
    public int getEnchantmentValue() { return this.material.enchantmentValue(); }
    @Override
    public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
        return this.material.incorrectBlocksForDrops();
    }
}
