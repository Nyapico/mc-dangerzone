package com.syatiku.dangerzone.reward;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public final class DamageTracker {
   private final Map<UUID, Double> damage = new HashMap<>();

   public void add(UUID var1, double var2) {
      if (var1 != null && !(var2 <= 0.0) && !Double.isNaN(var2) && !Double.isInfinite(var2)) {
         this.damage.merge(var1, var2, Double::sum);
      }
   }

   public double get(UUID var1) {
      if (var1 == null) {
         return 0.0;
      }

      Double var2 = this.damage.get(var1);
      return var2 == null ? 0.0 : var2;
   }

   public void remove(UUID var1) {
      if (var1 != null) {
         this.damage.remove(var1);
      }
   }

   public int size() {
      return this.damage.size();
   }

   public void clear() {
      this.damage.clear();
   }

   public boolean meetsThreshold(LivingEntity var1, double var2) {
      if (var2 <= 0.0) {
         return true;
      }

      if (var1 == null) {
         return false;
      }

      AttributeInstance var4 = var1.getAttribute(Attribute.MAX_HEALTH);
      double var5 = var4 == null ? 0.0 : var4.getValue();
      if (var5 <= 0.0) {
         return true;
      }

      double var7 = this.get(var1.getUniqueId());
      return var7 / var5 >= var2;
   }

   public void sweep() {
      Iterator var1 = this.damage.entrySet().iterator();

      while (var1.hasNext()) {
         UUID var2 = (UUID)((Entry)var1.next()).getKey();
         Entity var3 = Bukkit.getEntity(var2);
         if (var3 == null || !var3.isValid()) {
            var1.remove();
         }
      }
   }
}
