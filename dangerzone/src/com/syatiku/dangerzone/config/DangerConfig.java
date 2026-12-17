package com.syatiku.dangerzone.config;

import com.syatiku.dangerzone.trait.TraitType;
import com.syatiku.dangerzone.util.Numbers;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

public final class DangerConfig {
   private static final int HARD_MAX_LEVEL = 5;
   private static final int DEFAULT_INTERVAL = 2000;
   private final JavaPlugin plugin;
   private final Logger log;
   private boolean originUseWorldSpawn = true;
   private boolean originOverrideEnabled = false;
   private double originOverrideX = 0.0;
   private double originOverrideZ = 0.0;
   private final Map<String, double[]> originCache = new HashMap<>();
   private int interval = 2000;
   private int maxLevel = 5;
   private Set<String> worlds = Set.of("world");
   private Set<EntityType> excludedTypes = EnumSet.noneOf(EntityType.class);
   private boolean excludeBaby = true;
   private Set<SpawnReason> spawnReasons = EnumSet.noneOf(SpawnReason.class);
   private Map<Integer, LevelStats> levels = new HashMap<>();
   private StatCaps caps = StatCaps.defaults();
   private boolean traitsEnabled = true;
   private int tickInterval = 10;
   private double activationRange = 48.0;
   private Map<Integer, DangerConfig.TraitRoll> traitRolls = new HashMap<>();
   private Map<TraitType, TraitConfig> traits = new EnumMap<>(TraitType.class);
   private WeaponConfig weapons = WeaponConfig.disabled();
   private RewardConfig rewards = defaultRewards();
   private Map<String, String> messages = new HashMap<>();

   public DangerConfig(JavaPlugin var1) {
      this.plugin = var1;
      this.log = var1.getLogger();
   }

   public void load() {
      this.plugin.reloadConfig();
      FileConfiguration var1 = this.plugin.getConfig();
      this.originCache.clear();
      this.loadOrigin(var1);
      this.loadDangerScale(var1);
      this.loadTargets(var1);
      this.loadLevels(var1);
      this.loadCaps(var1);
      this.loadTraits(var1);
      this.loadWeapons(var1);
      this.loadRewards(var1);
      this.loadMessages(var1);
   }

   private void loadOrigin(FileConfiguration var1) {
      this.originUseWorldSpawn = var1.getBoolean("origin.use-world-spawn", true);
      this.originOverrideEnabled = var1.getBoolean("origin.override.enabled", false);
      this.originOverrideX = var1.getDouble("origin.override.x", 0.0);
      this.originOverrideZ = var1.getDouble("origin.override.z", 0.0);
      if (Double.isNaN(this.originOverrideX) || Double.isInfinite(this.originOverrideX)) {
         this.originOverrideX = 0.0;
      }

      if (Double.isNaN(this.originOverrideZ) || Double.isInfinite(this.originOverrideZ)) {
         this.originOverrideZ = 0.0;
      }

      if (!this.originUseWorldSpawn && !this.originOverrideEnabled) {
         this.log.warning("origin.use-world-spawn と origin.override.enabled が両方 false です。ワールドスポーンを基準点にします。");
         this.originUseWorldSpawn = true;
      }
   }

   private void loadDangerScale(FileConfiguration var1) {
      int var2 = var1.getInt("interval", 2000);
      if (var2 <= 0) {
         this.log.warning("interval が " + var2 + " です（0以下は使えません）。2000 にフォールバックします。");
         var2 = 2000;
      }

      this.interval = var2;
      int var3 = var1.getInt("max-level", 5);
      if (var3 < 0 || var3 > 5) {
         this.log.warning("max-level が " + var3 + " です。0〜5 にクランプします。");
      }

      this.maxLevel = Numbers.clampInt(var3, 0, 5);
      List var4 = var1.getStringList("worlds");
      if (var4.isEmpty()) {
         this.log.warning("worlds が空です。デフォルトの [world] を使います。");
         this.worlds = Set.of("world");
      } else {
         this.worlds = new HashSet<>(var4);
      }
   }

   private void loadTargets(FileConfiguration var1) {
      EnumSet var2 = EnumSet.noneOf(EntityType.class);

      for (String var4 : var1.getStringList("targets.excluded-types")) {
         EntityType var5 = parseEnum(EntityType.class, var4);
         if (var5 == null) {
            this.log.warning("targets.excluded-types に不明な EntityType があります: " + var4 + "（この行だけ無視します）");
         } else {
            var2.add(var5);
         }
      }

      if (var2.isEmpty()) {
         for (String var9 : List.of("ENDER_DRAGON", "WITHER", "WARDEN", "ELDER_GUARDIAN")) {
            EntityType var12 = parseEnum(EntityType.class, var9);
            if (var12 != null) {
               var2.add(var12);
            }
         }
      }

      this.excludedTypes = var2;
      this.excludeBaby = var1.getBoolean("targets.exclude-baby", true);
      EnumSet var8 = EnumSet.noneOf(SpawnReason.class);

      for (String var13 : var1.getStringList("targets.spawn-reasons")) {
         SpawnReason var6 = parseEnum(SpawnReason.class, var13);
         if (var6 == null) {
            this.log.warning("targets.spawn-reasons に不明な SpawnReason があります: " + var13 + "（この行だけ無視します）");
         } else {
            var8.add(var6);
         }
      }

      if (var8.isEmpty()) {
         this.log.warning("targets.spawn-reasons が空です。NATURAL / CHUNK_GEN / PATROL / RAID / VILLAGE_INVASION を使います。");

         for (String var14 : List.of("NATURAL", "CHUNK_GEN", "PATROL", "RAID", "VILLAGE_INVASION")) {
            SpawnReason var15 = parseEnum(SpawnReason.class, var14);
            if (var15 != null) {
               var8.add(var15);
            }
         }
      }

      this.spawnReasons = var8;
   }

   private void loadLevels(FileConfiguration var1) {
      HashMap var2 = new HashMap();
      double[][] var3 = new double[][]{
         {1.15, 1.1, 1.02, 1.0, 0.0, 0.0, 1.1},
         {1.35, 1.2, 1.04, 2.0, 0.0, 0.05, 1.2},
         {1.6, 1.35, 1.06, 4.0, 1.0, 0.1, 1.3},
         {2.2, 1.6, 1.09, 6.0, 2.0, 0.2, 1.4},
         {3.0, 1.9, 1.12, 8.0, 3.0, 0.3, 1.5}
      };

      for (int var4 = 1; var4 <= 5; var4++) {
         double[] var5 = var3[var4 - 1];
         ConfigurationSection var6 = var1.getConfigurationSection("levels.level-" + var4);
         if (var6 == null) {
            var2.put(var4, new LevelStats(var5[0], var5[1], var5[2], var5[3], var5[4], var5[5], var5[6]));
         } else {
            double var7 = Numbers.safeMultiplier(var6.getDouble("health", var5[0]), var5[0]);
            double var9 = Numbers.safeMultiplier(var6.getDouble("damage", var5[1]), var5[1]);
            double var11 = Numbers.safeMultiplier(var6.getDouble("speed", var5[2]), var5[2]);
            double var13 = Numbers.nonNegative(var6.getDouble("armor", var5[3]), var5[3]);
            double var15 = Numbers.nonNegative(var6.getDouble("toughness", var5[4]), var5[4]);
            double var17 = Numbers.nonNegative(var6.getDouble("knockback-resistance", var5[5]), var5[5]);
            double var19 = Numbers.safeMultiplier(var6.getDouble("follow-range", var5[6]), var5[6]);
            var2.put(var4, new LevelStats(var7, var9, var11, var13, var15, var17, var19));
         }
      }

      this.levels = var2;
   }

   private void loadCaps(FileConfiguration var1) {
      StatCaps var2 = StatCaps.defaults();
      ConfigurationSection var3 = var1.getConfigurationSection("caps");
      if (var3 == null) {
         this.caps = var2;
      } else {
         this.caps = new StatCaps(
            Numbers.safeMultiplier(var3.getDouble("health", var2.health()), var2.health()),
            Numbers.nonNegative(var3.getDouble("damage", var2.damage()), var2.damage()),
            Numbers.safeMultiplier(var3.getDouble("speed", var2.speed()), var2.speed()),
            Numbers.nonNegative(var3.getDouble("armor", var2.armor()), var2.armor()),
            Numbers.nonNegative(var3.getDouble("toughness", var2.toughness()), var2.toughness()),
            Numbers.clamp(Numbers.nonNegative(var3.getDouble("knockback-resistance", var2.knockbackResistance()), var2.knockbackResistance()), 0.0, 1.0),
            Numbers.safeMultiplier(var3.getDouble("follow-range", var2.followRange()), var2.followRange())
         );
      }
   }

   private void loadTraits(FileConfiguration var1) {
      this.traitsEnabled = var1.getBoolean("traits.enabled", true);
      this.tickInterval = Numbers.atLeastOneTick(var1.getInt("traits.tick-interval", 10), 10);
      this.activationRange = Numbers.nonNegative(var1.getDouble("traits.activation-range", 48.0), 48.0);
      if (this.activationRange <= 0.0) {
         this.activationRange = 48.0;
      }

      HashMap var2 = new HashMap();
      var2.put(4, this.readRoll(var1, 4, 0.12, 1));
      var2.put(5, this.readRoll(var1, 5, 0.4, 2));
      this.traitRolls = var2;
      EnumMap var3 = new EnumMap<>(TraitType.class);
      ConfigurationSection var4 = var1.getConfigurationSection("traits.list");

      for (TraitType var8 : TraitType.values()) {
         ConfigurationSection var9 = var4 == null ? null : var4.getConfigurationSection(var8.id());
         if (var9 == null) {
            var3.put(var8, TraitConfig.disabled(var8));
         } else {
            boolean var10 = var9.getBoolean("enabled", true);
            int var11 = Math.max(0, var9.getInt("weight", 0));
            LinkedHashMap var12 = new LinkedHashMap();

            for (String var14 : var9.getKeys(false)) {
               if (!var14.equals("enabled") && !var14.equals("weight") && !var14.equals("buffs")) {
                  var12.put(var14, var9.get(var14));
               }
            }

            List var15 = var8 == TraitType.BUFFER ? this.readBuffs(var9) : List.of();
            var3.put(var8, new TraitConfig(var8, var10, var11, var12, var15));
         }
      }

      this.traits = var3;
   }

   private DangerConfig.TraitRoll readRoll(FileConfiguration var1, int var2, double var3, int var5) {
      double var6 = Numbers.clamp(var1.getDouble("traits.level-" + var2 + ".chance", var3), 0.0, 1.0);
      int var8 = Numbers.clampInt(var1.getInt("traits.level-" + var2 + ".max-count", var5), 0, TraitType.values().length);
      return new DangerConfig.TraitRoll(var6, var8);
   }

   private List<TraitConfig.BuffSpec> readBuffs(ConfigurationSection var1) {
      ArrayList var2 = new ArrayList();

      for (Map var4 : var1.getMapList("buffs")) {
         Object var5 = var4.get("type");
         if (var5 == null) {
            this.log.warning("traits.list.buffer.buffs に type の無い行があります（この行だけ無視します）");
         } else {
            PotionEffectType var6 = parsePotionEffect(String.valueOf(var5));
            if (var6 == null) {
               this.log.warning("traits.list.buffer.buffs に不明な PotionEffectType があります: " + var5 + "（この行だけ無視します）");
            } else {
               int var7 = 0;
               if (var4.get("amplifier") instanceof Number var9) {
                  var7 = var9.intValue();
               }

               var7 = Numbers.clampInt(var7, 0, 4);
               var2.add(new TraitConfig.BuffSpec(var6, var7));
            }
         }
      }

      if (var2.isEmpty()) {
         PotionEffectType var10 = parsePotionEffect("STRENGTH");
         PotionEffectType var11 = parsePotionEffect("SPEED");
         PotionEffectType var12 = parsePotionEffect("RESISTANCE");
         if (var10 != null) {
            var2.add(new TraitConfig.BuffSpec(var10, 0));
         }

         if (var11 != null) {
            var2.add(new TraitConfig.BuffSpec(var11, 0));
         }

         if (var12 != null) {
            var2.add(new TraitConfig.BuffSpec(var12, 0));
         }
      }

      return List.copyOf(var2);
   }

   private void loadWeapons(FileConfiguration var1) {
      boolean var2 = var1.getBoolean("weapons.enabled", true);
      float var3 = (float)Numbers.clamp(var1.getDouble("weapons.drop-chance", 0.03), 0.0, 1.0);
      HashMap var4 = new HashMap();

      for (int var5 = 4; var5 <= 5; var5++) {
         double var6 = Numbers.clamp(var1.getDouble("weapons.level-" + var5 + ".chance", var5 == 4 ? 0.25 : 0.6), 0.0, 1.0);
         ArrayList var8 = new ArrayList();

         for (String var10 : var1.getStringList("weapons.level-" + var5 + ".items")) {
            if (var10 != null && !var10.isBlank()) {
               var8.add(var10.trim());
            }
         }

         var4.put(var5, new WeaponConfig.LevelWeapons(var6, List.copyOf(var8)));
      }

      this.weapons = new WeaponConfig(var2, var3, Map.copyOf(var4));
   }

   private void loadRewards(FileConfiguration var1) {
      double var2 = Numbers.clamp(var1.getDouble("rewards.player-damage-threshold", 0.3), 0.0, 1.0);
      double[] var4 = this.readMultiplierArray(var1, "rewards.drops", new double[]{1.0, 1.15, 1.3, 1.5, 1.8, 2.2});
      double[] var5 = this.readMultiplierArray(var1, "rewards.xp", new double[]{1.0, 1.2, 1.4, 1.7, 2.1, 2.6});
      boolean var6 = var1.getBoolean("rewards.rare-drops.enabled", true);
      HashMap var7 = new HashMap();

      for (int var8 = 4; var8 <= 5; var8++) {
         var7.put(var8, this.readRareDrops(var1, "rewards.rare-drops.level-" + var8));
      }

      this.rewards = new RewardConfig(var2, var4, var5, var6, Map.copyOf(var7));
   }

   private double[] readMultiplierArray(FileConfiguration var1, String var2, double[] var3) {
      List var4 = var1.getDoubleList(var2);
      double[] var5 = Arrays.copyOf(var3, 6);
      if (var4.isEmpty()) {
         return var5;
      }

      for (int var6 = 0; var6 <= 5 && var6 < var4.size(); var6++) {
         Double var7 = (Double)var4.get(var6);
         if (var7 != null) {
            var5[var6] = Numbers.safeMultiplier(var7, var3[Math.min(var6, var3.length - 1)]);
         }
      }

      return var5;
   }

   private List<RewardConfig.RareDrop> readRareDrops(FileConfiguration var1, String var2) {
      ArrayList var3 = new ArrayList();

      for (Map var5 : var1.getMapList(var2)) {
         Object var6 = var5.get("item");
         Object var7 = var5.get("oraxen");
         String var8 = var7 == null ? null : String.valueOf(var7).trim();
         if (var8 != null && var8.isEmpty()) {
            var8 = null;
         }

         Material var9 = null;
         if (var6 != null && !String.valueOf(var6).isBlank()) {
            var9 = Material.matchMaterial(String.valueOf(var6).trim().toUpperCase(Locale.ROOT));
            if (var9 == null) {
               this.log.warning(var2 + " に不明な Material があります: " + var6 + "（この行だけ無視します）");
               continue;
            }

            if (var9.isAir()) {
               this.log.warning(var2 + " に AIR 系の Material が指定されています: " + var6 + "（この行だけ無視します）");
               continue;
            }
         }

         if (var9 == null && var8 == null) {
            this.log.warning(var2 + " に item も oraxen も指定されていない行があります（この行だけ無視します）");
         } else {
            if (var9 != null && var8 != null) {
               this.log.warning(var2 + " に item と oraxen が両方指定された行があります: " + var6 + " / " + var8 + "（item を優先します）");
               var8 = null;
            }

            int var10 = 1;
            if (var5.get("amount") instanceof Number var12) {
               var10 = var12.intValue();
            }

            var10 = Numbers.clampInt(var10, 1, 64);
            double var17 = 0.0;
            if (var5.get("chance") instanceof Number var15) {
               var17 = var15.doubleValue();
            }

            var17 = Numbers.clamp(var17, 0.0, 1.0);
            if (!(var17 <= 0.0)) {
               var3.add(new RewardConfig.RareDrop(var9, var8, var10, var17));
            }
         }
      }

      return List.copyOf(var3);
   }

   private void loadMessages(FileConfiguration var1) {
      HashMap var2 = new HashMap<>(defaultMessages());
      ConfigurationSection var3 = var1.getConfigurationSection("messages");
      if (var3 != null) {
         for (String var5 : var3.getKeys(false)) {
            String var6 = var3.getString(var5);
            if (var6 != null) {
               var2.put(var5, var6);
            }
         }
      }

      this.messages = var2;
   }


   public boolean isEnabledWorld(String var1) {
      return var1 != null && this.worlds.contains(var1);
   }

   public double[] originFor(World var1) {
      return var1 == null ? new double[]{0.0, 0.0} : this.originCache.computeIfAbsent(var1.getName(), var2 -> {
         if (this.originOverrideEnabled) {
            return new double[]{this.originOverrideX, this.originOverrideZ};
         }

         Location var3 = var1.getSpawnLocation();
         return new double[]{var3.getX(), var3.getZ()};
      });
   }

   public int getInterval() {
      return this.interval;
   }

   public int getMaxLevel() {
      return this.maxLevel;
   }

   public Set<String> getWorlds() {
      return this.worlds;
   }

   public Set<EntityType> getExcludedTypes() {
      return this.excludedTypes;
   }

   public boolean isExcludeBaby() {
      return this.excludeBaby;
   }

   public Set<SpawnReason> getAllowedSpawnReasons() {
      return this.spawnReasons;
   }

   public LevelStats levelStats(int var1) {
      LevelStats var2 = this.levels.get(var1);
      return var2 == null ? LevelStats.identity() : var2;
   }

   public StatCaps getCaps() {
      return this.caps;
   }

   public boolean isTraitsEnabled() {
      return this.traitsEnabled;
   }

   public int getTickInterval() {
      return this.tickInterval;
   }

   public double getActivationRange() {
      return this.activationRange;
   }

   public DangerConfig.TraitRoll traitRoll(int var1) {
      return this.traitRolls.get(var1);
   }

   public Map<TraitType, TraitConfig> getTraits() {
      return this.traits;
   }

   public TraitConfig trait(TraitType var1) {
      TraitConfig var2 = this.traits.get(var1);
      return var2 == null ? TraitConfig.disabled(var1) : var2;
   }

   public WeaponConfig getWeapons() {
      return this.weapons;
   }

   public RewardConfig getRewards() {
      return this.rewards;
   }

   public String message(String var1) {
      String var2 = this.messages.get(var1);
      return var2 == null ? "" : var2;
   }

   public String prefix() {
      return this.message("prefix");
   }


   private static <E extends Enum<E>> E parseEnum(Class<E> var0, String var1) {
      if (var1 == null) {
         return null;
      }

      String var2 = var1.trim().toUpperCase(Locale.ROOT);
      if (var2.isEmpty()) {
         return null;
      }

      try {
         return Enum.valueOf(var0, var2);
      } catch (IllegalArgumentException var4) {
         return null;
      }
   }

   public static PotionEffectType parsePotionEffect(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim();
      if (var1.isEmpty()) {
         return null;
      }

      try {
         PotionEffectType var2 = PotionEffectType.getByName(var1.toUpperCase(Locale.ROOT));
         if (var2 != null) {
            return var2;
         }
      } catch (RuntimeException var3) {
      }

      return null;
   }

   private static RewardConfig defaultRewards() {
      return new RewardConfig(0.3, new double[]{1.0, 1.15, 1.3, 1.5, 1.8, 2.2}, new double[]{1.0, 1.2, 1.4, 1.7, 2.1, 2.6}, false, Map.of());
   }

   private static Map<String, String> defaultMessages() {
      HashMap var0 = new HashMap();
      var0.put("prefix", "<gray>[<red>危険度<gray>]</gray> ");
      var0.put("current", "現在地の危険度: <red><level></red>（基準点から <white><distance></white> ブロック）");
      var0.put("at", "座標 <white><x>, <z></white> の危険度: <red><level></red>（基準点から <white><distance></white> ブロック）");
      var0.put("next", "次の境界まで あと <white><remain></white> ブロック");
      var0.put("max", "ここが最高危険度です");
      var0.put("disabled-world", "このワールドでは危険度は無効です");
      var0.put("reloaded", "<green>config を再読み込みしました");
      var0.put("no-permission", "<red>権限がありません");
      var0.put("players-only", "<red>このコマンドはプレイヤーのみ実行できます");
      var0.put("invalid-number", "<red>座標は数値で指定してください");
      var0.put("usage", "<gray>/danger | /danger at <x> <z> | /danger look | /danger reload");
      var0.put("look-none", "<gray>視線の先に対象のMobがいません");
      var0.put("look-vanilla", "<gray><entity> は強化されていません（危険度0）");
      var0.put("look-info", "<white><entity></white> 危険度: <red><level></red> / 特性: <yellow><traits></yellow>");
      return var0;
   }

   public record TraitRoll(double chance, int maxCount) {
   }
}
