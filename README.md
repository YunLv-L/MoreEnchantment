# MoreEnchantment

[![Minecraft](https://img.shields.io/badge/Minecraft-1.20%20~%2026.4-3C8527?style=flat-square)](https://www.minecraft.net/)
[![Server](https://img.shields.io/badge/Server-Paper-blue?style=flat-square)](https://papermc.io/)
[![Version](https://img.shields.io/badge/version-2.0.0-orange?style=flat-square)](../../releases)

给 Minecraft 服务器加一层自己的附魔：**2.0.0 起为 45 条自定义附魔**，覆盖武器、护甲、弓弩、工具、重锤、三叉戟、矛七类部位；配附魔书体系、三处自然获取来源、砂轮剥离、互斥规则、lore 实时说明、五套元素套装与点数预算，全部数值写在 `config.yml` 里，改完 `/moreenchant reload` 即时生效。

> 作者：**YunLv_L** ｜ 最新版本：**2.0.0** ｜ 1.0.0～1.9.0 为按原版本内容重发的**补档**版

---

## 下载与兼容（1.20 ~ 26.4，每个版本 5 档 jar）

所有 jar 都由作者**本地按对应 Paper API 编译**并逐个起服实测通过，不用 GitHub Actions；每个版本都提供 5 档，按服务端版本挑一个即可（jar 都在 `dist/` 与对应版本的 Releases 里）：

| 适用服务端 | 文件名后缀 | 插件 `api-version` | 编译所用 Paper API | 冒烟实测服务端 |
| --- | --- | --- | --- | --- |
| 1.20.x | `-1.20.1` | `1.20` | paper-api 1.20.1 | Paper 1.20.1 |
| 1.21.x | `-1.21.11` | `1.21` | paper-api 1.21.11 | Paper 1.21.11 |
| 26.1 ~ 26.2 | `-26.1.2` | `26.1` | paper-api 26.1.2 | Paper 26.1.2、26.2 |
| 26.3 | `-26.3` | `26.3` | paper-api 26.3 | Paper 26.3 |
| 26.4.x | `-26.4.1` | `26.4` | paper-api 26.4.1 | Paper 26.4.1 |

- 每个版本的 5 档 jar 都**内置 bStats**（`service id 36408`，默认开启），日志都会打印「bStats 统计已启用（service id 36408）」，细节见第七节。
- 旧版本里 4 个被 1.21 改名的枚举常量（`Particle.TOTEM` / `VILLAGER_HAPPY` / `CRIT_MAGIC`、`Attribute.GENERIC_MAX_HEALTH`）改成了反射探测的兼容写法，其余逻辑与原版逐字节等价。
- 1.20.x 服务端没有重锤 / 长矛等新物品，插件注册时会按物品是否存在自动剔除对应附魔，因此 1.20.1 上加载的附魔数比 1.21.11 少（例：1.9.0 为 31 / 43，2.0.0 为 33 / 45），属预期行为。

## 各版本总览

下文「特性」「附魔一览」等章节描述的是 **2.0.0**；每个版本的详细变更见 [CHANGELOG.md](CHANGELOG.md) 与 [Releases](../../releases)。

| 版本 | 附魔数（1.21.11 起） | 关键变化 | 状态 |
| --- | --- | --- | --- |
| 2.0.0 | 45（43 + 2 配置化示例） | 大重构：配置化附魔 `enchants/*.yml`、五套元素套装、点数预算、对外 API、存储 v2、内置 bStats | **最新** |
| 1.9.0 | 43 | 附魔扩到 43 条：五条三叉戟附魔（潮涌 / 裂空 / 海啸 / 深渊之牙 / 海神庇护） | 补档 |
| 1.8.1 | 38 | 新增 `/unapply`、`/downgrade` | 补档 |
| 1.8.0 | 38 | 九个新附魔：抗爆、耐久守护、狂怒、霜箭、穿心、冲击、多重箭、护盾、回旋斩 | 补档 |
| 1.7.0 | 29 | 新增 `conflicts` 配置段与 `ConflictRules`：自定义互斥、原版互斥、同类上限 | 补档 |
| 1.6.2 | 29 | 修复版 | 补档 |
| 1.6.1 | 29 | 修复版 | 补档 |
| 1.6.0 | 29 | 九个新附魔（重锤 / 长矛线）、`FallTracker`、`Maces`；附魔扩到 29 条 | 补档 |
| 1.5.1 | 20 | 修复版 | 补档 |
| 1.5.0 | 20 | 六个新附魔：坚壁、流血、处决、冰冻、疾掘、狙击；`HasteTask` | 补档 |
| 1.4.1 | 14 | 新增 `Compat` 兼容层与 `/set`、`/upgrade`；别名 `me` 改为 `mes` | 补档 |
| 1.4.0 | 14 | 新增 `/refresh`：手动刷新背包物品说明 | 补档 |
| 1.3.0 | 14 | 无新类，数值与判定修整 | 补档 |
| 1.2.1 | 14 | 新增 `LoreRefreshListener` / `LoreRefresher`：进服自动重刷物品 lore | 补档 |
| 1.2.0 | 14 | 内部调整，接口未变 | 补档 |
| 1.0.0 | 14 | 首版框架：`settings` / `sources` / `enchantments` / `messages` 四段配置；指令 `book\|apply\|list\|reload`；别名 `me, moench` | 补档 |

---

## 一、特性

- **45 条自定义附魔**：武器 9（含 1 条配置化示例）、护甲 7（含 1 条示例）、弓弩 5、工具 7、重锤 7、三叉戟 5、矛 5，走 PDC 存储，不占用原版附魔位
- **附魔书体系**：铁砧里把书贴到物品上，或副手持书、主手放目标物品潜行右键直接应用；铁砧经验默认 0，不出现「过于昂贵」
- **三处自然获取**：附魔台追加、图书管理员交易替换、自然箱子追加，概率与等级上限分别可调
- **砂轮剥离**：原版砂轮不认识这类附魔，插件自己识别并按配置退书
- **互斥规则**：同类互斥 + 原版互斥默认表，可用 `/mes conflicts` 查看、在 `conflicts:` 里追加或移除
- **元素套装**：潮汐 / 烈焰 / 冰霜 / 钢铁 / 虚空五套，同一装备栏凑够同系附魔条数触发乘区增益
- **点数预算**：每件装备默认 25 点，lore 末尾显示当前占用，超限拒绝贴书
- **配置化附魔**：`enchants/*.yml` 动态加载，改完 `/mes reload` 生效，不用重编译
- **内置 bStats**：源码内置 bStats 官方单文件 `Metrics.java`（只改 package 行），service id 36408，默认开启
- **lore 实时说明**：附魔名 + 等级 + 随等级变化的数值说明，格式可配置，可整体关闭
- **热重载**：`/moreenchant reload` 重读配置，数值立即生效
- **等级上限权限**：`moreenchant.maxlevel.<N>` 控制 `book/apply/set/upgrade` 能到几级

## 二、附魔一览

下表数值按 `config.yml` 默认参数、**最高等级**计算；每条附魔的效果都是「每级参数 × 等级」。带 * 的是 `enchants/*.yml` 里的配置化示例，不是写死在 `config.yml` 里的。

### 武器

| 附魔 | ID | 最高等级 | 效果（默认满级） |
| --- | --- | --- | --- |
| 吸血 | `lifesteal` | V | 造成伤害的 40% 转化为自身生命值 |
| 暴击 | `crit` | V | 40% 概率造成 1.8 倍伤害 |
| 雷霆 | `thunder` | V | 50% 概率召唤落雷并附加 15.0 点魔法伤害 |
| 剧毒 | `poison` | V | 60% 概率使目标中毒 8 秒（等级 5） |
| 冰冻 | `frost` | V | 60% 概率使目标减速 5.5 秒（缓慢 III） |
| 流血 | `bleed` | V | 40% 概率使目标流血 3.0 秒，每跳 1.5 点真实伤害 |
| 处决 | `execute` | V | 目标生命低于 30% 时，伤害 +50% |
| 狂怒 | `frenzy` | V | 自身生命低于 50% 时，伤害 +40% |
| 烈焰烙印 * | `flamebrand` | V | 命中时灼烧目标：额外伤害 +7.5，点燃 10 秒 |

### 护甲

| 附魔 | ID | 最高等级 | 效果（默认满级） |
| --- | --- | --- | --- |
| 闪避 | `dodge` | V | 30% 概率完全闪避本次伤害 |
| 荆棘反伤 | `reflect` | V | 受到伤害的 15% 反弹给攻击者 |
| 守护天使 | `guardian` | I | 致命伤害时免死并保留 1 点生命，冷却 300 秒 |
| 坚壁 | `bastion` | V | 受到的伤害 -15% |
| 护盾 | `shield` | V | 受击后获得 12 点伤害吸收，持续 5.0 秒（冷却 8 秒） |
| 抗爆 | `blastguard` | V | 爆炸 / 弹射物 / 摔落伤害 -60% |
| 磐石护壁 * | `bulwark` | V | 受击时硬化护甲：受伤 -10%，30% 概率不掉耐久 |

### 弓弩

| 附魔 | ID | 最高等级 | 效果（默认满级） |
| --- | --- | --- | --- |
| 爆裂箭 | `explosive` | V | 箭矢命中时产生威力 3.0 的爆炸（不破坏方块） |
| 追踪箭 | `homing` | V | 箭矢自动追踪 14 格内最近的目标（转向强度 30%），不追踪自己与自己的宠物 |
| 狙击 | `snipe` | V | 8 格外命中，伤害 +40% |
| 多重箭 | `multishot` | III | 一次额外射出 2 支箭（每支 70% 伤害） |
| 霜箭 | `frostarrow` | V | 90% 概率使目标减速 4.5 秒 |

### 工具

| 附魔 | ID | 最高等级 | 效果（默认满级） |
| --- | --- | --- | --- |
| 连锁挖掘 | `chainmine` | V | 破坏矿石/原木时连带破坏 40 个相邻同种方块 |
| 自动熔炼 | `autosmelt` | I | 方块掉落物自动按熔炉配方熔炼（如铁矿→铁锭、原木→木炭） |
| 心灵感应 | `telepathy` | I | 方块掉落物直接进入背包，背包满时掉落原地 |
| 经验加成 | `expboost` | V | 获得的经验 +100% |
| 幸运矿工 | `fortune` | V | 每份掉落物有 50% 概率翻倍 |
| 疾掘 | `haste` | V | 手持时持续获得 haste III（挖掘加速） |
| 耐久守护 | `enduring` | III | 66% 概率免除本次耐久消耗 |

### 重锤

| 附魔 | ID | 最高等级 | 效果（默认满级） |
| --- | --- | --- | --- |
| 震地 | `quake` | V | 下落砸击命中时，对落点 3.0 格内其他生物造成 7.5 点伤害 |
| 裂甲 | `sunder` | V | 按目标护甲值的 20% 追加伤害（最多 6.0 点） |
| 震荡 | `shockwave` | V | 命中额外击退（强度 0.50），并使目标短暂减速 |
| 余震 | `aftershock` | V | 砸击命中后，目标缓慢 III + 虚弱 II，持续 5.5 秒 |
| 蓄势 | `momentum` | V | 连续命中同一目标，每层伤害 +25%（最多 5 层） |
| 势能 | `potential` | V | 砸击时每下落 1 格伤害 +25%（上限 +100%） |
| 冲击 | `impact` | III | 砸击时把 4.0 格内其他生物震开（力度 1.8，不造成伤害） |

### 三叉戟

| 附魔 | ID | 最高等级 | 效果（默认满级） |
| --- | --- | --- | --- |
| 潮涌 | `tidepull` | V | 投掷命中把目标拽向自己 1.6 格，并附加 3.0 点拉拽伤害 |
| 裂空 | `skyrend` | V | 投掷飞行速度 +35%，每飞 1 格伤害 +10%（上限 80%） |
| 海啸 | `tsunami` | V | 投掷落点掀起水浪，4.0 格内最多 6 个生物受到 8.0 点伤害并被推开 |
| 深渊之牙 | `abyssalfang` | V | 命中时无视目标 40% 的护甲减伤（近战与投掷均生效） |
| 海神庇护 | `tritonward` | V | 手持三叉戟时受到伤害 -15%，水中或雨中 -30%，并把 2.5 点伤害反弹给近战攻击者 |

### 矛

| 附魔 | ID | 最高等级 | 效果（默认满级） |
| --- | --- | --- | --- |
| 突刺 | `thrust` | V | 冲刺命中时伤害 +40% |
| 贯穿 | `skewer` | V | 命中后对目标身后 4.0 格内最近的另一只生物造成 50% 伤害 |
| 撕裂 | `rend` | V | 命中使目标护甲 -5.0，持续 5.0 秒 |
| 回旋斩 | `whirl` | V | 命中时对 3.0 格内最多 3 个其他生物造成 75% 伤害 |
| 穿心 | `heartpierce` | V | 对满血目标的命中伤害 +40% |

## 三、附魔书与获取

**贴书方式**

- 铁砧：书与物品分放两格即可合成，经验消耗由 `settings.anvil-level-cost` 决定，默认 0（免费）
- 快捷方式：**副手持附魔书、主手放目标物品**，潜行右键直接应用；是否消耗书由 `settings.consume-book-on-interact` 控制（默认消耗，书为 1 本时清空副手）
- 目标物品类型不匹配、附魔已达最高等级、或与现有附魔互斥时会被拒绝并提示

**自然获取**

| 来源 | 配置键 | 默认概率 | 说明 |
| --- | --- | --- | --- |
| 附魔台 | `sources.enchanting-table` | 25% | 附魔完成后额外附加一条自定义附魔，默认最高 I 级 |
| 图书管理员 | `sources.villager-trade` | 20% | 生成新交易时替换为自定义附魔书，价格区间 8–32 |
| 箱子战利品 | `sources.chest-loot` | 10% | 自然生成的箱子里追加一本附魔书 |

**砂轮**：放入带自定义附魔的物品即可剥离，`settings.grindstone-returns-books: true` 时把附魔书退还给玩家。

## 四、元素套装

同一件装备栏（主手、副手、四件护甲）里凑够 `threshold` 条同系附魔即触发，增益按乘区叠加（伤害加成封顶 +100%，减伤封顶 60%）。配置在 `elements:` 段。

| 套装 | 成员附魔 | 触发条数 | 伤害加成 | 减伤 |
| --- | --- | --- | --- | --- |
| 潮汐 `tide` | tidepull / tsunami / tritonward / abyssalfang | 3 | +10% | 8% |
| 烈焰 `fire` | thunder / explosive / frenzy / haste | 3 | +12% | 0 |
| 冰霜 `frost` | frost / frostarrow / aftershock / enduring | 3 | +5% | 10% |
| 钢铁 `steel` | bastion / shield / blastguard / reflect / dodge | 3 | 0 | 12% |
| 虚空 `void` | execute / bleed / lifesteal / poison / whirl | 4 | +15% | 0 |

`elements.enabled: false` 整体关闭。

## 五、点数预算

- `settings.point-budget.enabled` 默认开，`max-points` 默认 25
- 每级消耗 = 该附魔的 `tier` 点（默认 3 点），一件装备上所有附魔的 `等级 × tier` 求和
- lore 末尾会追加一行「点数 12 / 25」（`settings.lore-points` 控制）
- 超限时拒绝应用并提示「点数超限：78 / 25，请先用砂轮剥离部分附魔」，附魔书不消耗
- `moreenchant.bypass.budget` 权限（默认 OP）可绕过；`/mes apply` 等管理命令不做预算检查

## 六、配置化附魔

`plugins/MoreEnchantment/enchants/*.yml` 里的每个文件描述一条附魔，首次启动自动生成两条示例（`bulwark.yml`、`flamebrand.yml`）：

```yaml
id: flamebrand
display: "&c烈焰烙印"
target: WEAPON          # WEAPON / ARMOR / BOW / TOOL / ...
max-level: 5
tier: 3
enabled: true
description: "命中时灼烧目标"
actions:
  ignite:
    seconds-per-level: 2
```

改完执行 `/moreenchant reload` 生效，不需要重编译；删掉文件即移除。

## 七、bStats 内置统计（全版本内置）

源码里内置了 bStats 官方单文件版 `Metrics.java`（`https://github.com/Bastian/bStats-Metrics/blob/single-file/bukkit/Metrics.java`），按官方「Copy & paste」流程只把 `package org.bstats.bukkit;` 一行改成 `package net.yunlv.moreenchantment.telemetry;`，其余一字未改（jar 内不含 `org/bstats` 类，也不存在 `bstats.relocatecheck` 之类的绕过）。**不需要**另装 bStats 插件，上报的开关文件由 Metrics 自己写到 `plugins/bStats/config.yml`。

插件已在 bStats 注册（`MoreEnchantment`，作者 `YunLv_L`，类型 Bukkit），`service id` 为 `36408`，1.0.0～2.0.0 的每一档 jar 默认开启：

```yaml
telemetry:
  bstats:
    enabled: true
    service-id: 36408
```

启动日志出现「bStats 统计已启用（service id 36408）」即为生效。不想上报就把 `enabled` 改回 `false`，重启生效。

上报内容只有插件版本、服务端实现与版本、MC 版本、Java 版本、在线人数，以及附魔数量、点数预算开关、元素套装开关三张饼图，不含 IP、不收集玩家名。

## 八、配置结构

首次启动生成 `plugins/MoreEnchantment/config.yml`：

```yaml
settings:        # lore 前缀/说明格式、贴书是否消耗、铁砧经验、砂轮、点数预算 lore 与上限
sources:         # 附魔台 / 村民交易 / 箱子战利品的概率与等级上限
enchantments:    # 43 条附魔的开关与数值（数值 = 每级参数 × 等级）
messages:        # 全部提示文本，支持 & 颜色码
conflicts:       # 互斥规则：remove 移除默认、custom/vanilla 追加、groups 同类上限
elements:        # 五套元素套装：members / threshold / damage-multiplier / damage-reduction
telemetry:       # bStats：enabled / service-id
```

另有 `plugins/MoreEnchantment/enchants/*.yml`（配置化附魔）与 `data.yml`（内部数据）。

## 九、指令与权限

主指令 `/moreenchant`，别名 `/mes`、`/moench`。`list` 与 `refresh` 默认所有人可用，其余按权限节点控制。

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/mes list` | 列出全部附魔、适用部位与最高等级数值 | `moreenchant.command.list`（默认 true） |
| `/mes book <附魔> [等级] [玩家]` | 给自己或指定玩家发附魔书 | `moreenchant.command.book` / `.book.others` |
| `/mes apply <附魔> [等级]` | 把附魔直接写到主手物品 | `moreenchant.command.apply` |
| `/mes set <附魔> <等级> [玩家]` | 把物品上某个附魔改成指定等级（可升可降） | `moreenchant.command.set` / `.others` |
| `/mes upgrade <附魔> [级数] [玩家]` | 把某个附魔连升 N 级 | `moreenchant.command.upgrade` / `.others` |
| `/mes unapply <附魔> [玩家]` | 整条移除某个附魔 | `moreenchant.command.unapply` / `.others` |
| `/mes downgrade <附魔> <级数> [玩家]` | 把某个附魔降 N 级（低于 I 级直接移除） | `moreenchant.command.downgrade` / `.others` |
| `/mes refresh [玩家\|all]` | 重刷已有物品的附魔说明 | `moreenchant.command.refresh`（默认 true）/ `.others` / `.all` |
| `/mes reload` | 重载 config.yml | `moreenchant.command.reload` |
| `/mes conflicts` | 查看当前生效的互斥规则 | 同管理组 |

等级上限：`moreenchant.maxlevel.1` ~ `moreenchant.maxlevel.5`，取玩家拥有的最大 n；`moreenchant.admin` 是汇总节点（全部指令 + V 级上限），默认 OP。

```text
/lp group admin permission set moreenchant.admin true
```

## 十、安装

1. 按服务端版本挑 jar（见开头「下载与兼容」表），例如 Paper 1.21.11 选 `MoreEnchantment-2.0.0-1.21.11.jar`，Paper 26.4.1 选 `MoreEnchantment-2.0.0-26.4.1.jar`
2. 放进 `plugins/` 后启动一次，生成 `plugins/MoreEnchantment/config.yml`（2.0.0 还会生成 `enchants/*.yml` 两条示例）
3. 按需修改后执行 `/moreenchant reload`；升级到 2.0.0 可直接替换旧 jar，配置与旧物品数据自动兼容（存储 v2 单向兼容，降级前请备份）

## 十一、构建

仓库按版本逐个提交，**每个 tag（`v1.0.0` ~ `v2.0.0`）都包含该版本的完整源码与成品 jar**，不使用 GitHub Actions。项目结构：

```
pom.xml                                     Maven 构建配置（默认 Paper 1.21.11 API / Java 21）
src/main/java/net/yunlv/moreenchantment/    该版本全部 Java 源码
  telemetry/Metrics.java                    bStats 官方单文件版（只改了 package 行）
  telemetry/BStats.java                     bStats 启动入口（读 telemetry.bstats 配置）
src/main/resources/plugin.yml               插件描述与指令、权限
src/main/resources/config.yml               默认配置
dist/MoreEnchantment-<版本>-<档位>.jar      该版本五档成品 jar
```

从源码构建：

```bash
git checkout v2.0.0        # 或任意历史版本
mvn -q package             # 默认按 Paper 1.21.11 API / Java 21 编译，产物在 target/
```

发布用的五档 jar 由作者本地逐个切换 Paper API 编译同一个源码树，只改 `plugin.yml` 的 `api-version`，源码本身不变，并在对应版本的真实 Paper 服务端起服验证（版本号、附魔数量、bStats 启用日志逐项核对）：

| 档位后缀 | 编译用 Paper API | 写入 plugin.yml 的 api-version | JDK |
| --- | --- | --- | --- |
| `-1.20.1` | paper-api 1.20.1 | `1.20` | 21 |
| `-1.21.11` | paper-api 1.21.11 | `1.21` | 21 |
| `-26.1.2` | paper-api 26.1.2 | `26.1` | 25 |
| `-26.3` | paper-api 26.3 | `26.3` | 25 |
| `-26.4.1` | paper-api 26.4.1 | `26.4` | 25 |

1.0.0～1.9.0 的补档源码以原发行 jar 反编译还原：包结构、类划分与实际逻辑与原版一致，只修正了反编译产生的泛型丢失、为 1.21+ 改名枚举加了反射兼容，以及接入了 bStats。

## 十二、版本历史

每个版本的详细变更见 [Releases](../../releases) 与 [CHANGELOG.md](CHANGELOG.md)；各版本五档 jar 均经过实测，记录见对应 Release 正文。

| 版本 | 附魔数 | 摘要 |
| --- | --- | --- |
| 2.0.0 | 45 | 大重构：配置化附魔、元素套装、点数预算、对外 API、存储 v2、内置 bStats |
| 1.9.0 | 43 | 五条三叉戟附魔（潮涌 / 裂空 / 海啸 / 深渊之牙 / 海神庇护），附魔扩到 43 条（补档） |
| 1.8.1 | 38 | 新增 `/unapply`、`/downgrade`（补档） |
| 1.8.0 | 38 | 九个新附魔：抗爆、耐久守护、狂怒、霜箭、穿心、冲击、多重箭、护盾、回旋斩（补档） |
| 1.7.0 | 29 | `conflicts` 配置段与 `ConflictRules`：互斥与同类上限（补档） |
| 1.6.2 | 29 | 修复版（补档） |
| 1.6.1 | 29 | 修复版（补档） |
| 1.6.0 | 29 | 重锤 / 长矛线九个新附魔，`Maces`、`FallTracker`（补档） |
| 1.5.1 | 20 | 修复版（补档） |
| 1.5.0 | 20 | 坚壁 / 流血 / 处决 / 冰冻 / 疾掘 / 狙击，`HasteTask`（补档） |
| 1.4.1 | 14 | `Compat` 兼容层与 `/set`、`/upgrade`；别名 `me` 改为 `mes`（补档） |
| 1.4.0 | 14 | 新增 `/refresh`（补档） |
| 1.3.0 | 14 | 数值与判定修整（补档） |
| 1.2.1 | 14 | 进服自动重刷物品 lore（补档） |
| 1.2.0 | 14 | 内部调整，接口未变（补档） |
| 1.0.0 | 14 | 首个版本：四类附魔、附魔书与铁砧贴书、三处自然获取、lore 显示（补档） |

## 十三、关于源码

源码随版本一起公开在仓库里：`main` 是最新的 2.0.0，历史版本用 tag 取（`git checkout v1.9.0` 等）。补档版本的源码来自原发行 jar 的反编译还原并重新编译，仅做跨版本兼容修复与 bStats 接入，不改变原有玩法逻辑。

## 十四、许可

保留所有权利。如需二次分发或商用，请联系作者。
