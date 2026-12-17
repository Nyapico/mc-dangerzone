package com.syatiku.dangerzone.trait;

import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.TrackedMob;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;

public interface Trait {
   TraitType type();

   default void onApply(TrackedMob var1, TraitConfig var2) {
   }

   default void onTick(TrackedMob var1, TraitConfig var2) {
   }

   default void onAttack(TrackedMob var1, LivingEntity var2, EntityDamageByEntityEvent var3, TraitConfig var4) {
   }

   default void onDamaged(TrackedMob var1, Entity var2, EntityDamageByEntityEvent var3, TraitConfig var4) {
   }

   default void onDeath(TrackedMob var1, EntityDeathEvent var2, TraitConfig var3) {
   }
}
