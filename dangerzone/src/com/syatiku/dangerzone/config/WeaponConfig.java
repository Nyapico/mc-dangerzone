package com.syatiku.dangerzone.config;

import java.util.List;
import java.util.Map;

public record WeaponConfig(boolean enabled, float dropChance, Map<Integer, WeaponConfig.LevelWeapons> levels) {
   public static WeaponConfig disabled() {
      return new WeaponConfig(false, 0.0F, Map.of());
   }

   public WeaponConfig.LevelWeapons forLevel(int var1) {
      return this.levels == null ? null : this.levels.get(var1);
   }

   public record LevelWeapons(double chance, List<String> items) {
   }
}
