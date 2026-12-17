package com.syatiku.dangerzone.command;

import com.syatiku.dangerzone.DangerZonePlugin;
import com.syatiku.dangerzone.config.DangerConfig;
import com.syatiku.dangerzone.danger.DangerLevelResolver;
import com.syatiku.dangerzone.mob.EnhancedMob;
import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Msg;
import com.syatiku.dangerzone.util.Numbers;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public final class DangerCommand implements TabExecutor {
   private static final String PERM_USE = "dangerzone.use";
   private static final String PERM_ADMIN = "dangerzone.admin";
   private final DangerZonePlugin plugin;
   private final DangerConfig config;
   private final DangerLevelResolver resolver;

   public DangerCommand(DangerZonePlugin var1, DangerConfig var2, DangerLevelResolver var3) {
      this.plugin = var1;
      this.config = var2;
      this.resolver = var3;
   }

   @Override
   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!var1.hasPermission("dangerzone.use")) {
         this.send(var1, "no-permission", Map.of());
         return true;
      }

      if (var4.length == 0) {
         this.handleHere(var1);
         return true;
      }

      String var5 = var4[0].toLowerCase(Locale.ROOT);
      switch (var5) {
         case "at":
            this.handleAt(var1, var4);
            break;
         case "look":
            this.handleLook(var1);
            break;
         case "reload":
            this.handleReload(var1);
            break;
         default:
            this.send(var1, "usage", Map.of());
      }

      return true;
   }

   private void handleHere(CommandSender var1) {
      if (var1 instanceof Player var2) {
         World var3 = var2.getWorld();
         if (!this.config.isEnabledWorld(var3.getName())) {
            this.send(var1, "disabled-world", Map.of());
         } else {
            this.report(var1, var3, var2.getLocation().getX(), var2.getLocation().getZ(), "current", null);
         }
      } else {
         this.send(var1, "players-only", Map.of());
      }
   }

   private void handleAt(CommandSender var1, String[] var2) {
      if (var2.length < 3) {
         this.send(var1, "usage", Map.of());
      } else {
         double var3;
         double var5;
         try {
            var3 = Double.parseDouble(var2[1]);
            var5 = Double.parseDouble(var2[2]);
         } catch (NumberFormatException var9) {
            this.send(var1, "invalid-number", Map.of());
            return;
         }

         if (!Double.isNaN(var3) && !Double.isInfinite(var3) && !Double.isNaN(var5) && !Double.isInfinite(var5)) {
            World var7 = var1 instanceof Player var8 ? var8.getWorld() : this.firstEnabledWorld();
            if (var7 != null && this.config.isEnabledWorld(var7.getName())) {
               HashMap var10 = new HashMap();
               var10.put("x", Numbers.round1(var3));
               var10.put("z", Numbers.round1(var5));
               this.report(var1, var7, var3, var5, "at", var10);
            } else {
               this.send(var1, "disabled-world", Map.of());
            }
         } else {
            this.send(var1, "invalid-number", Map.of());
         }
      }
   }

   private void handleLook(CommandSender var1) {
      if (!var1.hasPermission("dangerzone.admin")) {
         this.send(var1, "no-permission", Map.of());
      } else if (var1 instanceof Player var2) {
         if (var2.getTargetEntity(24) instanceof LivingEntity var4) {
            int var5 = EnhancedMob.getLevel(var4);
            String var6 = var4.getType().name();
            if (var5 <= 0) {
               this.send(var1, "look-vanilla", Map.of("entity", var6));
            } else {
               List<TraitType> var7 = EnhancedMob.getTraits(var4);
               StringBuilder var8 = new StringBuilder();

               for (TraitType var10 : var7) {
                  if (var8.length() > 0) {
                     var8.append(", ");
                  }

                  var8.append(var10.displayName()).append('(').append(var10.id()).append(')');
               }

               if (var8.length() == 0) {
                  var8.append("なし");
               }

               HashMap var12 = new HashMap();
               var12.put("entity", var6);
               var12.put("level", String.valueOf(var5));
               var12.put("traits", var8.toString());
               this.send(var1, "look-info", var12);
               double var13 = var4.getAttribute(Attribute.MAX_HEALTH) == null ? var4.getHealth() : var4.getAttribute(Attribute.MAX_HEALTH).getValue();
               var1.sendMessage(
                  Msg.parse(this.config.prefix() + "<gray>体力 <white>" + Numbers.round1(var4.getHealth()) + " / " + Numbers.round1(var13) + "</white>")
               );
            }
         } else {
            this.send(var1, "look-none", Map.of());
         }
      } else {
         this.send(var1, "players-only", Map.of());
      }
   }

   private void handleReload(CommandSender var1) {
      if (!var1.hasPermission("dangerzone.admin")) {
         this.send(var1, "no-permission", Map.of());
      } else {
         this.plugin.reloadEverything();
         this.send(var1, "reloaded", Map.of());
      }
   }

   private void report(CommandSender var1, World var2, double var3, double var5, String var7, Map<String, String> var8) {
      int var9 = this.resolver.resolve(var2, var3, var5);
      double var10 = this.resolver.distance(var2, var3, var5);
      HashMap var12 = new HashMap();
      if (var8 != null) {
         var12.putAll(var8);
      }

      var12.put("level", String.valueOf(var9));
      var12.put("distance", Numbers.round1(var10));
      this.send(var1, var7, var12);
      double var13 = this.resolver.remainingToNext(var2, var3, var5);
      if (var13 < 0.0) {
         this.send(var1, "max", Map.of());
      } else {
         this.send(var1, "next", Map.of("remain", Numbers.round1(var13)));
      }
   }

   private World firstEnabledWorld() {
      for (World var2 : this.plugin.getServer().getWorlds()) {
         if (this.config.isEnabledWorld(var2.getName())) {
            return var2;
         }
      }

      return null;
   }

   private void send(CommandSender var1, String var2, Map<String, String> var3) {
      Msg.send(var1, this.config.prefix(), this.config.message(var2), var3);
   }

   @Override
   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      ArrayList<String> var5 = new ArrayList<>();
      if (!var1.hasPermission("dangerzone.use")) {
         return var5;
      }

      if (var4.length == 1) {
         ArrayList<String> var10 = new ArrayList<>(List.of("at"));
         if (var1.hasPermission("dangerzone.admin")) {
            var10.add("look");
            var10.add("reload");
         }

         String var7 = var4[0].toLowerCase(Locale.ROOT);

         for (String var9 : var10) {
            if (var9.startsWith(var7)) {
               var5.add(var9);
            }
         }

         return var5;
      } else {
         if (var4[0].equalsIgnoreCase("at") && var1 instanceof Player var6) {
            if (var4.length == 2) {
               var5.add(String.valueOf(var6.getLocation().getBlockX()));
            } else if (var4.length == 3) {
               var5.add(String.valueOf(var6.getLocation().getBlockZ()));
            }
         }

         return var5;
      }
   }
}
