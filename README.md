# DangerZone

ワールドスポーンから離れるほど敵 Mob が強くなる Paper プラグイン。

対象: Paper / Purpur 1.21.8（`api-version: '1.21'`）

## 概要

- 危険度は **Mob のスポーン時に一度だけ判定して個体に焼き付ける**（PersistentDataContainer）。
  すでに強化済みの個体は設定を変えても能力が変わらない。リログ・再起動での多重適用を防ぐため
- 危険度は基準点からの**水平距離**で決まる。`interval` ブロックごとに1段階、`max-level` で頭打ち
- 危険度 4/5 の個体だけが確率で**特性**（突進・瞬間移動・自爆など13種）を持つ
- ブロックを一切壊さない・置かない（自爆特性も `ExplosionGuardListener` でブロック破壊を抑止する）

コマンドは `/danger`（現在地）/ `/danger at <x> <z>` / `/danger look` / `/danger reload`。

## ビルド

Gradle は使わない。`build.sh` が Paper API に対して `javac` を直接叩く。

```bash
bash build.sh          # → dist/DangerZone-<version>.jar
```

JDK 21 以上が必要。依存 jar は `libs/`（`.gitignore` 対象）に置く:

| jar | 入手先 |
|---|---|
| `paper-api-1.21.8-R0.1-*.jar` | https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.8-R0.1-SNAPSHOT/ |
| `adventure-api` / `adventure-key` / `adventure-text-minimessage` / `adventure-text-serializer-plain` / `adventure-text-serializer-legacy` / `examination-api` / `option` | Paper サーバーの `libraries/net/kyori/` 以下 |
| `bungeecord-chat-*.jar` | Paper サーバーの `libraries/net/md-5/` 以下 |
| `oraxen-1.216.0.jar` | サーバーの `plugins/` |

`PAPER_SERVER=/path/to/server` を指定すれば、そのサーバーの `libraries/` 一式を
クラスパスにできる（`libs/` を用意する代わりになる）。

## 変更履歴

### 1.0.1

「危険度が上がっても敵が強くなっていない」という報告を受けての調整。調べた結果、
**強化処理そのものは 1.0.0 の時点で正しく動いていた**（開発サーバーで実測して確認済み）。
体感できない理由は次の3つで、いずれも設定と表示の問題だった。

| 変更 | 内容 |
|---|---|
| 強化幅の引き上げ | 危険度1の体力が ×1.15（ゾンビ 20→23）では気付けない。×1.50〜×5.00 に変更し、危険度5でゾンビが体力100・攻撃8.3になるようにした |
| スポーンエッグを対象に追加 | `spawn-reasons` に `SPAWNER_EGG` と `COMMAND` を追加。これが無いと、危険度の高い場所でスポーンエッグや `/summon` で試しても一切強化されず、壊れているように見えた |

`SPAWNER`（スポナー）/ `BREEDING` / `SLIME_SPLIT` / `REINFORCEMENTS` は引き続き除外している。
トラップやスポナー小屋で強化個体を量産されるのを防ぐため。

強化個体の頭上に危険度を名前表示する機能も一度入れたが、見た目が邪魔だったため取り下げた。
実装は git 履歴（`NameTagService`）に残してある。

## Oraxen 連携

`weapons` で Oraxen の item ID を指定すると、危険度 4/5 の個体に武器を持たせる。
Oraxen は `softdepend` なので、未導入でも警告を出して武器付与だけスキップする。

`config.yml` の初期状態では `weapons.level-4.items` / `level-5.items` が**空リスト**なので、
武器付与は設定上そもそも発動しない。使う場合は ID を書くこと。

## このリポジトリの成り立ち

本プラグインはソースが失われており、本番サーバーで稼働していた `DangerZone-1.0.0.jar` を
逆コンパイルして復元したもの（Vineflower 1.12.0 / クロスチェックに CFR 0.152）。

復元後、逆コンパイラがジェネリクスを落とした7箇所（生の `ArrayList` / `List`）だけを
手で補い、コンパイルを通している。

**復元の正しさは、元 jar とビルド成果物の突き合わせで確認済み:**

- jar 内エントリ 49 個が一致
- 全 49 クラスのメンバシグネチャ（`javap -p`）が完全一致

バイト単位の一致は目指していない（コンパイラの都合で再現できないため）。

## 構成

```
dangerzone/
  src/com/syatiku/dangerzone/
    DangerZonePlugin.java      エントリポイント。onEnable で全配線
    DangerKeys.java            PDC の NamespacedKey
    config/                    config.yml のパース（DangerConfig が中心）
    danger/DangerLevelResolver 基準点からの距離 → 危険度
    mob/                       強化の適用（MobEnhancer）と個体の追跡
    trait/                     特性の抽選・周期処理・13種の実装
    reward/                    ドロップ・経験値の倍率、与ダメージ追跡
    weapon/WeaponService       Oraxen 武器の付与
    listener/                  スポーン・戦闘・死亡・爆発・ワールド出入り
    util/                      Entities / Msg(MiniMessage) / Numbers
  resources/
    plugin.yml
    config.yml
```
