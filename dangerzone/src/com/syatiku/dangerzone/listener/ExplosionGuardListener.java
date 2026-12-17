package com.syatiku.dangerzone.listener;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

public final class ExplosionGuardListener implements Listener {
   private final Set<UUID> pendingSources = new HashSet<>();
   private final Set<String> pendingLocations = new HashSet<>();

   public boolean explodeSafely(Location var1, float var2, Entity var3) {
      if (var1 == null) {
         return false;
      }

      World var4 = var1.getWorld();
      if (var4 == null) {
         return false;
      }

      UUID var5 = var3 == null ? null : var3.getUniqueId();
      String var6 = locationKey(var1);
      if (var5 != null) {
         this.pendingSources.add(var5);
      }

      this.pendingLocations.add(var6);

      try {
         return var4.createExplosion(var1, var2, false, false, var3);
      } finally {
         if (var5 != null) {
            this.pendingSources.remove(var5);
         }

         this.pendingLocations.remove(var6);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onEntityExplode(EntityExplodeEvent var1) {
      Entity var2 = var1.getEntity();
      boolean var3 = var2 != null && this.pendingSources.contains(var2.getUniqueId()) || this.pendingLocations.contains(locationKey(var1.getLocation()));
      if (var3) {
         var1.blockList().clear();
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onBlockExplode(BlockExplodeEvent var1) {
      if (this.pendingLocations.contains(locationKey(var1.getBlock().getLocation()))) {
         var1.blockList().clear();
      }
   }

   private static String locationKey(Location var0) {
      return var0 != null && var0.getWorld() != null
         ? var0.getWorld().getName() + ":" + var0.getBlockX() + ":" + var0.getBlockY() + ":" + var0.getBlockZ()
         : "";
   }
}
