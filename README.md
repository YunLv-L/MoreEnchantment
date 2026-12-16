# MoreEnchantment

[![Minecraft](https://img.shields.io/badge/Minecraft-1.20%2B-3C8527?style=flat-square)](https://www.minecraft.net/)
[![Server](https://img.shields.io/badge/Server-Paper%20%7C%20Spigot-blue?style=flat-square)](https://papermc.io/)
[![Version](https://img.shields.io/badge/version-1.0.0-orange?style=flat-square)](https://github.com/)

为 Minecraft 服务器打造的自定义附魔插件：在原版附魔之外，提供一整套可配置的战斗、工具、弓与护甲附魔，附带完整的附魔书获取途径与命令行管理工具。

> 作者：**YunLv_L** ｜ 当前仓库版本：**1.0.0** ｜ 运行环境：Paper / Spigot 1.20+

---

## 一、特性

- **14 条自定义附魔**，覆盖武器、工具、弓、护甲四类装备
- **三种自然获取途径**：附魔台附加、图书管理员交易替换、战利品箱追加，概率全部可配置
- **附魔书体系**：书在副手、潜行右键即可贴到主手物品；铁砧正常参与；砂轮可剥离并退还附魔书
- **lore 自动标注**：物品上直接标明附魔名与等级，前缀、颜色可配置
- **全指令管理**：`/moreenchant book|apply|list|reload`，别名 `mes`、`moench`
- **热重载**：改完 `config.yml` 执行 `/moreenchant reload`，数值立即生效，无需重启
- **每条附魔可单独开关**：`enabled: false` 一键禁用

## 二、附魔一览

| 附魔 | ID | 适用 | 最高等级 | 效果 |
| --- | --- | --- | --- | --- |
| 吸血 | `lifesteal` | 武器 | III | 造成伤害的 8% × 等级 转化为自身生命 |
| 暴击 | `crit` | 武器 | III | 8% × 等级 概率造成 1.8 倍伤害 |
| 雷霆 | `thunder` | 武器 | III | 10% × 等级 概率召唤落雷并追加 3.0 魔法伤害 |
| 剧毒 | `poison` | 武器 | III | 12% × 等级 概率使目标中毒（4 秒） |
| 闪避 | `dodge` | 护甲 | III | 6% × 等级 概率完全免疫本次伤害 |
| 荆棘反伤 | `reflect` | 护甲 | III | 将受到伤害的 3% × 等级 反弹给攻击者 |
| 守护天使 | `guardian` | 护甲 | I | 致命伤害时免死保留 1 点生命，冷却 300 秒 |
| 爆裂箭 | `explosive` | 弓 | III | 箭矢命中点产生爆炸，威力 0.6 × 等级 |
| 追踪箭 | `homing` | 弓 | III | 箭矢自动追踪 14 格内的目标 |
| 连锁挖掘 | `chainmine` | 工具 | III | 连锁破坏相邻同种方块，8 × 等级，上限 48 |
| 自动熔炼 | `autosmelt` | 工具 | I | 掉落物按原版熔炉配方自动熔炼 |
| 心灵感应 | `telepathy` | 工具 | I | 掉落物直接进入背包 |
| 经验加成 | `expboost` | 工具 | III | 持有工具时经验额外 +20% × 等级 |
| 幸运矿工 | `fortune` | 工具 | III | 10% × 等级 概率使掉落物翻倍 |

数值全部写在 `config.yml`，上表是默认值，可自行调整。

## 三、安装

1. 服务端：Paper 或 Spigot **1.20+**（`api-version: 1.20`）
2. 把 `MoreEnchantment-x.y.z.jar` 丢进 `plugins/`
3. 启动一次生成 `plugins/MoreEnchantment/config.yml`
4. 按需改配置后 `/moreenchant reload`

## 四、指令与权限

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/moreenchant list` | 列出全部自定义附魔及数值 | `moreenchant.admin` |
| `/moreenchant book <附魔> <等级> [玩家]` | 发放附魔书 | `moreenchant.admin` |
| `/moreenchant apply <附魔> <等级>` | 直接给主手物品写附魔 | `moreenchant.admin` |
| `/moreenchant reload` | 热重载配置 | `moreenchant.admin` |

别名：`/mes`、`/moench`。默认仅 OP 可用，可通过 `moreenchant.admin` 节点授予管理组。

## 五、配置结构

```yaml
settings:        # lore 前缀、贴书是否消耗书
sources:         # 附魔台 / 村民交易 / 箱子战利品的出现概率
enchantments:    # 每条附魔的开关与数值（数值 = 每级参数 × 等级）
messages:        # 全部提示文本，支持 & 颜色码
```

## 六、构建

需要 JDK 17+ 与 Paper API：

```bash
# 准备一份 Paper/Spigot API jar（例：paper-api-1.20.1.jar）
javac -encoding UTF-8 -cp paper-api.jar -d build/classes $(find src/main/java -name "*.java")
cp src/main/resources/*.yml build/classes/
cd build/classes && jar --create --file ../../MoreEnchantment-1.0.0.jar .
```

## 七、版本历史

每个版本的详细变更见 [Releases](../../releases) 与 [CHANGELOG.md](CHANGELOG.md)。

| 版本 | 附魔数 | 摘要 |
| --- | --- | --- |
| 1.0.0 | 14 | 首个正式版：战斗 / 工具 / 弓 / 护甲四类附魔 + 附魔书体系 |

## 八、关于早期版本的源码

本项目的工程源码在早期迭代中没能留存下来——当时没有建版本库，本地工程在多次迁移和重装中丢失，如今只剩下各版本发布出去的 jar。为了让版本轨迹完整可查，仓库里 1.x 系列的源码都是用对应的发行 jar 反编译还原的：包结构、类的划分和实际逻辑与原版一致，可以直接对照阅读和参考；但注释、局部变量名和代码格式是按可读性重新组织的，不保证与原工程逐字相同。

自 **2.0.0** 起为原始工程源码。

如果还留着某个 1.x 版本的原始工程，欢迎开 Issue 或 PR 补充，我会替换掉对应的反编译版本。

## 九、许可

保留所有权利。如需二次分发或商用，请联系作者。
