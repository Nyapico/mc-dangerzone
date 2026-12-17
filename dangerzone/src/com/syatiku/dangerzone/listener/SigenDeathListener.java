package com.syatiku.dangerzone.listener;

import com.syatiku.dangerzone.util.Msg;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Sigen（資源ワールド）専用の死亡ルール。
 *
 * 1. 死亡しても持ち物・経験値は失わない（KeepInventory 相当）
 * 2. ただし mining プラグインの「宝石」だけはインベントリから抜いて地面に落とす
 *    （PvP で奪い合えるようにする）。1.3.0 から<b>宝石ポーチの中身も対象</b>
 * 3. プレイヤーに殺された場合のみ、被害者の所持金の一部（既定 5%）を
 *    殺した側へ Vault 経由で移す
 *
 * 優先度は LOW。NationSystem の WarListener.onWarDeath（LOWEST）が先に走るので、
 * 戦争ルールの KeepInv が既に効いている死亡（getKeepInventory() == true）には
 * 一切手を出さない。
 *
 * <p><b>1.3.1: 宝石は event.getDrops() に積まない。</b> setKeepInventory(true) を立てた
 * 死亡では、サーバーは drops の中身を<b>一切スポーンさせない</b>。1.3.0 までは
 * 「インベントリから抜いて drops へ積む」形だったため、抜かれた宝石がどこにも湧かず
 * そのまま消滅していた。抜いた宝石は自前で
 * {@link World#dropItemNaturally(Location, ItemStack)} を使って死亡地点へ落とす。
 *
 * <p>自前で落とすと DeathDropListener（MONITOR）より先にアイテムが湧くため、
 * あちらの ItemSpawnEvent 方式（pendingDeaths との座標照合）では拾えない。
 * そこで延命の印（dangerzone:death_drop）はここで直接付ける。キーの綴りは
 * DeathDropListener の deathDropKey と同じでなければ延命が効かない。
 *
 * 宝石の判定は mining の PouchListener.isGem() と同じ条件を写している:
 *   Material が IRON_NUGGET で、かつ
 *   PDC mining:gem_num(INTEGER) か mining:is_server_gem(BYTE) を持つ、
 *   または CustomModelData が 1〜10（旧形式の宝石）。
 */
public final class SigenDeathListener implements Listener {
   /** mining プラグインが宝石に付ける PDC キー（MiningMain.KEY_GEM_NUM と同じ） */
   private static final NamespacedKey KEY_GEM_NUM = new NamespacedKey("mining", "gem_num");
   /** mining プラグインが宝石に付ける PDC キー（MiningMain.KEY_SERVER_GEM と同じ） */
   private static final NamespacedKey KEY_SERVER_GEM = new NamespacedKey("mining", "is_server_gem");

   /** 宝石ポーチの PDC キー（mining の PouchListener.KEY_POUCH_* と同じ） */
   private static final NamespacedKey KEY_POUCH_TIER = new NamespacedKey("mining", "pouch_tier");
   private static final NamespacedKey KEY_POUCH_MAX = new NamespacedKey("mining", "pouch_max");
   private static final NamespacedKey KEY_POUCH_STORED = new NamespacedKey("mining", "pouch_stored");
   private static final NamespacedKey KEY_POUCH_ITEMS_BIN = new NamespacedKey("mining", "pouch_items_bin");

   /** ポーチGUIの InventoryHolder のクラス名（mining の PouchListener の入れ子クラス） */
   private static final String POUCH_HOLDER_CLASS = "mining.listener.PouchListener$PouchHolder";
   /** ポーチGUIのタイトルに必ず入る文字列。holder で判定できない旧 mining 向けの保険 */
   private static final String POUCH_TITLE_MARK = "宝石ポーチ";

   private final JavaPlugin plugin;
   /**
    * 死亡ドロップの印。DeathDropListener の deathDropKey と<b>同じ綴り</b>で作る
    * （同じプラグイン＝同じ名前空間 dangerzone なので、両者の NamespacedKey は等しくなる）。
    * ここで付けておかないと、自前で落とした宝石は消滅延命の対象から漏れる。
    */
   private final NamespacedKey deathDropKey;

   public SigenDeathListener(JavaPlugin plugin) {
      this.plugin = plugin;
      this.deathDropKey = new NamespacedKey(plugin, "death_drop");
   }

   private boolean isEnabled() {
      return this.plugin.getConfig().getBoolean("sigen-death.enabled", true);
   }

   private boolean isTargetWorld(String worldName) {
      return this.plugin.getConfig().getStringList("sigen-death.worlds").contains(worldName);
   }

   @EventHandler(priority = EventPriority.LOW)
   public void onSigenDeath(PlayerDeathEvent event) {
      if (!this.isEnabled()) {
         return;
      }

      Player victim = event.getEntity();
      if (!this.isTargetWorld(victim.getWorld().getName())) {
         return;
      }

      // 戦争 KeepInv（WarListener / LOWEST）等が既に保持を決めていたら何もしない
      if (event.getKeepInventory()) {
         return;
      }

      // 持ち物・経験値を保持する。
      // KeepInventory の死亡では drops はそもそもスポーンしないが、drops を見て動く
      // 他プラグインに「全部落ちる」と誤解させないよう空にしておく。
      // ここへ宝石を積んでも地面には出ない（1.3.0 の消滅事故の原因）
      event.setKeepInventory(true);
      event.setKeepLevel(true);
      event.setDroppedExp(0);
      event.getDrops().clear();

      // 宝石だけはインベントリから抜いて、自前で死亡地点へ落とす
      if (this.plugin.getConfig().getBoolean("sigen-death.drop-gems", true)) {
         this.dropGems(victim);
      }

      // プレイヤーに殺された場合のみ、所持金の一部を移す
      Player killer = victim.getKiller();
      if (killer != null && !killer.getUniqueId().equals(victim.getUniqueId())) {
         this.transferMoney(victim, killer);
      }
   }

   /**
    * 被害者から宝石を抜いて死亡地点へ落とす。
    *
    * <p>「抜く」と「落とす」の原子性はこの2段で担保する。
    * <ol>
    *   <li>抜く側は<b>先にインベントリから消してから</b> toDrop へ入れる。
    *       つまり toDrop に入っている＝既に持ち物から消えている、が常に成り立つ（複製が起きない）</li>
    *   <li>落とす側は finally に置く。収集の途中で例外が飛んでも、
    *       そこまでに抜いた分は必ず地面へ出る（消滅が起きない）</li>
    * </ol>
    */
   private void dropGems(Player victim) {
      List<ItemStack> toDrop = new ArrayList<>();

      try {
         this.collectGems(victim, toDrop);
      } finally {
         this.spawnDrops(victim, toDrop);
      }
   }

   /**
    * メインインベントリ（36スロット）とオフハンド、続けて宝石ポーチの中身から宝石を抜き、
    * toDrop へ移す。防具スロットに宝石（鉄塊）は装備できないので見ない。
    */
   private void collectGems(Player victim, List<ItemStack> toDrop) {
      PlayerInventory inv = victim.getInventory();

      // メインインベントリ。getStorageContents() の添字はスロット番号 0〜35 と一致する
      ItemStack[] storage = inv.getStorageContents();

      for (int slot = 0; slot < storage.length; slot++) {
         ItemStack item = storage[slot];
         if (isGem(item)) {
            // 消す → 記録 の順。逆にすると、間で失敗したとき持ち物と地面の両方に残る
            inv.setItem(slot, null);
            toDrop.add(item);
         }
      }

      // オフハンド
      ItemStack offHand = inv.getItemInOffHand();
      if (isGem(offHand)) {
         inv.setItemInOffHand(null);
         toDrop.add(offHand);
      }

      if (this.plugin.getConfig().getBoolean("sigen-death.drop-pouch-gems", true)) {
         this.dropPouchGems(victim, toDrop);
      }
   }

   /**
    * 抜いた宝石を死亡地点へ落とし、DeathDropListener と同じ印を付ける。
    *
    * <p>PlayerDeathEvent はメインスレッドで発火するので、そのまま
    * {@link World#dropItemNaturally(Location, ItemStack)} を呼んでよい。
    * 落とせなかったスタックは持ち物へ戻す（消滅させない）。
    */
   private void spawnDrops(Player victim, List<ItemStack> toDrop) {
      if (toDrop.isEmpty()) {
         return;
      }

      Location loc = victim.getLocation();
      World world = loc.getWorld();
      if (world == null) {
         // 落とす先が無い。抜いたままにすると消滅するので全部戻す
         for (ItemStack stack : toDrop) {
            this.returnToInventory(victim, stack);
         }

         this.plugin.getLogger().warning("Sigen 死亡時: 死亡地点のワールドを取得できず、宝石は持ち物へ戻しました（" + victim.getName() + "）");
         return;
      }

      int spawned = 0;

      for (ItemStack stack : toDrop) {
         if (stack == null || stack.getType() == Material.AIR) {
            continue;
         }

         Item dropped;

         try {
            dropped = world.dropItemNaturally(loc, stack);
         } catch (RuntimeException e) {
            this.returnToInventory(victim, stack);
            this.plugin.getLogger().warning("Sigen 死亡時: 宝石を落とせなかったため持ち物へ戻しました（" + victim.getName() + "）: " + e);
            continue;
         }

         if (dropped == null) {
            this.returnToInventory(victim, stack);
            this.plugin.getLogger().warning("Sigen 死亡時: 宝石のドロップが生成されなかったため持ち物へ戻しました（" + victim.getName() + "）");
            continue;
         }

         spawned++;

         // ここから先の失敗は「延命の印が付かない」だけで、宝石は地面に出ている。
         // 戻すと複製になるので戻さない
         try {
            dropped.getPersistentDataContainer().set(this.deathDropKey, PersistentDataType.BYTE, (byte)1);
         } catch (RuntimeException e) {
            this.plugin.getLogger().warning("Sigen 死亡時: 宝石に延命の印を付けられませんでした（" + victim.getName() + "）: " + e);
         }
      }

      if (spawned > 0) {
         // 消滅事故の再発をログで検知できるようにする
         this.plugin.getLogger().info(
            "Sigen 死亡時: " + victim.getName() + " の宝石 " + spawned + " スタックを落としました（"
               + world.getName() + " " + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + "）"
         );
      }
   }

   /** 落とせなかった宝石を持ち物へ戻す。直前に同じ分を抜いているので、入る場所は必ずある */
   private void returnToInventory(Player victim, ItemStack stack) {
      if (stack == null || stack.getType() == Material.AIR) {
         return;
      }

      Map<Integer, ItemStack> leftover = victim.getInventory().addItem(stack);
      if (!leftover.isEmpty()) {
         this.plugin.getLogger().severe(
            "Sigen 死亡時: 宝石を持ち物へ戻せませんでした（" + victim.getName() + " / " + leftover.size() + " スタック）"
         );
      }
   }

   /**
    * 宝石ポーチ（mining の gem_pouch）の中身から宝石を抜いて toDrop へ移す。
    * ポーチ本体はプレイヤーに残る（中身だけが空になる）。
    *
    * <p>ポーチの中身は<b>アイテム側の PDC</b> mining:pouch_items_bin(BYTE_ARRAY) に
    * 「[int スロット番号][int バイト長][ItemStack.serializeAsBytes()]」の繰り返しで入っている
    * （mining の PouchListener.serializePouchItems / deserializePouchItems と同じ形式）。
    * ポーチごと保持されるため、ここで抜かないと宝石だけ奪われるルールが素通りになる。
    */
   private void dropPouchGems(Player victim, List<ItemStack> toDrop) {
      // GUI を開いたままだと、画面に出ている中身はまだポーチ本体へ書き戻されていない。
      // その状態で PDC から抜くと、GUI を閉じたときに mining 側が画面の中身を書き戻して
      // 「地面の宝石」と「ポーチの中の宝石」の両方が残る＝複製になる。
      // 先に閉じさせて書き戻させ、閉じられなければポーチには一切触らない。
      if (this.isPouchGuiOpen(victim)) {
         victim.closeInventory();

         if (this.isPouchGuiOpen(victim)) {
            this.plugin.getLogger().warning(
               "Sigen 死亡時: 宝石ポーチのGUIを閉じられなかったため、ポーチの中身には触りませんでした（" + victim.getName() + "）"
            );
            return;
         }
      }

      PlayerInventory inv = victim.getInventory();
      // getContents() は 0〜35 に加えて防具 36〜39・オフハンド 40 も含む。
      // ポーチは防具スロットには入らないが、mining 側も全スロットを見て探している
      ItemStack[] contents = inv.getContents();

      for (int slot = 0; slot < contents.length; slot++) {
         ItemStack item = contents[slot];
         if (!isPouch(item)) {
            continue;
         }

         // ポーチは1つずつしか開けない（mining 側でスタックを弾いている）。
         // 万一スタックしていたら中身がどれに属するか決められないので触らない
         if (item.getAmount() > 1) {
            this.plugin.getLogger().warning(
               "Sigen 死亡時: スタックした宝石ポーチ（" + item.getAmount() + "個）は中身に触りませんでした（" + victim.getName() + "）"
            );
            continue;
         }

         this.takeGemsFromPouch(victim, toDrop, inv, slot, item);
      }
   }

   /**
    * ポーチ1個から宝石を抜く。
    *
    * <p>「ポーチから抜く」と「toDrop へ入れる」は必ずセットで行う。片方だけ成功すると
    * 複製か消滅になるので、書き戻す中身の組み立てが最後まで通ったときだけ、
    * インベントリへの差し替え → toDrop への追加 の2文を続けて実行する。
    * 途中で読み取りに失敗した場合は<b>ポーチも toDrop も一切変更しない</b>。
    * toDrop へ入った分は呼び出し元（dropGems の finally）が必ず地面へ出す。
    */
   private void takeGemsFromPouch(Player victim, List<ItemStack> toDrop, PlayerInventory inv, int slot, ItemStack pouch) {
      List<ItemStack> taken = new ArrayList<>();
      ItemStack updated;

      try {
         // 実体を直接書き換えず、複製へ書いてから差し替える（mining 1.0.3 と同じ方針）
         updated = pouch.clone();
         ItemMeta meta = updated.getItemMeta();
         if (meta == null) {
            return;
         }

         PersistentDataContainer pdc = meta.getPersistentDataContainer();
         byte[] raw = pdc.get(KEY_POUCH_ITEMS_BIN, PersistentDataType.BYTE_ARRAY);
         if (raw == null || raw.length == 0) {
            return;
         }

         Map<Integer, ItemStack> stored = readPouchItems(raw);

         Iterator<Map.Entry<Integer, ItemStack>> it = stored.entrySet().iterator();

         while (it.hasNext()) {
            Map.Entry<Integer, ItemStack> entry = it.next();
            if (isGem(entry.getValue())) {
               taken.add(entry.getValue());
               it.remove();
            }
         }

         if (taken.isEmpty()) {
            return;
         }

         // 宝石以外（旧仕様で入っている物）は元のスロット番号のまま残す
         pdc.set(KEY_POUCH_ITEMS_BIN, PersistentDataType.BYTE_ARRAY, writePouchItems(stored));
         // 容量は宝石だけで数える決まりなので、全部抜いた時点で 0
         pdc.set(KEY_POUCH_STORED, PersistentDataType.INTEGER, 0);
         applyEmptyLore(meta, pdc);
         updated.setItemMeta(meta);
      } catch (RuntimeException e) {
         this.plugin.getLogger().warning(
            "Sigen 死亡時: 宝石ポーチの中身を読めなかったため触りませんでした（" + victim.getName() + " / slot " + slot + "）: " + e
         );
         return;
      }

      // ここから下は例外を投げない2文。中身を抜いたポーチへ差し替えてから toDrop へ渡す
      inv.setItem(slot, updated);
      toDrop.addAll(taken);
   }

   /**
    * ポーチGUI（mining の PouchListener.PouchHolder が持つインベントリ）を開いているか。
    * mining が入っていなければ holder は一致しないので常に false になる。
    */
   private boolean isPouchGuiOpen(Player victim) {
      InventoryView view = victim.getOpenInventory();
      if (view == null) {
         return false;
      }

      Inventory top = view.getTopInventory();
      InventoryHolder holder = top.getHolder();
      if (holder != null && POUCH_HOLDER_CLASS.equals(holder.getClass().getName())) {
         return true;
      }

      // holder で判定できない古い mining 向けの保険。タイトルで見る。
      // 金床で名前を変えたチェスト等が引っかかっても、閉じるだけなので害は無い
      try {
         String title = PlainTextComponentSerializer.plainText().serialize(view.title());
         return title.contains(POUCH_TITLE_MARK);
      } catch (RuntimeException e) {
         return false;
      }
   }

   /**
    * pouch_items_bin を読む。mining の deserializePouchItems と同じ並び
    * （[int index][int length][bytes] の繰り返し・ByteBuffer の既定＝ビッグエンディアン）。
    *
    * <p>mining 側は壊れていても途中まで読んだ結果を返すが、こちらは<b>途中まで読んだ結果で
    * 書き戻すと残りが消える</b>ので、少しでもおかしければ例外にして呼び出し側で中止させる。
    * スロット番号は絞り込まずそのまま持つ（tier の取り違えで範囲外の中身を捨てないため）。
    */
   private static Map<Integer, ItemStack> readPouchItems(byte[] raw) {
      Map<Integer, ItemStack> items = new LinkedHashMap<>();
      ByteBuffer buffer = ByteBuffer.wrap(raw);

      while (buffer.hasRemaining()) {
         if (buffer.remaining() < 8) {
            throw new IllegalStateException("見出し（index/length）が途中で切れている: 残り " + buffer.remaining() + " バイト");
         }

         int index = buffer.getInt();
         int length = buffer.getInt();
         if (length < 0 || length > buffer.remaining()) {
            throw new IllegalStateException("バイト長が不正: " + length + "（残り " + buffer.remaining() + " バイト）");
         }

         byte[] bytes = new byte[length];
         buffer.get(bytes);
         ItemStack item = ItemStack.deserializeBytes(bytes);
         if (item != null && item.getType() != Material.AIR) {
            items.put(index, item);
         }
      }

      return items;
   }

   /** readPouchItems の逆。mining の serializePouchItems と同じ並びで書く */
   private static byte[] writePouchItems(Map<Integer, ItemStack> items) {
      List<Integer> indices = new ArrayList<>();
      List<byte[]> blobs = new ArrayList<>();
      int totalBytes = 0;

      for (Map.Entry<Integer, ItemStack> entry : items.entrySet()) {
         ItemStack item = entry.getValue();
         if (item == null || item.getType() == Material.AIR) {
            continue;
         }

         byte[] bytes = item.serializeAsBytes();
         indices.add(entry.getKey());
         blobs.add(bytes);
         totalBytes += 8 + bytes.length;
      }

      ByteBuffer buffer = ByteBuffer.allocate(totalBytes);

      for (int i = 0; i < blobs.size(); i++) {
         buffer.putInt(indices.get(i));
         buffer.putInt(blobs.get(i).length);
         buffer.put(blobs.get(i));
      }

      return buffer.array();
   }

   /**
    * 宝石を全部抜いた後の lore を組み直す。行の並びは mining の updatePouchLore と同じで、
    * 宝石が残っていないので「内訳」の中身だけが無い状態になる。
    * lore を直さないと「容量: 192 / 192」と出たままになり、中身と食い違って見える。
    */
   private static void applyEmptyLore(ItemMeta meta, PersistentDataContainer pdc) {
      int tier = pdc.getOrDefault(KEY_POUCH_TIER, PersistentDataType.INTEGER, 1);
      int max = pdc.getOrDefault(KEY_POUCH_MAX, PersistentDataType.INTEGER, defaultMaxForTier(tier));

      List<Component> lore = new ArrayList<>();
      lore.add(Component.empty());
      lore.add(Component.text("容量: 0 / " + max, NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
      lore.add(Component.empty());
      lore.add(Component.text("内訳:", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
      lore.add(Component.empty());
      lore.add(Component.text("▶ 右クリックして専用GUIを開く", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
      meta.lore(lore);
   }

   /** tier ごとの既定容量（mining の PouchListener.defaultMaxForTier と同じ）。個別の上限は PDC が正 */
   private static int defaultMaxForTier(int tier) {
      return switch (tier) {
         case 2 -> 1152;
         case 3 -> 1728;
         default -> 192;
      };
   }

   /** 宝石ポーチかどうか。見た目のシュルカーの殻ではなく PDC で判定する（mining の isPouch と同じ） */
   private static boolean isPouch(ItemStack item) {
      if (item == null || item.getType() != Material.SHULKER_SHELL) {
         return false;
      }

      if (!item.hasItemMeta()) {
         return false;
      }

      ItemMeta meta = item.getItemMeta();
      return meta != null && meta.getPersistentDataContainer().has(KEY_POUCH_TIER, PersistentDataType.INTEGER);
   }

   /**
    * mining プラグインの宝石かどうか。mining の PouchListener.isGem() と同じ判定。
    */
   private static boolean isGem(ItemStack item) {
      if (item == null || item.getType() != Material.IRON_NUGGET) {
         return false;
      }

      if (!item.hasItemMeta()) {
         return false;
      }

      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return false;
      }

      if (meta.getPersistentDataContainer().has(KEY_GEM_NUM, PersistentDataType.INTEGER)) {
         return true;
      }

      if (meta.getPersistentDataContainer().has(KEY_SERVER_GEM, PersistentDataType.BYTE)) {
         return true;
      }

      // 旧形式の宝石（PDC が無く CustomModelData 1〜10 だけで識別されていた）
      if (meta.hasCustomModelData()) {
         int cmd = meta.getCustomModelData();
         if (cmd >= 1 && cmd <= 10) {
            return true;
         }
      }

      return false;
   }

   /**
    * 被害者の所持金 × money-share を殺した側へ移す。
    * Vault が入っていなければ黙ってスキップする（KeepInv と宝石ドロップは動く）。
    * Vault のクラスは VaultHook の中でしか参照しないので、Vault 不在でも
    * このクラス自体のロードは失敗しない。
    */
   private void transferMoney(Player victim, Player killer) {
      if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
         return;
      }

      double share = this.plugin.getConfig().getDouble("sigen-death.money-share", 0.05);
      if (share <= 0.0) {
         return;
      }

      VaultHook.transfer(this.plugin, victim, killer, share);
   }

   /**
    * Vault（Economy サービス）に触る処理をここへ隔離する。
    * このクラスは transferMoney() が「Vault プラグインが居る」と確認した後で
    * 初めてロードされる。
    */
   private static final class VaultHook {
      private VaultHook() {
      }

      static void transfer(JavaPlugin plugin, Player victim, Player killer, double share) {
         RegisteredServiceProvider<Economy> reg = Bukkit.getServicesManager().getRegistration(Economy.class);
         if (reg == null) {
            return;
         }

         Economy economy = reg.getProvider();
         // 端数は切り捨て。0円なら何もしない
         long amount = (long)Math.floor(economy.getBalance(victim) * share);
         if (amount <= 0L) {
            return;
         }

         EconomyResponse withdraw = economy.withdrawPlayer(victim, (double)amount);
         if (!withdraw.transactionSuccess()) {
            plugin.getLogger().warning("Sigen 死亡時の引き落としに失敗: " + victim.getName() + " / " + withdraw.errorMessage);
            return;
         }

         EconomyResponse deposit = economy.depositPlayer(killer, (double)amount);
         if (!deposit.transactionSuccess()) {
            // 入金に失敗したら引き落とし分を返して無かったことにする
            economy.depositPlayer(victim, (double)amount);
            plugin.getLogger().warning("Sigen 死亡時の入金に失敗（引き落としは返却済み）: " + killer.getName() + " / " + deposit.errorMessage);
            return;
         }

         victim.sendMessage(Msg.parse(
            "<gray>[<red>資源<gray>]</gray> <white>" + killer.getName() + "</white> に倒され、所持金の一部 <yellow>" + amount + "円</yellow> を奪われた……"
         ));
         killer.sendMessage(Msg.parse(
            "<gray>[<red>資源<gray>]</gray> <white>" + victim.getName() + "</white> を倒し、所持金の一部 <yellow>" + amount + "円</yellow> を奪った！"
         ));
      }
   }
}
