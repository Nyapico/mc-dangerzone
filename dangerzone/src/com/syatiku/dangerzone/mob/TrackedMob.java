package com.syatiku.dangerzone.mob;

import com.syatiku.dangerzone.trait.TraitType;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public final class TrackedMob {
   private final UUID id;
   private final LivingEntity entity;
   private final int level;
   private final List<TraitType> traits;
   private final Map<TraitType, Integer> cooldowns = new EnumMap<>(TraitType.class);
   private int ticksSinceDamage = 1073741823;
   private int chargingTicks = 0;
   private final List<UUID> summoned = new ArrayList<>(4);

   public TrackedMob(LivingEntity var1, int var2, List<TraitType> var3) {
      this.id = var1.getUniqueId();
      this.entity = var1;
      this.level = var2;
      this.traits = List.copyOf(var3);
   }

   public UUID id() {
      return this.id;
   }

   public LivingEntity entity() {
      return this.entity;
   }

   public int level() {
      return this.level;
   }

   public List<TraitType> traits() {
      return this.traits;
   }

   public boolean has(TraitType var1) {
      return this.traits.contains(var1);
   }

   public boolean isReady(TraitType var1) {
      Integer var2 = this.cooldowns.get(var1);
      return var2 == null || var2 <= 0;
   }

   public void setCooldown(TraitType var1, int var2) {
      this.cooldowns.put(var1, Math.max(0, var2));
   }

   public void advance(int var1) {
      if (var1 > 0) {
         for (Entry var3 : this.cooldowns.entrySet()) {
            int var4 = (Integer)var3.getValue();
            if (var4 > 0) {
               var3.setValue(Math.max(0, var4 - var1));
            }
         }

         if (this.ticksSinceDamage < 1073741823) {
            this.ticksSinceDamage += var1;
         }

         if (this.chargingTicks > 0) {
            this.chargingTicks = Math.max(0, this.chargingTicks - var1);
         }
      }
   }

   public int ticksSinceDamage() {
      return this.ticksSinceDamage;
   }

   public void resetDamageTimer() {
      this.ticksSinceDamage = 0;
   }

   public boolean isCharging() {
      return this.chargingTicks > 0;
   }

   public void startCharging(int var1) {
      this.chargingTicks = Math.max(0, var1);
   }

   public void stopCharging() {
      this.chargingTicks = 0;
   }

   public void addSummon(UUID var1) {
      if (var1 != null) {
         this.summoned.add(var1);
      }
   }

   public int aliveSummons() {
      int var1 = 0;
      Iterator var2 = this.summoned.iterator();

      while (var2.hasNext()) {
         UUID var3 = (UUID)var2.next();
         Entity var4 = Bukkit.getEntity(var3);
         if (var4 != null && var4.isValid()) {
            var1++;
         } else {
            var2.remove();
         }
      }

      return var1;
   }

   public String traitsDisplay() {
      if (this.traits.isEmpty()) {
         return "なし";
      }

      StringBuilder var1 = new StringBuilder();

      for (TraitType var3 : this.traits) {
         if (var1.length() > 0) {
            var1.append(", ");
         }

         var1.append(var3.displayName()).append('(').append(var3.id()).append(')');
      }

      return var1.toString();
   }
}
