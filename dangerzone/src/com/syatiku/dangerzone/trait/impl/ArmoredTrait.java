package com.syatiku.dangerzone.trait.impl;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.trait.Trait;
import com.syatiku.dangerzone.trait.TraitType;
import java.util.Locale;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class ArmoredTrait implements Trait {
   private static final String[] SUFFIXES = new String[]{"_HELMET", "_CHESTPLATE", "_LEGGINGS", "_BOOTS"};
   private static final EquipmentSlot[] SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private final Logger log;

   public ArmoredTrait(Logger var1) {
      this.log = var1;
   }

   @Override
   public TraitType type() {
      return TraitType.ARMORED;
   }

   @Override
   public void onApply(TrackedMob var1, TraitConfig var2) {
      LivingEntity var3 = var1.entity();
      EntityEquipment var4 = var3.getEquipment();
      if (var4 != null) {
         String var5 = var2.getString("material", "DIAMOND").trim().toUpperCase(Locale.ROOT);
         Material[] var6 = resolveSet(var5);
         if (var6 == null) {
            this.log.warning("traits.list.armored.material が不正です: " + var5 + "（防具一式が作れません）。DIAMOND を使います。");
            var6 = resolveSet("DIAMOND");
         }

         if (var6 != null) {
            for (int var7 = 0; var7 < SLOTS.length; var7++) {
               var4.setItem(SLOTS[var7], new ItemStack(var6[var7]));
            }

            for (EquipmentSlot var10 : SLOTS) {
               var4.setDropChance(var10, 0.0F);
            }
         }
      }
   }

   private static Material[] resolveSet(String var0) {
      Material[] var1 = new Material[SUFFIXES.length];

      for (int var2 = 0; var2 < SUFFIXES.length; var2++) {
         Material var3 = Material.matchMaterial(var0 + SUFFIXES[var2]);
         if (var3 == null) {
            return null;
         }

         var1[var2] = var3;
      }

      return var1;
   }
}
