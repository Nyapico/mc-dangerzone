package com.syatiku.dangerzone.listener;

import com.syatiku.dangerzone.mob.EnhancedMob;
import com.syatiku.dangerzone.mob.MobRegistry;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.reward.DamageTracker;
import com.syatiku.dangerzone.trait.TraitManager;
import com.syatiku.dangerzone.util.Entities;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class CombatListener implements Listener {
   private final MobRegistry registry;
   private final TraitManager traits;
   private final DamageTracker damageTracker;

   public CombatListener(MobRegistry var1, TraitManager var2, DamageTracker var3) {
      this.registry = var1;
      this.traits = var2;
      this.damageTracker = var3;
   }

   @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
   public void onDamage(EntityDamageByEntityEvent var1) {
      Entity var2 = var1.getDamager();
      Entity var3 = var1.getEntity();
      TrackedMob var4 = this.registry.get(var3.getUniqueId());
      if (var4 != null && var4.entity().isValid()) {
         var4.resetDamageTimer();
         this.traits.dispatchDamaged(var4, var2, var1);
         if (var1.isCancelled()) {
            return;
         }
      }

      LivingEntity var5 = Entities.resolveAttacker(var2);
      if (var5 != null && var3 instanceof LivingEntity var6) {
         TrackedMob var7 = this.registry.get(var5.getUniqueId());
         if (var7 != null && var7.entity().isValid()) {
            this.traits.dispatchAttack(var7, var6, var1);
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void trackPlayerDamage(EntityDamageByEntityEvent var1) {
      if (var1.getEntity() instanceof LivingEntity var2) {
         if (EnhancedMob.getLevel(var2) > 0) {
            LivingEntity var4 = Entities.resolveAttacker(var1.getDamager());
            if (var4 instanceof Player) {
               this.damageTracker.add(var2.getUniqueId(), var1.getFinalDamage());
            }
         }
      }
   }
}
