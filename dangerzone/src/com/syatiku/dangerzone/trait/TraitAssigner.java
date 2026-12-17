package com.syatiku.dangerzone.trait;

import com.syatiku.dangerzone.config.DangerConfig;
import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.mob.EnhancedMob;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.entity.Entity;

public final class TraitAssigner {
   private final DangerConfig config;

   public TraitAssigner(DangerConfig var1) {
      this.config = var1;
   }

   public List<TraitType> roll(Entity var1, int var2) {
      if (!this.config.isTraitsEnabled()) {
         return Collections.emptyList();
      }

      DangerConfig.TraitRoll var3 = this.config.traitRoll(var2);
      if (var3 != null && var3.maxCount() > 0 && !(var3.chance() <= 0.0)) {
         ThreadLocalRandom var4 = ThreadLocalRandom.current();
         if (var4.nextDouble() >= var3.chance()) {
            return Collections.emptyList();
         }

         ArrayList<TraitConfig> var5 = new ArrayList<>();
         boolean var6 = EnhancedMob.isSummoned(var1);

         for (TraitConfig var8 : this.config.getTraits().values()) {
            if (var8.enabled() && var8.weight() > 0 && (!var6 || var8.type() != TraitType.SUMMONER)) {
               var5.add(var8);
            }
         }

         if (var5.isEmpty()) {
            return Collections.emptyList();
         }

         int var16 = Math.min(var3.maxCount(), var5.size());
         ArrayList var17 = new ArrayList(var16);

         for (int var9 = 0; var9 < var16; var9++) {
            int var10 = 0;

            for (TraitConfig var12 : var5) {
               var10 += var12.weight();
            }

            if (var10 <= 0) {
               break;
            }

            int var18 = var4.nextInt(var10);
            TraitConfig var19 = null;
            int var13 = 0;

            for (TraitConfig var15 : var5) {
               var13 += var15.weight();
               if (var18 < var13) {
                  var19 = var15;
                  break;
               }
            }

            if (var19 == null) {
               break;
            }

            var17.add(var19.type());
            var5.remove(var19);
            if (var5.isEmpty()) {
               break;
            }
         }

         return var17;
      } else {
         return Collections.emptyList();
      }
   }
}
