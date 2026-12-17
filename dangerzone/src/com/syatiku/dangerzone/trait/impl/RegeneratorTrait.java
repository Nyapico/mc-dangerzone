package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;

public final class RegeneratorTrait implements Trait {
   @Override
   public TraitType type() {
      return TraitType.REGENERATOR;
   }

   @Override
   public void onTick(TrackedMob var1, TraitConfig var2) {
      int var3 = var2.getInt("delay-ticks", 100, 0, 12000);
      if (var1.ticksSinceDamage() >= var3) {
         LivingEntity var4 = var1.entity();
         if (!var4.isDead()) {
            double var5 = var2.getDouble("heal", 1.0, 0.0, 20.0);
            if (!(var5 <= 0.0)) {
               AttributeInstance var7 = var4.getAttribute(Attribute.MAX_HEALTH);
               double var8 = var7 == null ? var4.getHealth() : var7.getValue();
               if (!(var4.getHealth() >= var8)) {
                  var4.setHealth(Math.min(var8, var4.getHealth() + var5));
                  var4.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, var4.getLocation().add(0.0, 1.0, 0.0), 4, 0.3, 0.4, 0.3, 0.0);
               }
            }
         }
      }
   }
}
