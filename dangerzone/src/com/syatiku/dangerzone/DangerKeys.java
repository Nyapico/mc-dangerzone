package com.syatiku.dangerzone;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

public final class DangerKeys {
   public static NamespacedKey LEVEL;
   public static NamespacedKey TRAITS;
   public static NamespacedKey PROCESSED;
   public static NamespacedKey SUMMONED;
   public static NamespacedKey LOOT;

   private DangerKeys() {
   }

   public static void init(Plugin var0) {
      LEVEL = new NamespacedKey(var0, "level");
      TRAITS = new NamespacedKey(var0, "traits");
      PROCESSED = new NamespacedKey(var0, "processed");
      SUMMONED = new NamespacedKey(var0, "summoned");
      LOOT = new NamespacedKey(var0, "loot");
   }
}
