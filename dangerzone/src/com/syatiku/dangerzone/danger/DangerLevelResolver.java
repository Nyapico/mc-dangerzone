package com.syatiku.dangerzone.danger;

import com.syatiku.dangerzone.config.DangerConfig;
import org.bukkit.Location;
import org.bukkit.World;

public final class DangerLevelResolver {
   private final DangerConfig config;

   public DangerLevelResolver(DangerConfig var1) {
      this.config = var1;
   }

   public int resolve(Location var1) {
      if (var1 == null) {
         return 0;
      }

      World var2 = var1.getWorld();
      return var2 != null && this.config.isEnabledWorld(var2.getName()) ? this.resolve(var2, var1.getX(), var1.getZ()) : 0;
   }

   public int resolve(World var1, double var2, double var4) {
      if (var1 != null && this.config.isEnabledWorld(var1.getName())) {
         double var6 = this.distanceSquared(var1, var2, var4);
         int var8 = this.config.getInterval();

         for (int var9 = this.config.getMaxLevel(); var9 >= 1; var9--) {
            double var10 = (double)var8 * var9;
            if (var6 >= var10 * var10) {
               return var9;
            }
         }

         return 0;
      } else {
         return 0;
      }
   }

   public double distanceSquared(World var1, double var2, double var4) {
      double[] var6 = this.config.originFor(var1);
      double var7 = var2 - var6[0];
      double var9 = var4 - var6[1];
      return var7 * var7 + var9 * var9;
   }

   public double distance(World var1, double var2, double var4) {
      return Math.sqrt(this.distanceSquared(var1, var2, var4));
   }

   public double remainingToNext(World var1, double var2, double var4) {
      int var6 = this.resolve(var1, var2, var4);
      if (var6 >= this.config.getMaxLevel()) {
         return -1.0;
      }

      double var7 = (double)this.config.getInterval() * (var6 + 1);
      double var9 = this.distance(var1, var2, var4);
      return Math.max(0.0, var7 - var9);
   }
}
