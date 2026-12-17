package com.syatiku.dangerzone.config;

public record LevelStats(double health, double damage, double speed, double armor, double toughness, double knockbackResistance, double followRange) {
   public static LevelStats identity() {
      return new LevelStats(1.0, 1.0, 1.0, 0.0, 0.0, 0.0, 1.0);
   }
}
