package com.syatiku.dangerzone.config;

import com.syatiku.dangerzone.trait.TraitType;
import java.util.List;
import java.util.Map;
import org.bukkit.potion.PotionEffectType;

public record TraitConfig(TraitType type, boolean enabled, int weight, Map<String, Object> values, List<TraitConfig.BuffSpec> buffs) {
   public static TraitConfig disabled(TraitType var0) {
      return new TraitConfig(var0, false, 0, Map.of(), List.of());
   }

   public double getDouble(String var1, double var2) {
      if (this.values.get(var1) instanceof Number var5) {
         double var6 = var5.doubleValue();
         return !Double.isNaN(var6) && !Double.isInfinite(var6) ? var6 : var2;
      } else {
         return var2;
      }
   }

   public double getDouble(String var1, double var2, double var4, double var6) {
      double var8 = this.getDouble(var1, var2);
      if (var8 < var4) {
         return var4;
      } else {
         return var8 > var6 ? var6 : var8;
      }
   }

   public int getInt(String var1, int var2) {
      return this.values.get(var1) instanceof Number var4 ? var4.intValue() : var2;
   }

   public int getInt(String var1, int var2, int var3, int var4) {
      int var5 = this.getInt(var1, var2);
      if (var5 < var3) {
         return var3;
      } else {
         return var5 > var4 ? var4 : var5;
      }
   }

   public boolean getBoolean(String var1, boolean var2) {
      return this.values.get(var1) instanceof Boolean var4 ? var4 : var2;
   }

   public String getString(String var1, String var2) {
      return this.values.get(var1) instanceof String var4 && !var4.isBlank() ? var4 : var2;
   }

   public record BuffSpec(PotionEffectType type, int amplifier) {
   }
}
