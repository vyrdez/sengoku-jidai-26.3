package net.minecraft.world.item;

public abstract class TieredItem extends Item {
    private final Tier tier;

    public TieredItem(Tier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public Tier getTier() {
        return this.tier;
    }
}
