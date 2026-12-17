package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.EnhancedMob;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.potion.PotionEffect;

public final class BufferTrait implements Trait {
   @Override
   public TraitType type() {
      return TraitType.BUFFER;
   }

   @Override
   public void onTick(TrackedMob var1, TraitConfig var2) {
      if (var1.isReady(TraitType.BUFFER)) {
         if (!var2.buffs().isEmpty()) {
            LivingEntity var3 = var1.entity();
            double var4 = var2.getDouble("radius", 12.0, 1.0, 48.0);
            int var6 = var2.getInt("interval-ticks", 40, 1, 12000);
            int var7 = var2.getInt("duration-ticks", 60, 1, 12000);
            if (var7 <= var6) {
               var7 = var6 + 20;
            }

            boolean var8 = var2.getBoolean("only-enhanced", false);

            for (Entity var10 : var3.getNearbyEntities(var4, var4, var4)) {
               if (var10 instanceof Monster var11
                  && var11 != var3
                  && var11.isValid()
                  && !EnhancedMob.hasTrait(var11, TraitType.BUFFER)
                  && (!var8 || EnhancedMob.getLevel(var11) > 0)) {
                  for (TraitConfig.BuffSpec var13 : var2.buffs()) {
                     if (var13.type() != null) {
                        var11.addPotionEffect(new PotionEffect(var13.type(), var7, var13.amplifier(), true, false, false));
                     }
                  }
               }
            }

            var3.getWorld().spawnParticle(Particle.ENCHANT, var3.getLocation().add(0.0, 1.0, 0.0), 12, var4 / 4.0, 0.5, var4 / 4.0, 0.4);
            var1.setCooldown(TraitType.BUFFER, var6);
         }
      }
   }
}
