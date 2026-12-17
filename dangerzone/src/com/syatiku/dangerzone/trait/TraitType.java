package com.syatiku.dangerzone.trait;

import java.util.Locale;

public enum TraitType {
   CHARGE("突進"),
   BLINK("瞬間移動"),
   SUMMONER("召喚"),
   VOLLEY("射撃"),
   DETONATOR("自爆"),
   LIFESTEAL("吸血"),
   THORNS("棘"),
   VENOM("毒牙"),
   CHILL("冷気オーラ"),
   DEFLECT("弾き"),
   REGENERATOR("再生"),
   ARMORED("重装"),
   BUFFER("鼓舞");

   private final String displayName;

   TraitType(String nullxx) {
      this.displayName = nullxx;
   }

   public String id() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public String displayName() {
      return this.displayName;
   }

   public static TraitType byId(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim().toUpperCase(Locale.ROOT);
      if (var1.isEmpty()) {
         return null;
      }

      for (TraitType var5 : values()) {
         if (var5.name().equals(var1)) {
            return var5;
         }
      }

      return null;
   }
}
