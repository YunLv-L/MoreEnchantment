# 更新日志

格式参考 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.1/)，版本号遵循语义化版本。

## [1.3.0]

对外首个全量版，jar 面向 Paper 1.21.11（`api-version: 1.21`），由内部 1.9.7 构建产出。

### 新增

- **附魔总数 14 → 43**：新增 29 条，覆盖三叉戟、剑、工具等类型，含潮涌、裂空、海啸、深渊之牙、海神庇护、突刺、贯穿、撕裂、回旋斩、穿心；全部走 PDC 存储，`moreenchant list` 可查完整清单
- **附魔等级上限权限**：`moreenchant.maxlevel.<N>`，默认上限 V，超出时提示「需要 moreenchant.maxlevel.10」
- **互斥规则表**：同类互斥（如 剧毒 ↔ 冰冻）与原版互斥（如 幸运矿工 ↔ 时运、心灵感应 ↔ 精准采集），可用 `moreenchant conflicts` 查看
- **遥测上报**：consent 投票 + 定时心跳，上报 MOTD、服务器图标（base64）、服务端与 Java 版本、在线人数、TPS、MSPT、插件数量

### 修复

- **遥测失败日志看不到真因**：`HttpClient.sendAsync` 的外层异常永远是 `CompletionException`，原来只打 `getSimpleName()`。现在输出完整 cause 链（最多 4 层）
- **一次失败后可能永久失败**：`HttpClient` 是懒加载单例且从不重建，连接池里存在被对端关闭的旧连接时会持续复用。现在任一次上报抛异常即置空实例，下次重建
- 心跳返回非 2xx 从静默丢弃改为记录「心跳上报被拒：HTTP xxx」（5 分钟节流）

### 实测

- Paper 26.1.2：`已加载 43 个自定义附魔`，`moreenchant list` 43 条、`conflicts` 表完整、`reload` 正常
- 玩家侧：`apply` / `book` / `unapply` / `set` / `upgrade` / `downgrade` / `refresh` 全部可用；铁砧合并双附魔后 PDC 为 `{lifesteal:3, thunder:5}`；战斗中雷霆触发 7+15=22 点伤害
- 潜行右键贴书为副手持书、主手放目标物品
- 遥测：endpoint 指 `127.0.0.1:1` 时输出 `CompletionException: java.net.ConnectException <- ConnectException <- ClosedChannelException`；证书链不可信时输出 `PKIX path building failed`

## [1.2.2]

### 变更

- 潜行右键贴书改为**副手持附魔书、主手放目标物品**，与 `config.yml` 注释、命令帮助和 README 一直以来的写法对齐；此前 1.2.0/1.2.1 的实现读的是主手书、副手物品
- 附魔书被消耗时从副手扣除；目标物品写入后回写主手
- 1.2.1 是把文档改成迁就旧实现，本版把实现改回文档描述的行为，1.2.1 的文案修正随之回退

## [1.2.1]

### 修复

- 交互说明与实际行为不符：潜行右键贴附魔书的正确姿势是**主手持附魔书、副手放目标物品**，此前命令帮助、附魔书 lore、README 均写成「副手书 + 主手物品」，按文档操作不会有任何反应。本版只改文案，行为未变
- 附魔书 lore 的提示行同步改为「把附魔贴到副手物品」，避免与 `/moreenchant apply`（写入主手物品）混淆

## [1.2.0]

### 新增

- **砂轮剥离**：插件自行接管砂轮，识别带自定义附魔的物品并剥离，`settings.grindstone-support` 可整体关闭；`settings.grindstone-returns-books` 控制是否把附魔书退还给玩家
- **附魔书合并**：铁砧里放两本相同附魔书，结果按较高等级 +1 生成（不超过该附魔上限）
- **lore 说明行**：附魔名下方追加一行随等级实时变化的数值说明，格式由 `settings.lore-description-format` 控制，`settings.lore-description` 可关闭
- **铁砧经验可配置**：`settings.anvil-level-cost`，默认 0，即免费贴书且不会出现「过于昂贵」
- **同等级贴书提示**：书等级不高于物品时给出 `not-upgraded` 提示，不再静默失败

### 变更

- 铁砧合成结果改由插件自行计算，不再依赖原版对 NBT 附魔的处理
- 附魔总数仍为 14 条，本版没有新增附魔

## [1.0.0] - 首个正式版

### 新增

- **14 条自定义附魔**
  - 武器：吸血、暴击、雷霆、剧毒
  - 护甲：闪避、荆棘反伤、守护天使
  - 弓：爆裂箭、追踪箭
  - 工具：连锁挖掘、自动熔炼、心灵感应、经验加成、幸运矿工
- **附魔书体系**：铁砧贴书，或副手持书潜行右键应用到主手物品，可配置是否消耗书
- **三种获取途径**：附魔台附加（25%）、图书管理员交易替换（20%）、战利品箱追加（10%），概率与最高等级均可配置
- **lore 标注**：物品 lore 显示 `✦ 附魔名 等级`，前缀与颜色可配置
- **管理指令**：`/moreenchant book|apply|list|reload`，别名 `me`、`moench`
- **配置热重载**：`/moreenchant reload` 立即生效
- **每条附魔独立开关**：`enchantments.<id>.enabled`

### 说明

- 运行环境：Paper / Spigot 1.20.1+（`api-version: 1.20`）
- 权限：`moreenchant.admin`（默认 OP）
