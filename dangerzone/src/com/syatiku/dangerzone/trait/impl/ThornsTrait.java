package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Entities;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

public final class ThornsTrait implements Trait {
   private boolean reentrant = false;

   @Override
   public TraitType type() {
      return TraitType.THORNS;
   }

   @Override
   public void onDamaged(TrackedMob var1, Entity var2, EntityDamageByEntityEvent var3, TraitConfig var4) {
      if (!this.reentrant) {
         DamageCause var5 = var3.getCause();
         if (var5 == DamageCause.ENTITY_ATTACK || var5 == DamageCause.ENTITY_SWEEP_ATTACK) {
            if (var2 instanceof LivingEntity var6) {
               LivingEntity var7 = var1.entity();
               if (var6 != var7) {
                  if (!Entities.isProtected(var6)) {
                     double var8 = var4.getDouble("ratio", 0.25, 0.0, 1.0);
                     if (!(var8 <= 0.0)) {
                        double var10 = var3.getFinalDamage() * var8;
                        if (!(var10 <= 0.0)) {
                           this.reentrant = true;

                           try {
                              var6.damage(var10, var7);
                           } finally {
                              this.reentrant = false;
                           }

                           var6.getWorld().spawnParticle(Particle.CRIT, var6.getLocation().add(0.0, 1.0, 0.0), 6, 0.2, 0.3, 0.2, 0.01);
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
