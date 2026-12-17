package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Entities;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.util.Vector;

public final class VolleyTrait implements Trait {
   @Override
   public TraitType type() {
      return TraitType.VOLLEY;
   }

   @Override
   public void onTick(TrackedMob var1, TraitConfig var2) {
      LivingEntity var3 = var1.entity();
      if (var3 instanceof Mob var4) {
         if (var1.isReady(TraitType.VOLLEY)) {
            LivingEntity var5 = var4.getTarget();
            if (var5 != null && !Entities.isProtected(var5)) {
               if (var5.getWorld() == var3.getWorld()) {
                  double var6 = var2.getDouble("min-range", 8.0, 1.0, 64.0);
                  if (!(var5.getLocation().distanceSquared(var3.getLocation()) < var6 * var6)) {
                     Vector var8 = var5.getEyeLocation().toVector().subtract(var3.getEyeLocation().toVector());
                     if (!(var8.lengthSquared() < 1.0E-6)) {
                        double var9 = var2.getDouble("speed", 1.4, 0.2, 4.0);
                        var8.normalize().multiply(var9);
                        Arrow var11 = var3.launchProjectile(Arrow.class, var8);
                        if (var11 != null) {
                           var11.setShooter(var3);
                           var3.getWorld().playSound(var3.getLocation(), Sound.ENTITY_ARROW_SHOOT, 0.8F, 1.0F);
                        }

                        var1.setCooldown(TraitType.VOLLEY, var2.getInt("cooldown-ticks", 60, 10, 12000));
                     }
                  }
               }
            }
         }
      }
   }
}
