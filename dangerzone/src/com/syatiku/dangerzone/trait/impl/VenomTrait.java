package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Entities;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class VenomTrait implements Trait {
   private static final PotionEffectType[] POOL = new PotionEffectType[]{PotionEffectType.POISON, PotionEffectType.WEAKNESS, PotionEffectType.SLOWNESS};

   @Override
   public TraitType type() {
      return TraitType.VENOM;
   }

   @Override
   public void onAttack(TrackedMob var1, LivingEntity var2, EntityDamageByEntityEvent var3, TraitConfig var4) {
      if (var2 != null && !Entities.isProtected(var2)) {
         int var5 = var4.getInt("duration-ticks", 100, 20, 6000);
         int var6 = var4.getInt("amplifier", 0, 0, 4);
         PotionEffectType var7 = POOL[ThreadLocalRandom.current().nextInt(POOL.length)];
         if (var7 != null) {
            var2.addPotionEffect(new PotionEffect(var7, var5, var6, true, true, true));
         }
      }
   }
}
