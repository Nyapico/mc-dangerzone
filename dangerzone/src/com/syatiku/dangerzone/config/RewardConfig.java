package com.syatiku.dangerzone.config;

import java.util.List;
import java.util.Map;
import org.bukkit.Material;

public record RewardConfig(
   double playerDamageThreshold,
   double[] dropMultipliers,
   double[] xpMultipliers,
   boolean rareDropsEnabled,
   Map<Integer, List<RewardConfig.RareDrop>> rareDrops
) {
   public double dropMultiplier(int var1) {
      return this.dropMultipliers != null && var1 >= 0 && var1 < this.dropMultipliers.length ? this.dropMultipliers[var1] : 1.0;
   }

   public double xpMultiplier(int var1) {
      return this.xpMultipliers != null && var1 >= 0 && var1 < this.xpMultipliers.length ? this.xpMultipliers[var1] : 1.0;
   }

   public List<RewardConfig.RareDrop> rareDropsFor(int var1) {
      if (this.rareDrops == null) {
         return List.of();
      }

      List var2 = this.rareDrops.get(var1);
      return var2 == null ? List.of() : var2;
   }

   public record RareDrop(Material material, String oraxenId, int amount, double chance) {
   }
}
