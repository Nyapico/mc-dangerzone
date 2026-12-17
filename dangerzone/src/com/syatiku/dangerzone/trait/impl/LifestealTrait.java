package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class LifestealTrait implements Trait {
   @Override
   public TraitType type() {
      return TraitType.LIFESTEAL;
   }

   @Override
   public void onAttack(TrackedMob var1, LivingEntity var2, EntityDamageByEntityEvent var3, TraitConfig var4) {
      LivingEntity var5 = var1.entity();
      if (!var5.isDead()) {
         double var6 = var4.getDouble("ratio", 0.3, 0.0, 1.0);
         if (!(var6 <= 0.0)) {
            double var8 = var3.getFinalDamage() * var6;
            if (!(var8 <= 0.0)) {
               AttributeInstance var10 = var5.getAttribute(Attribute.MAX_HEALTH);
               double var11 = var10 == null ? var5.getHealth() : var10.getValue();
               double var13 = Math.min(var11, var5.getHealth() + var8);
               if (var13 > var5.getHealth()) {
                  var5.setHealth(var13);
                  var5.getWorld().spawnParticle(Particle.HEART, var5.getLocation().add(0.0, 1.2, 0.0), 2, 0.2, 0.2, 0.2, 0.0);
               }
            }
         }
      }
   }
}
