# MoreEnchantment

[![Minecraft](https://img.shields.io/badge/Minecraft-1.20%2B-3C8527?style=flat-square)](https://www.minecraft.net/)
[![Server](https://img.shields.io/badge/Server-Paper%20%7C%20Spigot-blue?style=flat-square)](https://papermc.io/)
[![Version](https://img.shields.io/badge/version-1.3.0-orange?style=flat-square)](../../releases)

给 Minecraft 服务器加一层自己的附魔：14 条自定义附魔覆盖武器、护甲、弓与工具，配套附魔书体系、三处自然获取来源、砂轮剥离与 lore 实时说明，全部数值写在 `config.yml` 里，改完 `/moreenchant reload` 即时生效。

> 作者：**YunLv_L** ｜ 最新发布：**1.3.0**（1.21.11 线）/ **1.2.2**（1.20.1+ 线） ｜ 两条线的差异见下方「版本线」

---

## 版本线

本仓库同时挂着两条产品线，jar 一律放在 `dist/` 与 Releases 里：

| 版本线 | 最新 | 运行环境 | 附魔数 | 源码 |
| --- | --- | --- | --- | --- |
| 1.2.x | 1.2.2 | Paper 1.20.1+（`api-version: 1.20`） | 14 | `src/` 在本仓库，可直接构建 |
| 1.3.x | 1.3.0 | Paper 1.21.11（`api-version: 1.21`） | 43 | 生产构建，源码未公开 |

下面「特性」「附魔一览」等章节描述的是 **1.2.x 线**（14 条附魔）；1.3.x 线在此基础上把附魔扩到 43 条，并增加了附魔等级上限权限、互斥规则表与遥测上报，明细见 `CHANGELOG.md` 与 Releases 说明。

---

## 一、特性

- **14 条自定义附魔**：武器 4 条、护甲 3 条、弓 2 条、工具 5 条，走 PDC（持久化数据）存储，不占用原版附魔位
- **附魔书体系**：铁砧里把书贴到物品上，或副手持书、主手放目标物品潜行右键直接应用；铁砧经验消耗可设为 0，且不出现「过于昂贵」
- **三处自然获取**：附魔台完成后追加、图书管理员交易替换、自然箱子追加，概率与等级上限分别可调
- **砂轮支持**：原版砂轮不认识这类附魔，插件自己识别并剥离，可按配置把附魔书退还玩家
- **lore 实时说明**：附魔名 + 罗马数字等级 + 随等级变化的数值说明，格式可配置，也可整体关闭
- **热重载**：`/moreenchant reload` 重读配置，数值立即生效，不用重启
- **逐条开关**：`enchantments.<id>.enabled: false` 单独禁用某条附魔

## 二、附魔一览

下表的数值按 `config.yml` 默认参数、**最高等级**计算；每条附魔的效果都是「每级参数 × 等级」，可自行调整。

### 武器

| 附魔 | ID | 最高等级 | 效果 |
| --- | --- | --- | --- |
| 吸血 | `lifesteal` | III | 造成伤害的 24% 转化为自身生命值 |
| 暴击 | `crit` | III | 24% 概率造成 1.8 倍伤害 |
| 雷霆 | `thunder` | III | 30% 概率召唤落雷，追加 9.0 点魔法伤害 |
| 剧毒 | `poison` | III | 36% 概率使目标中毒 6 秒（中毒 II） |

### 护甲

| 附魔 | ID | 最高等级 | 效果 |
| --- | --- | --- | --- |
| 闪避 | `dodge` | III | 18% 概率完全免疫本次伤害 |
| 荆棘反伤 | `reflect` | III | 受到伤害的 9% 反弹给攻击者 |
| 守护天使 | `guardian` | I | 致命伤害时免死并保留 1 点生命，冷却 300 秒 |

### 弓

| 附魔 | ID | 最高等级 | 效果 |
| --- | --- | --- | --- |
| 爆裂箭 | `explosive` | III | 箭矢命中时产生威力 1.8 的爆炸（不破坏方块） |
| 追踪箭 | `homing` | III | 箭矢自动追踪 14 格内最近的目标，转向强度 18% |

### 工具

| 附魔 | ID | 最高等级 | 效果 |
| --- | --- | --- | --- |
| 连锁挖掘 | `chainmine` | III | 破坏矿石 / 原木时连带破坏 24 个相邻同种方块（单次上限 48） |
| 自动熔炼 | `autosmelt` | I | 方块掉落物按熔炉配方自动熔炼（铁矿 → 铁锭、原木 → 木炭） |
| 心灵感应 | `telepathy` | I | 方块掉落物直接进入背包，背包满时掉落原地 |
| 经验加成 | `expboost` | III | 获得的经验 +60% |
| 幸运矿工 | `fortune` | III | 每份掉落物有 30% 概率翻倍 |

## 三、附魔书与获取

**贴书方式**

- 铁砧：书与物品分放两格即可合成，经验消耗由 `settings.anvil-level-cost` 决定，默认 0（免费，也不会出现「过于昂贵」）
- 快捷方式：副手持附魔书、主手放目标物品，潜行右键直接应用；是否消耗书由 `settings.consume-book-on-interact` 控制
- 目标物品类型不匹配、或物品上该附魔已达最高等级时会被拒绝并提示

**自然获取**

| 来源 | 配置键 | 默认概率 | 说明 |
| --- | --- | --- | --- |
| 附魔台 | `sources.enchanting-table` | 25% | 附魔完成后额外附加一条自定义附魔，默认最高 I 级 |
| 图书管理员 | `sources.villager-trade` | 20% | 生成新交易时替换为自定义附魔书，价格区间 8–32 |
| 箱子战利品 | `sources.chest-loot` | 10% | 自然生成的箱子里追加一本附魔书 |

**砂轮**：放入带自定义附魔的物品即可剥离，`grindstone-returns-books: true` 时把附魔书退还给玩家。

## 四、配置结构

插件首次启动生成 `plugins/MoreEnchantment/config.yml`：

```yaml
settings:        # lore 前缀与说明格式、贴书是否消耗、铁砧经验、砂轮开关与退书
sources:         # 附魔台 / 村民交易 / 箱子战利品的概率与等级上限
enchantments:    # 每条附魔的开关与数值（数值 = 每级参数 × 等级）
messages:        # 全部提示文本，支持 & 颜色码
```

## 五、指令与权限

主指令 `/moreenchant`，别名 `/me`、`/moench`，整个指令由 `moreenchant.admin` 控制（默认仅 OP）。

| 指令 | 说明 |
| --- | --- |
| `/moreenchant list` | 列出全部附魔、适用部位与最高等级数值 |
| `/moreenchant book <附魔> [等级] [玩家]` | 给自己或指定玩家发附魔书 |
| `/moreenchant apply <附魔> [等级]` | 把附魔直接写到主手物品 |
| `/moreenchant reload` | 重载 `config.yml` |

```text
/lp group admin permission set moreenchant.admin true
```

## 六、安装

1. 服务端：Paper 或 Spigot **1.20.1+**（插件声明 `api-version: 1.20`）
2. 把 `MoreEnchantment-1.2.0.jar` 放进 `plugins/`
3. 启动一次生成 `plugins/MoreEnchantment/config.yml`
4. 按需修改后执行 `/moreenchant reload`

## 七、构建

需要 JDK 17+ 与 Maven（`pom.xml` 已配置 Paper API 1.20.1）：

```bash
mvn -q package
# 产物：target/MoreEnchantment-1.2.0.jar
```

不用 Maven 也可以直接编译：

```bash
javac --release 17 -encoding UTF-8 -cp paper-api.jar -d build/classes $(find src/main/java -name "*.java")
cp src/main/resources/*.yml build/classes/
cd build/classes && jar --create --file ../../MoreEnchantment-1.2.0.jar .
```

## 八、版本历史

每个版本的详细变更见 [Releases](../../releases) 与 [CHANGELOG.md](CHANGELOG.md)。

| 版本 | 附魔数 | 摘要 |
| --- | --- | --- |
| 1.0.0 | 14 | 首个正式版：武器 / 护甲 / 弓 / 工具四类附魔，附魔书与铁砧贴书，三处自然获取，lore 显示 |
| 1.2.0 | 14 | lore 说明行与格式可配置；铁砧经验可配置（默认 0）；砂轮剥离并支持退书；同等级书贴书提示 |

## 九、关于源码

1.0.0 与 1.2.0 都没有留下原始工程——当时没有建版本库，本地工程在迁移和重装中丢失，只剩发布出去的 jar。为了让版本轨迹完整可查，这两个版本的源码由对应发行 jar 反编译还原：包结构、类的划分和实际逻辑与发行版一致，已修正反编译产生的泛型丢失，可直接编译；注释、局部变量名与代码格式按可读性重新组织，不保证与原工程逐字相同。

1.9.0 及之后的版本有原始工程源码，仓库中对应版本即为开发时的 Maven 结构（`pom.xml` + `src/main/java` + `src/main/resources`）。

## 十、许可

保留所有权利。如需二次分发或商用，请联系作者。
