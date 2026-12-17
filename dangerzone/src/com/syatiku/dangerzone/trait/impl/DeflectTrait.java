package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class DeflectTrait implements Trait {
   @Override
   public TraitType type() {
      return TraitType.DEFLECT;
   }

   @Override
   public void onDamaged(TrackedMob var1, Entity var2, EntityDamageByEntityEvent var3, TraitConfig var4) {
      if (var3.getDamager() instanceof Projectile var5) {
         double var8 = var4.getDouble("chance", 0.3, 0.0, 1.0);
         if (!(var8 <= 0.0) && !(ThreadLocalRandom.current().nextDouble() >= var8)) {
            var3.setCancelled(true);
            var5.remove();
            var1.entity().getWorld().spawnParticle(Particle.ENCHANTED_HIT, var1.entity().getLocation().add(0.0, 1.0, 0.0), 10, 0.3, 0.3, 0.3, 0.05);
            var1.entity().getWorld().playSound(var1.entity().getLocation(), Sound.ITEM_SHIELD_BLOCK, 0.8F, 1.2F);
         }
      }
   }
}
