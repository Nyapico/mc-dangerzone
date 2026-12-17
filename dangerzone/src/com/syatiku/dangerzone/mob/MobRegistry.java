package com.syatiku.dangerzone.mob;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class MobRegistry {
   private final Map<UUID, TrackedMob> mobs = new HashMap<>();

   public void register(TrackedMob var1) {
      if (var1 != null) {
         this.mobs.put(var1.id(), var1);
      }
   }

   public boolean contains(UUID var1) {
      return var1 != null && this.mobs.containsKey(var1);
   }

   public TrackedMob get(UUID var1) {
      return var1 == null ? null : this.mobs.get(var1);
   }

   public TrackedMob remove(UUID var1) {
      return var1 == null ? null : this.mobs.remove(var1);
   }

   public Map<UUID, TrackedMob> raw() {
      return this.mobs;
   }

   public Collection<TrackedMob> all() {
      return this.mobs.values();
   }

   public int size() {
      return this.mobs.size();
   }

   public void clear() {
      this.mobs.clear();
   }
}
