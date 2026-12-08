package net.minecraft.world.item;

public class SwordItem extends TieredItem {
    public SwordItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    public SwordItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, properties);
    }

    public SwordItem(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, properties);
    }
}
