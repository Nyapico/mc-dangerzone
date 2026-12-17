package com.syatiku.dangerzone.listener;

import com.syatiku.dangerzone.config.DangerConfig;
import com.syatiku.dangerzone.mob.MobEnhancer;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public final class SpawnListener implements Listener {
   private final DangerConfig config;
   private final MobEnhancer enhancer;

   public SpawnListener(DangerConfig var1, MobEnhancer var2) {
      this.config = var1;
      this.enhancer = var2;
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onSpawn(CreatureSpawnEvent var1) {
      LivingEntity var2 = var1.getEntity();
      World var3 = var2.getWorld();
      if (this.config.isEnabledWorld(var3.getName())) {
         this.enhancer.enhance(var2, var1.getSpawnReason());
      }
   }
}
