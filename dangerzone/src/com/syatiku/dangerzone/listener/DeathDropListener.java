package com.syatiku.dangerzone.listener;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * 死亡ドロップの消滅だけを1回先送りするリスナー。
 *
 * Main / Sigen は TPS 対策で item-despawn-rate を 3000tick（2分30秒）に下げているが、
 * 死亡ドロップまで2分30秒で消えるのは厳しすぎる。そこで死亡ドロップに印を付けておき、
 * 最初の ItemDespawnEvent を1回だけキャンセルする。キャンセルするとアイテムの age が
 * 0 に戻る仕様なので、3000tick 設定なら合計 6000tick ＝ ちょうど5分生きる。
 *
 * 「無期限に永久化しておいて後から消す」方式と違い、再起動やプラグイン停止でアイテムが
 * 永久に残留する事故は構造的に起きない（印が残っていても最悪もう1周延びるだけ）。
 *
 * 対象は「drops が空でない死亡」。持ち物を保持する死亡（KeepInventory）でも、
 * Sigen の死亡ルールのように宝石だけが drops に積まれているなら延命する。
 */
public final class DeathDropListener implements Listener {
   /** 死亡座標とドロップの湧き位置を同一視する距離（ブロック）の2乗 */
   private static final double MATCH_RANGE_SQ = 3.0 * 3.0;

   private final JavaPlugin plugin;
   /** 死亡ドロップの印 */
   private final NamespacedKey deathDropKey;
   /** 延命を使い切った印 */
   private final NamespacedKey extendedKey;
   /** この tick 中に起きた死亡の座標。次 tick の頭で必ず空になる */
   private final List<Location> pendingDeaths = new ArrayList<>();

   public DeathDropListener(JavaPlugin plugin) {
      this.plugin = plugin;
      this.deathDropKey = new NamespacedKey(plugin, "death_drop");
      this.extendedKey = new NamespacedKey(plugin, "extended");
   }

   private boolean isEnabled() {
      return this.plugin.getConfig().getBoolean("death-drops.extend-once", true);
   }

   private boolean isTargetWorld(String worldName) {
      return this.plugin.getConfig().getStringList("death-drops.worlds").contains(worldName);
   }

   /**
    * 死亡した座標を記録する。ドロップの ItemSpawnEvent は同 tick 中に発火するので、
    * 記録は次 tick の頭で掃除すれば取りこぼしも巻き込みもない。
    */
   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (!this.isEnabled()) {
         return;
      }

      // 1.3.0: KeepInv かどうかは見ない。drops が空でなければ印を付ける。
      // Sigen の死亡ルール（SigenDeathListener / LOW）は KeepInv にしたうえで宝石だけを
      // drops へ積むので、KeepInv を理由にここで弾くと宝石だけ延命されなかった。
      // 持ち物を保持する死亡は drops が空になるのが普通なので、この条件だけで足りる。
      if (event.getDrops().isEmpty()) {
         return;
      }

      Location loc = event.getEntity().getLocation();
      if (loc.getWorld() == null || !this.isTargetWorld(loc.getWorld().getName())) {
         return;
      }

      this.pendingDeaths.add(loc.clone());
      this.plugin.getServer().getScheduler().runTask(this.plugin, this.pendingDeaths::clear);
   }

   /** 直前に記録した死亡座標の近く（3ブロック以内）に湧いた Item を死亡ドロップとみなして印を付ける */
   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onItemSpawn(ItemSpawnEvent event) {
      if (this.pendingDeaths.isEmpty()) {
         return;
      }

      Item item = event.getEntity();
      Location loc = item.getLocation();

      for (Location death : this.pendingDeaths) {
         if (death.getWorld() != null && death.getWorld().equals(loc.getWorld()) && death.distanceSquared(loc) <= MATCH_RANGE_SQ) {
            item.getPersistentDataContainer().set(this.deathDropKey, PersistentDataType.BYTE, (byte)1);
            return;
         }
      }
   }

   /**
    * 死亡ドロップの最初の消滅だけキャンセルする。キャンセルで age が 0 に戻るため、
    * 消滅までの時間がちょうど2倍になる。同時に extended の印を付けるので、
    * 2回目の消滅はそのまま通る（ここが「1回だけ」の保証）。
    */
   @EventHandler(ignoreCancelled = true)
   public void onItemDespawn(ItemDespawnEvent event) {
      if (!this.isEnabled()) {
         return;
      }

      PersistentDataContainer pdc = event.getEntity().getPersistentDataContainer();
      if (!pdc.has(this.deathDropKey, PersistentDataType.BYTE) || pdc.has(this.extendedKey, PersistentDataType.BYTE)) {
         return;
      }

      pdc.set(this.extendedKey, PersistentDataType.BYTE, (byte)1);
      event.setCancelled(true);
   }

   /**
    * merge-radius.item が有効なサーバーではドロップ同士がマージされるので、
    * 消える側（getEntity）の印を残る側（getTarget）へ引き継ぐ。
    * extended は両方が使い切っている場合だけ残す
    * （マージのせいで延命チャンスを失って早く消える方向にはしない）。
    */
   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onItemMerge(ItemMergeEvent event) {
      PersistentDataContainer from = event.getEntity().getPersistentDataContainer();
      PersistentDataContainer to = event.getTarget().getPersistentDataContainer();
      boolean fromDrop = from.has(this.deathDropKey, PersistentDataType.BYTE);
      boolean toDrop = to.has(this.deathDropKey, PersistentDataType.BYTE);
      if (!fromDrop && !toDrop) {
         return;
      }

      to.set(this.deathDropKey, PersistentDataType.BYTE, (byte)1);
      boolean fromExtended = from.has(this.extendedKey, PersistentDataType.BYTE);
      boolean toExtended = to.has(this.extendedKey, PersistentDataType.BYTE);
      if (fromExtended && toExtended) {
         to.set(this.extendedKey, PersistentDataType.BYTE, (byte)1);
      } else {
         to.remove(this.extendedKey);
      }
   }
}
