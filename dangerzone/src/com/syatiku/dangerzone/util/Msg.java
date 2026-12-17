package com.syatiku.dangerzone.util;

import java.util.Map;
import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;

public final class Msg {
   private static final MiniMessage MM = MiniMessage.miniMessage();

   private Msg() {
   }

   public static Component parse(String var0, Map<String, String> var1) {
      String var2 = var0 == null ? "" : var0;
      if (var1 != null) {
         for (Entry var4 : var1.entrySet()) {
            var2 = var2.replace("<" + (String)var4.getKey() + ">", var4.getValue() == null ? "" : (CharSequence)var4.getValue());
         }
      }

      try {
         return MM.deserialize(var2);
      } catch (RuntimeException var5) {
         return Component.text(stripTags(var2));
      }
   }

   public static Component parse(String var0) {
      return parse(var0, null);
   }

   public static void send(CommandSender var0, String var1, String var2, Map<String, String> var3) {
      if (var0 != null) {
         String var4 = (var1 == null ? "" : var1) + (var2 == null ? "" : var2);
         var0.sendMessage(parse(var4, var3));
      }
   }

   public static String stripTags(String var0) {
      return var0 == null ? "" : var0.replaceAll("</?[^<>]{0,64}>", "");
   }
}
