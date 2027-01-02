# 更新日志

格式参考 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.1/)。版本序列：1.0.0 → 1.2.0 → 1.2.1 → 1.3.0 → 1.4.0 → 1.4.1 → 1.5.0 → 1.5.1 → 1.6.0 → 1.6.1 → 1.6.2 → 1.7.0 → 1.8.0 → 1.8.1 → 1.9.0 → 2.0.0。

**关于补档**：1.0.0～1.9.0 为补档版，按各自原版本的玩法内容重新编译发布，与原版差异仅两点——接入内置 bStats（官方单文件 `Metrics.java`，`service id 36408`，默认开启）和跨版本兼容（4 个被 1.21 改名的枚举常量改为反射探测）。每个版本都提供 5 档 jar：`-1.20.1`（api 1.20）、`-1.21.11`（api 1.21）、`-26.1.2`（api 26.1，覆盖 26.1～26.2）、`-26.3`、`-26.4.1`。

## [2.0.0] - 最新版本

大版本重构，附魔 45 条（`config.yml` 43 条 + 首次启动生成的 `enchants/bulwark.yml`、`flamebrand.yml` 两条配置化示例）。

### 新增

- **配置化附魔**：`plugins/MoreEnchantment/enchants/*.yml` 里的文件动态加载（`id` / `display` / `target` / `max-level` / `tier` / `enabled` / `description` / `actions`），改完 `/moreenchant reload` 生效，不需要重新编译；id 与内置附魔重复会跳过并后台警告
- **元素套装**：潮汐 / 烈焰 / 冰霜 / 钢铁 / 虚空五套，同一装备栏（主手、副手、四件护甲）凑够 `threshold` 条同系附魔触发乘区增益（伤害加成与减伤叠加后分别封顶 +100% / 60%），成员与数值在 `elements.*`
- **点数预算**：`settings.point-budget`，每件装备默认 25 点，按 `等级 × tier` 计费；lore 末尾追加「点数 12 / 25」，超限提示「点数超限：78 / 25，请先用砂轮剥离部分附魔」并拒绝贴书；`moreenchant.bypass.budget` 可绕过，管理命令不检查预算
- **对外 API**：`MoreEnchantmentAPI`（`ready / level / pointsUsed / pointsRemaining / enchants`）
- **存储 v2**：物品数据迁到 PDC 新结构（`v2|tidepull:3,skyrend:2`），旧格式仍可读并在玩家进服刷 lore 时自动升级（单向兼容，降级前请备份）
- **lore 实时说明**：`lore-description` + 格式模板，每条附魔下面显示当前数值
- **内置 bStats**：源码内置 bStats 官方单文件 `Metrics.java`（只改 package 行，类在 `net.yunlv.moreenchantment.telemetry`），`service id 36408`，默认开启；`telemetry.bstats.enabled: false` 可关
- 提供 1.20.1 / 1.21.11 / 26.1.2 / 26.3 / 26.4.1 五档本地编译 jar

### 实测

- 五档 jar 分别在 Paper 1.20.1 / 1.21.11 / 26.1.2 / 26.3 / 26.4.1 起服通过：`Loading server plugin MoreEnchantment v2.0.0` → `已加载 33 个自定义附魔`（1.20.1，无重锤/长矛等物品自动剔除）或 `已加载 45 个自定义附魔`（1.21.11 起）→ `bStats 统计已启用（service id 36408）`
- 另在 Paper 26.2 上实测 `-26.1.2` 档通过

## [1.9.0]（补档）

附魔 43 条。

### 变更

- 新增五条三叉戟附魔：潮涌 `tidepull`、裂空 `skyrend`、海啸 `tsunami`、深渊之牙 `abyssalfang`、海神庇护 `tritonward`
- 互斥、等级上限等逻辑收尾

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.8.1]（补档）

附魔 38 条。

### 新增

- `/unapply`：整条移除某个附魔
- `/downgrade`：把某个附魔降 N 级（低于 I 级直接移除）

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.8.0]（补档）

附魔 38 条。

### 新增

- 九个新附魔：抗爆 `blastguard`、耐久守护 `enduring`、狂怒 `frenzy`、霜箭 `frostarrow`、穿心 `heartpierce`、冲击 `impact`、多重箭 `multishot`、护盾 `shield`、回旋斩 `whirl`

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.7.0]（补档）

附魔 29 条。

### 新增

- `conflicts` 配置段与 `ConflictRules`：自定义附魔互斥、与原版附魔互斥、同类上限（`scope: ITEM` 单件 / `SET` 整套护甲）

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.6.2]（补档）

附魔 29 条。

### 修复

- 修复版

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.6.1]（补档）

附魔 29 条。

### 修复

- 修复版

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.6.0]（补档）

附魔 29 条。

### 新增

- 重锤 / 长矛线九个新附魔：余震 `aftershock`、蓄势 `momentum`、势能 `potential`、震地 `quake`、撕裂 `rend`、震荡 `shockwave`、贯穿 `skewer`、裂甲 `sunder`、突刺 `thrust`
- 新增 `FallTracker`、`Maces`（重锤落地伤害结算）

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测
- 1.20.1 服务端无重锤 / 长矛物品，自动剔除对应附魔，加载 20 条

## [1.5.1]（补档）

附魔 20 条。

### 修复

- 修复版

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.5.0]（补档）

附魔 20 条。

### 新增

- 六个新附魔：坚壁 `bastion`、流血 `bleed`、处决 `execute`、冰冻 `frost`、疾掘 `haste`、狙击 `snipe`
- 新增 `HasteTask` 定时任务

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.4.1]（补档）

附魔 14 条。

### 新增

- 新增 `Compat` 兼容层与 `/set`、`/upgrade` 指令
- 别名 `me` 改为 `mes`（避开原版 `/me` 表情指令）

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.4.0]（补档）

附魔 14 条。

### 新增

- 新增 `/refresh`：手动刷新背包物品说明

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.3.0]（补档）

附魔 14 条。

### 变更

- 无新类，数值与判定修整

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.2.1]（补档）

附魔 14 条。

### 新增

- 新增 `LoreRefreshListener` / `LoreRefresher`：进服自动重刷物品 lore

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.2.0]（补档）

附魔 14 条。

### 变更

- 内部调整，接口未变

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测

## [1.0.0]（补档）

附魔 14 条。

### 新增

- 首个版本：武器 / 护甲 / 弓 / 工具四类附魔框架，`settings` / `sources` / `enchantments` / `messages` 四段配置
- 指令 `book | apply | list | reload`，别名 `me`、`moench`
- 附魔书与铁砧贴书、三处自然获取（附魔台 / 图书管理员 / 箱子）、lore 显示

### 补档说明

- 内置 bStats（service id 36408，默认开启），五档本地编译并逐个起服实测
