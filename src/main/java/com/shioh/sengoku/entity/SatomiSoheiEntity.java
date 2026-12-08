package com.shioh.sengoku.entity;

import com.shioh.sengoku.ai.ClanHostileTargetGoal;
import com.shioh.sengoku.ai.DefendAlliesTargetGoal;
import com.shioh.sengoku.ai.DefendFromTargetedMonsterGoal;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SatomiSoheiEntity extends Evoker {
   public SatomiSoheiEntity(EntityType<? extends Evoker> type, Level level) {
      super(type, level);
   }

   public boolean isAlliedTo(Entity other) {
      if (other == null) {
         return false;
      } else if (other instanceof IronGolem) {
         return true;
      } else if (other instanceof SatomiSamuraiEntity || other instanceof SatomiAshigaruEntity || other instanceof SatomiSoheiEntity) {
         return true;
      } else {
         return other instanceof AbstractIllager ? false : super.isAlliedTo(other);
      }
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.getAvailableGoals().clear();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(1, new DefendAlliesTargetGoal(this, 16.0));
      this.targetSelector.addGoal(1, new DefendFromTargetedMonsterGoal(this, 16.0));
      this.targetSelector.addGoal(2, new ClanHostileTargetGoal(this, "satomi"));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
      this.targetSelector
         .addGoal(
            4,
            new NearestAttackableTargetGoal(
               this,
               Mob.class,
               10,
               true,
               false,
               (entity, serverLevel) -> {
                  EntityType<?> type = entity.getType();
                  if (type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "takeda_clan")))) {
                     return true;
                  } else {
                     return type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "kobayakawa_clan")))
                        ? true
                        : type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "outlaws")));
                  }
               }
            )
         );
      this.targetSelector
         .addGoal(4, new NearestAttackableTargetGoal(this, Pillager.class, 10, true, false, (target, serverLevel) -> !(target instanceof SatomiAshigaruEntity)));
      this.targetSelector
         .addGoal(4, new NearestAttackableTargetGoal(this, Vindicator.class, 10, true, false, (target, serverLevel) -> !(target instanceof SatomiSamuraiEntity)));
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, Evoker.class, 10, true, false, (target, serverLevel) -> !(target instanceof SatomiSoheiEntity)));
   }

   public boolean canAttack(LivingEntity target) {
      if (!(target instanceof SatomiSamuraiEntity) && !(target instanceof SatomiAshigaruEntity) && !(target instanceof SatomiSoheiEntity)) {
         return !(target instanceof Player player && (player.isCreative() || player.isSpectator())) ? target.isAlive() : false;
      } else {
         return false;
      }
   }
}
