package com.shioh.sengoku.entity;

import com.shioh.sengoku.ai.ClanHostileTargetGoal;
import com.shioh.sengoku.ai.DefendAlliesTargetGoal;
import com.shioh.sengoku.ai.DefendFromTargetedMonsterGoal;
import com.shioh.sengoku.registry.SoundRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class KobayakawaAshigaruEntity extends Pillager {
   public KobayakawaAshigaruEntity(EntityType<? extends Pillager> type, Level level) {
      super(type, level);
      this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SPECTRAL_ARROW, 1));
   }

   protected SoundEvent getAmbientSound() {
      return SoundRegistry.ASHIGARU_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return SoundRegistry.ASHIGARU_HURT;
   }

   protected SoundEvent getDeathSound() {
      return SoundRegistry.ASHIGARU_DEATH;
   }

   public void setAggressive(boolean aggressive) {
      boolean was = this.isAggressive();
      super.setAggressive(aggressive);
      if (!was && aggressive && !this.level().isClientSide()) {
         this.playSound(SoundRegistry.ASHIGARU_AMBIENT_AGGRO, 1.0F, 1.0F);
      }
   }

   public void tick() {
      super.tick();
      ItemStack offhand = this.getItemBySlot(EquipmentSlot.OFFHAND);
      if (offhand.isEmpty() || offhand.getCount() < 1 || offhand.getItem() != Items.SPECTRAL_ARROW) {
         this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SPECTRAL_ARROW, 1));
      }
   }

   public boolean isAlliedTo(Entity other) {
      if (other == null) {
         return false;
      } else if (other instanceof IronGolem) {
         return true;
      } else if (other instanceof KobayakawaSamuraiEntity || other instanceof KobayakawaAshigaruEntity || other instanceof KobayakawaSoheiEntity) {
         return true;
      } else {
         return other instanceof AbstractIllager ? false : super.isAlliedTo(other);
      }
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(3, new RangedCrossbowAttackGoal(this, 1.0, 8.0F));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(1, new DefendAlliesTargetGoal(this, 16.0));
      this.targetSelector.addGoal(1, new DefendFromTargetedMonsterGoal(this, 16.0));
      this.targetSelector.addGoal(2, new ClanHostileTargetGoal(this, "kobayakawa"));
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
                     return type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "satomi_clan")))
                        ? true
                        : type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("sengoku", "outlaws")));
                  }
               }
            )
         );
      this.targetSelector
         .addGoal(4, new NearestAttackableTargetGoal(this, Pillager.class, 10, true, false, (target, serverLevel) -> !(target instanceof KobayakawaAshigaruEntity)));
      this.targetSelector
         .addGoal(4, new NearestAttackableTargetGoal(this, Vindicator.class, 10, true, false, (target, serverLevel) -> !(target instanceof KobayakawaSamuraiEntity)));
      this.targetSelector
         .addGoal(4, new NearestAttackableTargetGoal(this, Evoker.class, 10, true, false, (target, serverLevel) -> !(target instanceof KobayakawaSoheiEntity)));
   }

   public boolean canAttack(LivingEntity target) {
      if (!(target instanceof KobayakawaSamuraiEntity) && !(target instanceof KobayakawaAshigaruEntity) && !(target instanceof KobayakawaSoheiEntity)) {
         return !(target instanceof Player player && (player.isCreative() || player.isSpectator())) ? target.isAlive() : false;
      } else {
         return false;
      }
   }
}
