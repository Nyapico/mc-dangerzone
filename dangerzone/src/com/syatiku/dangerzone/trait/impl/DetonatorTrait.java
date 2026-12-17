package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.listener.ExplosionGuardListener;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Entities;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.util.Vector;

public final class DetonatorTrait implements Trait {
   private final ExplosionGuardListener guard;

   public DetonatorTrait(ExplosionGuardListener var1) {
      this.guard = var1;
   }

   @Override
   public TraitType type() {
      return TraitType.DETONATOR;
   }

   @Override
   public void onDeath(TrackedMob var1, EntityDeathEvent var2, TraitConfig var3) {
      LivingEntity var4 = var1.entity();
      Location var5 = var4.getLocation();
      World var6 = var5.getWorld();
      if (var6 != null) {
         float var7 = (float)var3.getDouble("power", 2.0, 0.1, 8.0);
         double var8 = var3.getDouble("damage", 6.0, 0.0, 100.0);
         double var10 = var3.getDouble("radius", 4.0, 1.0, 16.0);
         double var12 = var3.getDouble("knockback", 0.9, 0.0, 3.0);
         this.guard.explodeSafely(var5, var7, var4);
         var6.spawnParticle(Particle.EXPLOSION_EMITTER, var5.clone().add(0.0, 0.5, 0.0), 1);
         var6.spawnParticle(Particle.LARGE_SMOKE, var5.clone().add(0.0, 0.5, 0.0), 40, var10 / 3.0, 0.6, var10 / 3.0, 0.02);
         var6.playSound(var5, Sound.ENTITY_GENERIC_EXPLODE, 1.2F, 0.9F);
         if (!(var8 <= 0.0)) {
            for (Entity var15 : var6.getNearbyEntities(var5, var10, var10, var10)) {
               if (var15 instanceof LivingEntity var16 && var16 != var4 && !Entities.isProtected(var16)) {
                  double var17 = var16.getLocation().distance(var5);
                  if (!(var17 > var10)) {
                     double var19 = 1.0 - var17 / var10;
                     if (!(var19 <= 0.0)) {
                        var16.damage(var8 * var19, var4);
                        if (var12 > 0.0) {
                           Vector var21 = var16.getLocation().toVector().subtract(var5.toVector());
                           var21.setY(0.0);
                           if (var21.lengthSquared() < 1.0E-6) {
                              var21 = new Vector(0.0, 0.0, 0.0);
                           } else {
                              var21.normalize().multiply(var12 * var19);
                           }

                           var21.setY(0.4 * var19);
                           var16.setVelocity(var16.getVelocity().add(var21));
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
