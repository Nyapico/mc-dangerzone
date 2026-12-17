package com.syatiku.dangerzone;

import com.syatiku.dangerzone.command.DangerCommand;
import com.syatiku.dangerzone.config.DangerConfig;
import com.syatiku.dangerzone.danger.DangerLevelResolver;
import com.syatiku.dangerzone.listener.CombatListener;
import com.syatiku.dangerzone.listener.DeathDropListener;
import com.syatiku.dangerzone.listener.DeathListener;
import com.syatiku.dangerzone.listener.ExplosionGuardListener;
import com.syatiku.dangerzone.listener.SigenDeathListener;
import com.syatiku.dangerzone.listener.SpawnListener;
import com.syatiku.dangerzone.listener.WorldLifecycleListener;
import com.syatiku.dangerzone.mob.MobEnhancer;
import com.syatiku.dangerzone.mob.MobRegistry;
import com.syatiku.dangerzone.reward.DamageTracker;
import com.syatiku.dangerzone.reward.RewardService;
import com.syatiku.dangerzone.trait.TraitAssigner;
import com.syatiku.dangerzone.trait.TraitManager;
import com.syatiku.dangerzone.weapon.WeaponService;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class DangerZonePlugin extends JavaPlugin {
   private DangerConfig config;
   private DangerLevelResolver resolver;
   private MobRegistry registry;
   private DamageTracker damageTracker;
   private TraitManager traitManager;
   private WeaponService weaponService;

   @Override
   public void onEnable() {
      DangerKeys.init(this);
      this.saveDefaultConfig();
      this.config = new DangerConfig(this);
      this.config.load();
      this.resolver = new DangerLevelResolver(this.config);
      this.registry = new MobRegistry();
      this.damageTracker = new DamageTracker();
      this.weaponService = new WeaponService(this.config, this.getLogger());
      this.weaponService.refresh();
      ExplosionGuardListener var1 = new ExplosionGuardListener();
      this.traitManager = new TraitManager(this, this.config, this.registry, this.damageTracker, var1);
      TraitAssigner var2 = new TraitAssigner(this.config);
      MobEnhancer var3 = new MobEnhancer(this.config, this.resolver, var2, this.traitManager, this.registry, this.weaponService);
      RewardService var4 = new RewardService(this.config, this.weaponService);
      this.getServer().getPluginManager().registerEvents(new SpawnListener(this.config, var3), this);
      this.getServer().getPluginManager().registerEvents(new WorldLifecycleListener(this.registry, this.damageTracker), this);
      this.getServer().getPluginManager().registerEvents(new CombatListener(this.registry, this.traitManager, this.damageTracker), this);
      this.getServer().getPluginManager().registerEvents(new DeathListener(this.config, this.registry, this.traitManager, var4, this.damageTracker), this);
      this.getServer().getPluginManager().registerEvents(new DeathDropListener(this), this);
      this.getServer().getPluginManager().registerEvents(new SigenDeathListener(this), this);
      this.getServer().getPluginManager().registerEvents(var1, this);
      DangerCommand var5 = new DangerCommand(this, this.config, this.resolver);
      PluginCommand var6 = this.getCommand("danger");
      if (var6 != null) {
         var6.setExecutor(var5);
         var6.setTabCompleter(var5);
      } else {
         this.getLogger().warning("plugin.yml に commands.danger がありません。コマンドを登録できませんでした。");
      }

      this.traitManager.start();
      this.getLogger()
         .info(
            "DangerZone を有効化しました（interval="
               + this.config.getInterval()
               + " / max-level="
               + this.config.getMaxLevel()
               + " / worlds="
               + this.config.getWorlds()
               + "）"
         );
   }

   @Override
   public void onDisable() {
      if (this.traitManager != null) {
         this.traitManager.stop();
      }

      if (this.registry != null) {
         this.registry.clear();
      }

      if (this.damageTracker != null) {
         this.damageTracker.clear();
      }
   }

   public void reloadEverything() {
      this.config.load();
      this.weaponService.refresh();
      this.traitManager.restart();
   }

   public DangerConfig dangerConfig() {
      return this.config;
   }

   public MobRegistry mobRegistry() {
      return this.registry;
   }
}
