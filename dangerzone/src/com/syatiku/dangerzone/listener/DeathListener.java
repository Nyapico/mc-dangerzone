package com.syatiku.dangerzone.listener;

import com.syatiku.dangerzone.config.DangerConfig;
import com.syatiku.dangerzone.mob.EnhancedMob;
import com.syatiku.dangerzone.mob.MobRegistry;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.reward.DamageTracker;
import com.syatiku.dangerzone.reward.RewardService;
import com.syatiku.dangerzone.trait.TraitManager;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public final class DeathListener implements Listener {
   private final DangerConfig config;
   private final MobRegistry registry;
   private final TraitManager traits;
   private final RewardService rewards;
   private final DamageTracker damageTracker;

   public DeathListener(DangerConfig var1, MobRegistry var2, TraitManager var3, RewardService var4, DamageTracker var5) {
      this.config = var1;
      this.registry = var2;
      this.traits = var3;
      this.rewards = var4;
      this.damageTracker = var5;
   }

   @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
   public void onDeath(EntityDeathEvent var1) {
      LivingEntity var2 = var1.getEntity();
      UUID var3 = var2.getUniqueId();
      int var4 = EnhancedMob.getLevel(var2);
      if (var4 <= 0) {
         this.registry.remove(var3);
         this.damageTracker.remove(var3);
      } else {
         try {
            TrackedMob var5 = this.registry.get(var3);
            if (var5 != null) {
               this.traits.dispatchDeath(var5, var1);
            }

            double var6 = this.config.getRewards().playerDamageThreshold();
            if (this.damageTracker.meetsThreshold(var2, var6)) {
               this.rewards.apply(var1, var4);
               return;
            }
         } finally {
            this.registry.remove(var3);
            this.damageTracker.remove(var3);
         }
      }
   }
}
