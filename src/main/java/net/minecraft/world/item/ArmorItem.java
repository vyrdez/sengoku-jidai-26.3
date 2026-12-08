package net.minecraft.world.item;

import net.minecraft.core.Holder;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

public class ArmorItem extends Item {
    public enum Type {
        HELMET(ArmorType.HELMET, 11),
        CHESTPLATE(ArmorType.CHESTPLATE, 16),
        LEGGINGS(ArmorType.LEGGINGS, 15),
        BOOTS(ArmorType.BOOTS, 13),
        BODY(ArmorType.BODY, 16);

        private final ArmorType armorType;
        private final int baseDurability;

        Type(ArmorType armorType, int baseDurability) {
            this.armorType = armorType;
            this.baseDurability = baseDurability;
        }

        public ArmorType getArmorType() {
            return armorType;
        }

        public int getDurability(int multiplier) {
            return this.baseDurability * multiplier;
        }
    }

    protected final Type type;

    public ArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(properties.humanoidArmor(material.value(), type.getArmorType()));
        this.type = type;
    }

    public ArmorItem(ArmorMaterial material, Type type, Properties properties) {
        super(properties.humanoidArmor(material, type.getArmorType()));
        this.type = type;
    }

    public Type getType() {
        return this.type;
    }
}
