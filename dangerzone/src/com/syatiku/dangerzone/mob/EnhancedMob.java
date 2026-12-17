package com.syatiku.dangerzone.mob;

import com.syatiku.dangerzone.DangerKeys;
import com.syatiku.dangerzone.trait.TraitType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public final class EnhancedMob {
   private EnhancedMob() {
   }

   public static boolean isProcessed(Entity var0) {
      if (var0 == null) {
         return false;
      }

      Byte var1 = var0.getPersistentDataContainer().get(DangerKeys.PROCESSED, PersistentDataType.BYTE);
      return var1 != null && var1 == 1;
   }

   public static void markProcessed(Entity var0) {
      if (var0 != null) {
         var0.getPersistentDataContainer().set(DangerKeys.PROCESSED, PersistentDataType.BYTE, (byte)1);
      }
   }

   public static int getLevel(Entity var0) {
      if (var0 == null) {
         return 0;
      }

      Integer var1 = var0.getPersistentDataContainer().get(DangerKeys.LEVEL, PersistentDataType.INTEGER);
      return var1 == null ? 0 : var1;
   }

   public static void setLevel(Entity var0, int var1) {
      if (var0 != null) {
         var0.getPersistentDataContainer().set(DangerKeys.LEVEL, PersistentDataType.INTEGER, var1);
      }
   }

   public static List<TraitType> getTraits(Entity var0) {
      if (var0 == null) {
         return Collections.emptyList();
      }

      String var1 = var0.getPersistentDataContainer().get(DangerKeys.TRAITS, PersistentDataType.STRING);
      if (var1 != null && !var1.isBlank()) {
         ArrayList var2 = new ArrayList(3);

         for (String var6 : var1.split(",")) {
            TraitType var7 = TraitType.byId(var6);
            if (var7 != null && !var2.contains(var7)) {
               var2.add(var7);
            }
         }

         return var2;
      } else {
         return Collections.emptyList();
      }
   }

   public static void setTraits(Entity var0, List<TraitType> var1) {
      if (var0 != null) {
         StringBuilder var2 = new StringBuilder();
         if (var1 != null) {
            for (TraitType var4 : var1) {
               if (var2.length() > 0) {
                  var2.append(',');
               }

               var2.append(var4.id());
            }
         }

         var0.getPersistentDataContainer().set(DangerKeys.TRAITS, PersistentDataType.STRING, var2.toString());
      }
   }

   public static boolean hasTrait(Entity var0, TraitType var1) {
      if (var0 != null && var1 != null) {
         String var2 = var0.getPersistentDataContainer().get(DangerKeys.TRAITS, PersistentDataType.STRING);
         if (var2 != null && !var2.isBlank()) {
            for (String var6 : var2.split(",")) {
               if (var1.id().equals(var6.trim())) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isSummoned(Entity var0) {
      if (var0 == null) {
         return false;
      }

      Byte var1 = var0.getPersistentDataContainer().get(DangerKeys.SUMMONED, PersistentDataType.BYTE);
      return var1 != null && var1 == 1;
   }

   public static void markSummoned(Entity var0) {
      if (var0 != null) {
         PersistentDataContainer var1 = var0.getPersistentDataContainer();
         var1.set(DangerKeys.SUMMONED, PersistentDataType.BYTE, (byte)1);
         var1.set(DangerKeys.PROCESSED, PersistentDataType.BYTE, (byte)1);
      }
   }
}
