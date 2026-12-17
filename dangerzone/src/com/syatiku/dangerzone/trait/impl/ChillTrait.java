package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Entities;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class ChillTrait implements Trait {
   @Override
   public TraitType type() {
      return TraitType.CHILL;
   }

   @Override
   public void onTick(TrackedMob var1, TraitConfig var2) {
      LivingEntity var3 = var1.entity();
      double var4 = var2.getDouble("radius", 8.0, 1.0, 32.0);
      int var6 = var2.getInt("duration-ticks", 60, 10, 600);
      int var7 = var2.getInt("amplifier", 0, 0, 3);
      double var8 = var4 * var4;
      boolean var10 = false;

      for (Player var12 : var3.getWorld().getPlayers()) {
         if (!Entities.isProtected(var12) && !(var12.getLocation().distanceSquared(var3.getLocation()) > var8)) {
            var12.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, var6, var7, true, true, true));
            var10 = true;
         }
      }

      if (var10) {
         var3.getWorld().spawnParticle(Particle.SNOWFLAKE, var3.getLocation().add(0.0, 0.6, 0.0), 8, var4 / 3.0, 0.4, var4 / 3.0, 0.0);
      }
   }
}
