package com.shioh.sengoku.item;

import com.shioh.sengoku.mixinutil.PlayerEntityAccessor;
import com.shioh.sengoku.registry.TagRegistry;
import com.shioh.sengoku.util.AllowDenyPass;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.Vec3;

public class OdachiItem extends BasicWeaponItem {
   public OdachiItem(Tier tier, float attackDamage, float attackSpeed, double reach, Properties properties) {
      super(tier, BlockTags.SWORD_EFFICIENT, attackDamage, attackSpeed, reach, properties);
   }

   @Override
   public AllowDenyPass bw$canEnchant(ItemStack itemstack, Holder<Enchantment> enchantment) {
      return enchantment.is(TagRegistry.MIGHT_ENCHANTABLE) ? AllowDenyPass.DENY : AllowDenyPass.PASS;
   }

   @Override
   public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      if (attacker instanceof Player player) {
         float f2 = ((PlayerEntityAccessor)player).bw$getCooldown(0.5F);
         if (f2 >= 0.9F) {
            double dx = target.getX() - attacker.getX();
            double dz = target.getZ() - attacker.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 1.0E-4) {
               double nx = dx / dist;
               double nz = dz / dist;
               double strength = 0.6;
               target.push(nx * strength, 0.12, nz * strength);
            } else {
               Vec3 look = attacker.getLookAngle();
               target.push(look.x * 0.6, 0.12, look.z * 0.6);
            }

            target.syncVelocity = true;
         }
      }

      stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
   }
}
