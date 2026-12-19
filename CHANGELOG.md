# 更新日志

格式参考 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.1/)，版本号遵循语义化版本。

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
