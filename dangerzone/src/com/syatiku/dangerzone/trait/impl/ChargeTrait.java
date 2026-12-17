package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Entities;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public final class ChargeTrait implements Trait {
   private static final int CHARGE_WINDOW_TICKS = 20;
   private static final double MAX_POWER = 2.0;

   @Override
   public TraitType type() {
      return TraitType.CHARGE;
   }

   @Override
   public void onTick(TrackedMob var1, TraitConfig var2) {
      LivingEntity var3 = var1.entity();
      if (var3 instanceof Mob var4) {
         if (var1.isReady(TraitType.CHARGE)) {
            LivingEntity var5 = var4.getTarget();
            if (var5 != null && !Entities.isProtected(var5)) {
               if (var5.getWorld() == var3.getWorld()) {
                  double var6 = var2.getDouble("min-range", 3.0, 0.5, 64.0);
                  double var8 = var2.getDouble("max-range", 16.0, var6 + 0.5, 64.0);
                  double var10 = var5.getLocation().distanceSquared(var3.getLocation());
                  if (!(var10 < var6 * var6) && !(var10 > var8 * var8)) {
                     Vector var12 = var5.getLocation().toVector().subtract(var3.getLocation().toVector());
                     var12.setY(0.0);
                     if (!(var12.lengthSquared() < 1.0E-6)) {
                        double var13 = var2.getDouble("power", 0.9, 0.05, 2.0);
                        var12.normalize().multiply(var13);
                        var12.setY(0.28);
                        var3.setVelocity(var12);
                        var1.startCharging(20);
                        var1.setCooldown(TraitType.CHARGE, var2.getInt("cooldown-ticks", 100, 20, 12000));
                        var3.getWorld().spawnParticle(Particle.CRIT, var3.getLocation().add(0.0, 0.5, 0.0), 12, 0.3, 0.3, 0.3, 0.02);
                        var3.getWorld().playSound(var3.getLocation(), Sound.ENTITY_RAVAGER_ROAR, 0.5F, 1.4F);
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onAttack(TrackedMob var1, LivingEntity var2, EntityDamageByEntityEvent var3, TraitConfig var4) {
      if (var1.isCharging()) {
         var1.stopCharging();
         if (var2 != null && !Entities.isProtected(var2)) {
            double var5 = var4.getDouble("bonus-damage-multiplier", 1.5, 1.0, 5.0);
            var3.setDamage(var3.getDamage() * var5);
            Vector var7 = var2.getLocation().toVector().subtract(var1.entity().getLocation().toVector());
            var7.setY(0.0);
            if (var7.lengthSquared() > 1.0E-6) {
               var7.normalize().multiply(1.1);
               var7.setY(0.42);
               var2.setVelocity(var2.getVelocity().add(var7));
            }

            var2.getWorld().spawnParticle(Particle.EXPLOSION, var2.getLocation().add(0.0, 1.0, 0.0), 1);
         }
      }
   }
}
