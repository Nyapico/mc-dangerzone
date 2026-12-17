package com.syatiku.dangerzone.listener;

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import com.syatiku.dangerzone.mob.EnhancedMob;
import com.syatiku.dangerzone.mob.MobRegistry;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.reward.DamageTracker;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public final class WorldLifecycleListener implements Listener {
   private final MobRegistry registry;
   private final DamageTracker damageTracker;

   public WorldLifecycleListener(MobRegistry var1, DamageTracker var2) {
      this.registry = var1;
      this.damageTracker = var2;
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void onAdd(EntityAddToWorldEvent var1) {
      Entity var2 = var1.getEntity();
      if (var2 instanceof LivingEntity var3) {
         if (!this.registry.contains(var2.getUniqueId())) {
            List var4 = EnhancedMob.getTraits(var2);
            if (!var4.isEmpty()) {
               int var5 = EnhancedMob.getLevel(var2);
               this.registry.register(new TrackedMob(var3, var5, var4));
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void onRemove(EntityRemoveFromWorldEvent var1) {
      this.registry.remove(var1.getEntity().getUniqueId());
      this.damageTracker.remove(var1.getEntity().getUniqueId());
   }
}
