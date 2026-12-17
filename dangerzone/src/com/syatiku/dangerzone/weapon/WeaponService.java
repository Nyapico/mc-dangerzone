package com.syatiku.dangerzone.weapon;

import com.syatiku.dangerzone.config.DangerConfig;
import com.syatiku.dangerzone.config.WeaponConfig;
import io.th0rgal.oraxen.api.OraxenItems;
import io.th0rgal.oraxen.items.ItemBuilder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public final class WeaponService {
   private final DangerConfig config;
   private final Logger log;
   private boolean oraxenPresent;
   private final Set<String> missingIds = new HashSet<>();

   public WeaponService(DangerConfig var1, Logger var2) {
      this.config = var1;
      this.log = var2;
   }

   public void refresh() {
      this.oraxenPresent = Bukkit.getPluginManager().getPlugin("Oraxen") != null;
      this.missingIds.clear();
      WeaponConfig var1 = this.config.getWeapons();
      if (var1.enabled()) {
         ArrayList<String> var2 = new ArrayList<>();

         for (int var3 = 4; var3 <= 5; var3++) {
            WeaponConfig.LevelWeapons var4 = var1.forLevel(var3);
            if (var4 != null) {
               var2.addAll(var4.items());
            }
         }

         if (!var2.isEmpty()) {
            if (!this.oraxenPresent) {
               this.log.warning("weapons に " + var2.size() + " 件の Oraxen item ID が指定されていますが、Oraxen が導入されていません。武器付与はスキップします。");
            } else {
               for (String var6 : var2) {
                  if (!this.oraxenExists(var6)) {
                     this.missingIds.add(var6);
                     this.log.warning("Oraxen に item ID が存在しません: " + var6 + "（この ID の武器付与は無効化されます）");
                  }
               }
            }
         }
      }
   }

   public boolean isOraxenPresent() {
      return this.oraxenPresent;
   }

   public ItemStack resolve(String var1) {
      if (var1 == null || var1.isBlank()) {
         return null;
      }

      if (!this.oraxenPresent) {
         return null;
      }

      if (this.missingIds.contains(var1)) {
         return null;
      }

      if (!this.oraxenExists(var1)) {
         if (this.missingIds.add(var1)) {
            this.log.warning("Oraxen に item ID が存在しません: " + var1 + "（以後この ID は無視します）");
         }

         return null;
      } else {
         ItemBuilder var2 = OraxenItems.getItemById(var1);
         return var2 == null ? null : var2.build();
      }
   }

   public void equip(LivingEntity var1, int var2) {
      WeaponConfig var3 = this.config.getWeapons();
      if (var3.enabled() && this.oraxenPresent) {
         WeaponConfig.LevelWeapons var4 = var3.forLevel(var2);
         if (var4 != null && !var4.items().isEmpty() && !(var4.chance() <= 0.0)) {
            if (!(ThreadLocalRandom.current().nextDouble() >= var4.chance())) {
               ArrayList var5 = new ArrayList(var4.items().size());

               for (String var7 : var4.items()) {
                  if (!this.missingIds.contains(var7)) {
                     var5.add(var7);
                  }
               }

               if (!var5.isEmpty()) {
                  String var9 = (String)var5.get(ThreadLocalRandom.current().nextInt(var5.size()));
                  ItemStack var10 = this.resolve(var9);
                  if (var10 != null) {
                     EntityEquipment var8 = var1.getEquipment();
                     if (var8 != null) {
                        var8.setItemInMainHand(var10);
                        var8.setItemInMainHandDropChance(var3.dropChance());
                     }
                  }
               }
            }
         }
      }
   }

   private boolean oraxenExists(String var1) {
      try {
         return OraxenItems.exists(var1);
      } catch (RuntimeException | LinkageError var3) {
         this.log.warning("Oraxen の item ID 照会に失敗しました: " + var1 + " (" + var3.getClass().getSimpleName() + ")");
         return false;
      }
   }
}
