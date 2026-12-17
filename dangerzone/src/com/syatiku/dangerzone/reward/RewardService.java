package com.syatiku.dangerzone.reward;

import com.syatiku.dangerzone.DangerKeys;
import com.syatiku.dangerzone.config.DangerConfig;
import com.syatiku.dangerzone.config.RewardConfig;
import com.syatiku.dangerzone.weapon.WeaponService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class RewardService {
   private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
      EquipmentSlot.HAND, EquipmentSlot.OFF_HAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   private final DangerConfig config;
   private final WeaponService weapons;

   public RewardService(DangerConfig var1, WeaponService var2) {
      this.config = var1;
      this.weapons = var2;
   }

   public void apply(EntityDeathEvent var1, int var2) {
      RewardConfig var3 = this.config.getRewards();
      this.applyExperience(var1, var3.xpMultiplier(var2));
      this.applyDropMultiplier(var1, var3.dropMultiplier(var2));
      this.applyRareDrops(var1, var3, var2);
   }

   private void applyExperience(EntityDeathEvent var1, double var2) {
      if (var2 != 1.0) {
         long var4 = Math.round(var1.getDroppedExp() * var2);
         var1.setDroppedExp((int)Math.max(0L, Math.min(2147483647L, var4)));
      }
   }

   private void applyDropMultiplier(EntityDeathEvent var1, double var2) {
      if (!(var2 <= 1.0)) {
         int var4 = (int)Math.floor(var2);
         double var5 = var2 - var4;
         boolean var7 = var5 > 0.0 && ThreadLocalRandom.current().nextDouble() < var5;
         if (var4 > 1 || var7) {
            List var8 = this.equipmentOf(var1.getEntity());

            for (ItemStack var10 : var1.getDrops()) {
               if (var10 != null && !var10.getType().isAir() && !this.isEquipment(var10, var8)) {
                  int var11 = var10.getAmount();
                  if (var11 > 0) {
                     long var12 = (long)var11 * var4;
                     if (var7) {
                        var12 += var11;
                     }

                     int var14 = Math.max(1, var10.getMaxStackSize());
                     var10.setAmount((int)Math.min(var12, var14));
                  }
               }
            }
         }
      }
   }

   private void applyRareDrops(EntityDeathEvent var1, RewardConfig var2, int var3) {
      if (var2.rareDropsEnabled()) {
         if (var3 >= 4) {
            ThreadLocalRandom var4 = ThreadLocalRandom.current();

            for (RewardConfig.RareDrop var6 : var2.rareDropsFor(var3)) {
               if (!(var4.nextDouble() >= var6.chance())) {
                  ItemStack var7;
                  if (var6.material() != null) {
                     var7 = new ItemStack(var6.material(), var6.amount());
                  } else {
                     var7 = this.weapons.resolve(var6.oraxenId());
                     if (var7 == null) {
                        continue;
                     }

                     var7.setAmount(Math.max(1, Math.min(var6.amount(), var7.getMaxStackSize())));
                  }

                  this.markLoot(var7);
                  var1.getDrops().add(var7);
               }
            }
         }
      }
   }

   private void markLoot(ItemStack var1) {
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.getPersistentDataContainer().set(DangerKeys.LOOT, PersistentDataType.BYTE, (byte)1);
         var1.setItemMeta(var2);
      }
   }

   private List<ItemStack> equipmentOf(LivingEntity var1) {
      ArrayList var2 = new ArrayList(EQUIPMENT_SLOTS.length);
      EntityEquipment var3 = var1.getEquipment();
      if (var3 == null) {
         return var2;
      }

      for (EquipmentSlot var7 : EQUIPMENT_SLOTS) {
         ItemStack var8 = var3.getItem(var7);
         if (var8 != null && !var8.getType().isAir()) {
            var2.add(var8);
         }
      }

      return var2;
   }

   private boolean isEquipment(ItemStack var1, List<ItemStack> var2) {
      for (ItemStack var4 : var2) {
         if (var4.isSimilar(var1)) {
            return true;
         }
      }

      return false;
   }
}
