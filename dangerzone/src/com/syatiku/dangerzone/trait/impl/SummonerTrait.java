package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.EnhancedMob;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Entities;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

public final class SummonerTrait implements Trait {
   @Override
   public TraitType type() {
      return TraitType.SUMMONER;
   }

   @Override
   public void onTick(TrackedMob var1, TraitConfig var2) {
      LivingEntity var3 = var1.entity();
      if (var3 instanceof Mob var4) {
         if (!EnhancedMob.isSummoned(var3)) {
            if (var1.isReady(TraitType.SUMMONER)) {
               LivingEntity var5 = var4.getTarget();
               if (var5 != null && !Entities.isProtected(var5)) {
                  int var6 = var2.getInt("max-alive", 4, 1, 16);
                  int var7 = var1.aliveSummons();
                  if (var7 < var6) {
                     int var8 = var2.getInt("count", 2, 1, 8);
                     double var9 = var2.getDouble("spread", 2.0, 0.5, 8.0);
                     World var11 = var3.getWorld();
                     ThreadLocalRandom var12 = ThreadLocalRandom.current();
                     int var13 = 0;

                     for (int var14 = 0; var14 < var8 && var7 + var13 < var6; var14++) {
                        Location var15 = var3.getLocation().clone().add(var12.nextDouble(-var9, var9), 0.0, var12.nextDouble(-var9, var9));
                        if (Entities.isSafeDestination(var15)) {
                           Entity var16 = var11.spawnEntity(var15, var3.getType(), SpawnReason.CUSTOM, EnhancedMob::markSummoned);
                           if (var16 != null) {
                              EnhancedMob.markSummoned(var16);
                              var1.addSummon(var16.getUniqueId());
                              var13++;
                              var11.spawnParticle(Particle.LARGE_SMOKE, var15.clone().add(0.0, 0.5, 0.0), 10, 0.2, 0.3, 0.2, 0.01);
                           }
                        }
                     }

                     if (var13 > 0) {
                        var11.playSound(var3.getLocation(), Sound.ENTITY_EVOKER_PREPARE_SUMMON, 0.8F, 1.0F);
                        var1.setCooldown(TraitType.SUMMONER, var2.getInt("cooldown-ticks", 300, 40, 24000));
                     }
                  }
               }
            }
         }
      }
   }
}
