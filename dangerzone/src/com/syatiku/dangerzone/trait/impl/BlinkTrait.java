package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Entities;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public final class BlinkTrait implements Trait {
   @Override
   public TraitType type() {
      return TraitType.BLINK;
   }

   @Override
   public void onDamaged(TrackedMob var1, Entity var2, EntityDamageByEntityEvent var3, TraitConfig var4) {
      if (var1.isReady(TraitType.BLINK)) {
         LivingEntity var5 = var1.entity();
         LivingEntity var6 = Entities.resolveAttacker(var2);
         if (var6 != null && var6 != var5) {
            if (var6.getWorld() == var5.getWorld()) {
               if (!Entities.isProtected(var6)) {
                  double var7 = var4.getDouble("chance", 0.25, 0.0, 1.0);
                  if (!(var7 <= 0.0) && !(ThreadLocalRandom.current().nextDouble() >= var7)) {
                     double var9 = var4.getDouble("distance", 3.0, 1.0, 8.0);
                     Location var11 = var6.getLocation();
                     Vector var12 = var11.getDirection().setY(0.0);
                     if (!(var12.lengthSquared() < 1.0E-6)) {
                        var12.normalize().multiply(-var9);
                        Location var13 = var11.clone().add(var12);
                        var13.setY(var11.getY());
                        var13.setYaw(var11.getYaw());
                        var13.setPitch(0.0F);
                        if (Entities.isSafeDestination(var13)) {
                           Location var14 = var5.getLocation();
                           if (var5.teleport(var13)) {
                              var14.getWorld().spawnParticle(Particle.PORTAL, var14.add(0.0, 1.0, 0.0), 24, 0.3, 0.6, 0.3, 0.1);
                              var13.getWorld().spawnParticle(Particle.PORTAL, var13.clone().add(0.0, 1.0, 0.0), 24, 0.3, 0.6, 0.3, 0.1);
                              var13.getWorld().playSound(var13, Sound.ENTITY_ENDERMAN_TELEPORT, 0.7F, 1.0F);
                              var1.setCooldown(TraitType.BLINK, var4.getInt("cooldown-ticks", 60, 10, 12000));
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
