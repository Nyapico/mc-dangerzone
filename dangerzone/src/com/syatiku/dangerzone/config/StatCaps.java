package com.syatiku.dangerzone.config;

public record StatCaps(double health, double damage, double speed, double armor, double toughness, double knockbackResistance, double followRange) {
   public static StatCaps defaults() {
      return new StatCaps(200.0, 30.0, 0.32, 20.0, 12.0, 0.8, 48.0);
   }
}
