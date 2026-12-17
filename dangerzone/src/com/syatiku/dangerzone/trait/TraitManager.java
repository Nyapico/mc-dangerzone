package com.syatiku.dangerzone.trait;

import com.syatiku.dangerzone.config.DangerConfig;
import com.syatiku.dangerzone.config.TraitConfig;
import com.syatiku.dangerzone.listener.ExplosionGuardListener;
import com.syatiku.dangerzone.mob.MobRegistry;
import com.syatiku.dangerzone.mob.TrackedMob;
import com.syatiku.dangerzone.reward.DamageTracker;
import com.syatiku.dangerzone.trait.impl.ArmoredTrait;
import com.syatiku.dangerzone.trait.impl.BlinkTrait;
import com.syatiku.dangerzone.trait.impl.BufferTrait;
import com.syatiku.dangerzone.trait.impl.ChargeTrait;
import com.syatiku.dangerzone.trait.impl.ChillTrait;
import com.syatiku.dangerzone.trait.impl.DeflectTrait;
import com.syatiku.dangerzone.trait.impl.DetonatorTrait;
import com.syatiku.dangerzone.trait.impl.LifestealTrait;
import com.syatiku.dangerzone.trait.impl.RegeneratorTrait;
import com.syatiku.dangerzone.trait.impl.SummonerTrait;
import com.syatiku.dangerzone.trait.impl.ThornsTrait;
import com.syatiku.dangerzone.trait.impl.VenomTrait;
import com.syatiku.dangerzone.trait.impl.VolleyTrait;
import com.syatiku.dangerzone.util.Entities;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class TraitManager {
   private static final int SWEEP_INTERVAL_TICKS = 600;
   private final Plugin plugin;
   private final DangerConfig config;
   private final MobRegistry registry;
   private final DamageTracker damageTracker;
   private final Map<TraitType, Trait> impls = new EnumMap<>(TraitType.class);
   private BukkitTask task;
   private int sweepCounter = 0;

   public TraitManager(Plugin var1, DangerConfig var2, MobRegistry var3, DamageTracker var4, ExplosionGuardListener var5) {
      this.plugin = var1;
      this.config = var2;
      this.registry = var3;
      this.damageTracker = var4;
      this.register(new ChargeTrait());
      this.register(new BlinkTrait());
      this.register(new SummonerTrait());
      this.register(new VolleyTrait());
      this.register(new DetonatorTrait(var5));
      this.register(new LifestealTrait());
      this.register(new ThornsTrait());
      this.register(new VenomTrait());
      this.register(new ChillTrait());
      this.register(new DeflectTrait());
      this.register(new RegeneratorTrait());
      this.register(new ArmoredTrait(var1.getLogger()));
      this.register(new BufferTrait());
   }

   private void register(Trait var1) {
      this.impls.put(var1.type(), var1);
   }

   public Trait get(TraitType var1) {
      return this.impls.get(var1);
   }

   public void start() {
      this.stop();
      long var1 = Math.max(1, this.config.getTickInterval());
      this.task = Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 20L, var1);
   }

   public void stop() {
      if (this.task != null) {
         this.task.cancel();
         this.task = null;
      }
   }

   public void restart() {
      this.start();
   }

   private void tick() {
      int var1 = Math.max(1, this.config.getTickInterval());
      boolean var2 = this.config.isTraitsEnabled();
      double var3 = this.config.getActivationRange();
      ArrayList<TrackedMob> var5 = new ArrayList<>(this.registry.all());
      ArrayList<UUID> var6 = null;

      for (TrackedMob var8 : var5) {
         LivingEntity var9 = var8.entity();
         if (var9 != null && var9.isValid()) {
            if (var2 && Entities.hasPlayerWithin(var9, var3)) {
               var8.advance(var1);

               for (TraitType var11 : var8.traits()) {
                  Trait var12 = this.impls.get(var11);
                  if (var12 != null) {
                     TraitConfig var13 = this.config.trait(var11);
                     if (var13.enabled()) {
                        try {
                           var12.onTick(var8, var13);
                        } catch (Exception var15) {
                           this.plugin.getLogger().log(Level.WARNING, "特性 " + var11.id() + " の周期処理で例外が発生しました", var15);
                        }
                     }
                  }
               }
            }
         } else {
            if (var6 == null) {
               var6 = new ArrayList<>();
            }

            var6.add(var8.id());
         }
      }

      if (var6 != null) {
         for (UUID var17 : var6) {
            this.registry.remove(var17);
            this.damageTracker.remove(var17);
         }
      }

      this.sweepCounter += var1;
      if (this.sweepCounter >= 600) {
         this.sweepCounter = 0;
         this.damageTracker.sweep();
      }
   }

   public void dispatchApply(TrackedMob var1) {
      for (TraitType var3 : var1.traits()) {
         Trait var4 = this.impls.get(var3);
         if (var4 != null) {
            TraitConfig var5 = this.config.trait(var3);
            if (var5.enabled()) {
               try {
                  var4.onApply(var1, var5);
               } catch (Exception var7) {
                  this.plugin.getLogger().log(Level.WARNING, "特性 " + var3.id() + " の初期化で例外が発生しました", var7);
               }
            }
         }
      }
   }

   public void dispatchAttack(TrackedMob var1, LivingEntity var2, EntityDamageByEntityEvent var3) {
      for (TraitType var5 : var1.traits()) {
         Trait var6 = this.impls.get(var5);
         if (var6 != null) {
            TraitConfig var7 = this.config.trait(var5);
            if (var7.enabled()) {
               try {
                  var6.onAttack(var1, var2, var3, var7);
               } catch (Exception var9) {
                  this.plugin.getLogger().log(Level.WARNING, "特性 " + var5.id() + " の攻撃処理で例外が発生しました", var9);
               }
            }
         }
      }
   }

   public void dispatchDamaged(TrackedMob var1, Entity var2, EntityDamageByEntityEvent var3) {
      for (TraitType var5 : var1.traits()) {
         Trait var6 = this.impls.get(var5);
         if (var6 != null) {
            TraitConfig var7 = this.config.trait(var5);
            if (var7.enabled()) {
               try {
                  var6.onDamaged(var1, var2, var3, var7);
               } catch (Exception var9) {
                  this.plugin.getLogger().log(Level.WARNING, "特性 " + var5.id() + " の被弾処理で例外が発生しました", var9);
               }
            }
         }
      }
   }

   public void dispatchDeath(TrackedMob var1, EntityDeathEvent var2) {
      for (TraitType var4 : var1.traits()) {
         Trait var5 = this.impls.get(var4);
         if (var5 != null) {
            TraitConfig var6 = this.config.trait(var4);
            if (var6.enabled()) {
               try {
                  var5.onDeath(var1, var2, var6);
               } catch (Exception var8) {
                  this.plugin.getLogger().log(Level.WARNING, "特性 " + var4.id() + " の死亡処理で例外が発生しました", var8);
               }
            }
         }
      }
   }
}
