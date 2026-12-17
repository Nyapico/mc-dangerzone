package com.syatiku.dangerzone.util;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

public final class Entities {
   private Entities() {
   }

   public static boolean isProtected(Entity var0) {
      if (var0 != null && var0.isValid()) {
         if (var0 instanceof Player var1) {
            GameMode var2 = var1.getGameMode();
            if (var2 == GameMode.CREATIVE || var2 == GameMode.SPECTATOR) {
               return true;
            }
         }

         return var0 instanceof LivingEntity var3 && var3.isDead() ? true : var0.isInvulnerable();
      } else {
         return true;
      }
   }

   public static LivingEntity resolveAttacker(Entity var0) {
      if (var0 instanceof LivingEntity var4) {
         return var4;
      } else {
         return var0 instanceof Projectile var1 && var1.getShooter() instanceof LivingEntity var3 ? var3 : null;
      }
   }

   public static boolean hasPlayerWithin(Entity var0, double var1) {
      if (var0 == null) {
         return false;
      }

      World var3 = var0.getWorld();
      if (var3 == null) {
         return false;
      }

      double var4 = var1 * var1;
      Location var6 = var0.getLocation();

      for (Player var8 : var3.getPlayers()) {
         if (var8.getGameMode() != GameMode.SPECTATOR) {
            Location var9 = var8.getLocation();
            double var10 = var9.getX() - var6.getX();
            double var12 = var9.getY() - var6.getY();
            double var14 = var9.getZ() - var6.getZ();
            if (var10 * var10 + var12 * var12 + var14 * var14 <= var4) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean isSafeDestination(Location var0) {
      if (var0 == null) {
         return false;
      } else {
         World var1 = var0.getWorld();
         if (var1 == null) {
            return false;
         } else if (var0.getY() < var1.getMinHeight() + 1 || var0.getY() > var1.getMaxHeight() - 2) {
            return false;
         } else if (!var1.isChunkLoaded(var0.getBlockX() >> 4, var0.getBlockZ() >> 4)) {
            return false;
         } else {
            Block var2 = var0.getBlock();
            Block var3 = var2.getRelative(BlockFace.UP);
            Block var4 = var2.getRelative(BlockFace.DOWN);
            if (var2.getType().isSolid() || var3.getType().isSolid()) {
               return false;
            } else if (!var2.isLiquid() && !var3.isLiquid()) {
               Material var5 = var4.getType();
               return !var5.isSolid() ? false : var5 != Material.LAVA && var5 != Material.MAGMA_BLOCK;
            } else {
               return false;
            }
         }
      }
   }
}
