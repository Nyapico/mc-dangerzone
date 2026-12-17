package com.syatiku.dangerzone.mob;

import com.syatiku.dangerzone.config.DangerConfig;
import com.syatiku.dangerzone.config.LevelStats;
import com.syatiku.dangerzone.config.StatCaps;
import com.syatiku.dangerzone.danger.DangerLevelResolver;
import com.syatiku.dangerzone.trait.TraitAssigner;
import com.syatiku.dangerzone.trait.TraitManager;
import com.syatiku.dangerzone.util.Numbers;
import com.syatiku.dangerzone.weapon.WeaponService;
import java.util.List;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

public final class MobEnhancer {
   private final DangerConfig config;
   private final DangerLevelResolver resolver;
   private final TraitAssigner assigner;
   private final TraitManager traits;
   private final MobRegistry registry;
   private final WeaponService weapons;

   public MobEnhancer(DangerConfig var1, DangerLevelResolver var2, TraitAssigner var3, TraitManager var4, MobRegistry var5, WeaponService var6) {
      this.config = var1;
      this.resolver = var2;
      this.assigner = var3;
      this.traits = var4;
      this.registry = var5;
      this.weapons = var6;
   }

   public void enhance(LivingEntity var1, SpawnReason var2) {
      if (var1 instanceof Monster) {
         if (!this.config.getExcludedTypes().contains(var1.getType())) {
            if (!(this.config.isExcludeBaby() && var1 instanceof Ageable var3) || var3.isAdult()) {
               if (this.config.getAllowedSpawnReasons().contains(var2)) {
                  if (!EnhancedMob.isProcessed(var1)) {
                     int var6 = this.resolver.resolve(var1.getLocation());
                     if (var6 > 0) {
                        this.applyStats(var1, this.config.levelStats(var6), this.config.getCaps());
                        List var4 = var6 >= 4 ? this.assigner.roll(var1, var6) : List.of();
                        if (var6 >= 4) {
                           this.weapons.equip(var1, var6);
                        }

                        EnhancedMob.setLevel(var1, var6);
                        EnhancedMob.setTraits(var1, var4);
                        EnhancedMob.markProcessed(var1);
                        if (!var4.isEmpty()) {
                           TrackedMob var5 = new TrackedMob(var1, var6, var4);
                           this.registry.register(var5);
                           this.traits.dispatchApply(var5);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void applyStats(LivingEntity var1, LevelStats var2, StatCaps var3) {
      this.multiply(var1, Attribute.MAX_HEALTH, var2.health(), var3.health());
      this.multiply(var1, Attribute.ATTACK_DAMAGE, var2.damage(), var3.damage());
      this.multiply(var1, Attribute.MOVEMENT_SPEED, var2.speed(), var3.speed());
      this.multiply(var1, Attribute.FOLLOW_RANGE, var2.followRange(), var3.followRange());
      this.add(var1, Attribute.ARMOR, var2.armor(), var3.armor());
      this.add(var1, Attribute.ARMOR_TOUGHNESS, var2.toughness(), var3.toughness());
      this.add(var1, Attribute.KNOCKBACK_RESISTANCE, var2.knockbackResistance(), var3.knockbackResistance());
      AttributeInstance var4 = var1.getAttribute(Attribute.MAX_HEALTH);
      if (var4 != null) {
         double var5 = var4.getValue();
         if (var5 > 0.0) {
            var1.setHealth(var5);
         }
      }
   }

   private void multiply(LivingEntity var1, Attribute var2, double var3, double var5) {
      AttributeInstance var7 = var1.getAttribute(var2);
      if (var7 != null) {
         this.setAttr(var7, var7.getBaseValue() * var3, var5);
      }
   }

   private void add(LivingEntity var1, Attribute var2, double var3, double var5) {
      AttributeInstance var7 = var1.getAttribute(var2);
      if (var7 != null) {
         this.setAttr(var7, var7.getBaseValue() + var3, var5);
      }
   }

   private void setAttr(AttributeInstance var1, double var2, double var4) {
      var1.setBaseValue(Numbers.clamp(var2, 0.0, var4));
   }
}
