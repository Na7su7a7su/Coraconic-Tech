# 核龙科技 / Coraconic Tech

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green.svg)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1.x-orange.svg)](https://neoforged.net/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[中文](#中文) | [English](#english)

---

## 中文

一个还在开发中的 Minecraft 1.21.1 / NeoForge 科技模组，包含基础材料、机器、发电、存储、无线转运和多方块采矿。

- **当前版本**：`0.1.3a`（最近提交：`0.1.3a_A_261225-26_a`，2026-12-26）
- **环境**：Minecraft 1.21.1 / NeoForge 21.1.268+ / Java 21
- **注意**：早期开发中，部分注册名、配方和数值还会调整，**不兼容旧存档**。

### 现在有什么

- **材料与工具**：锡、铅、银、钢、青铜、硅以及核龙/腾龙/烬龙系列材料，附带配套工具和配置手柄。
- **存储单元**：物品、能量、流体三类存储单元（初始到卓越，能量和流体带创造版本）。
- **机器与发电**：6 类多线加工机器（合金炉、共振晶化仪、熔炼冶金炉、器械组合仪、电路蚀刻仪、粉碎仪）、3 类发电机（热力、太阳能、地磁），以及流体提取泵、时间转换器与气象转换器，支持相对面 I/O 配置与升级插件（打开插件面板时支持 Shift+左键直装）。
- **无线转运**：端子、中继子、无线发信子、远程转发子和绑定器，支持物品/流体/能量无线传输和跨维度转发。
- **多方块采矿**：主动采矿机、区块破坏器与虚空提矿机（含通用多方块输入/输出仓、无接口部件、全息预览和安装杆）。
- **装备套件系统**：系统安装器（支持速度/储能/能耗插件）与核龙/腾龙/烬龙主系统（4/8/12 槽），提供伤害提升、伤害倍增、攻速、挖掘加速、统速挖掘、时运抢夺、精准采集、反适应、触及距离、击退抗性、伤害反射、效果过滤、能效增长与生命提升等模块，并附带升级套件配置界面（默认 N 键，支持模块开关与自定义名称色彩）。
- **兼容与本地化**：支持 JEI、AE2 与 Mekanism 部分兼容配方，内置中（简/繁）英语言。详细数值见 [VALUE_LIST.md](VALUE_LIST.md)。

### 近期记录

- `0.1.3a_A_261225-26_a`：新增流体提取泵（`12×12×16` 四面相同模型与水平邻接支架、96B 流体缓存、固定间隔稳定收集、顶面流体输出与四面能量输入、GUI 蓝管连接，并加入通用机械适配：安装 `mekanism:upgrade_filter` 抽水输出重水 `mekanism:heavy_water`）；新增时间转换器（0~24000 时间任意切换、昼/午/暮/夜/子夜预设与跳过一天按钮、天色时间轴滑块与红石边沿控制）与气象转换器（晴朗/降雨/雷暴自然时长切换与红石边沿控制），均支持能量存储/能量消耗升级插件；将六类功能槽位标志色与合金炉样式 `18×58` 能量缓存槽定为全模组美术规范并重绘未合规 GUI，支持打开插件窗口时 Shift+左键直接安装插件；支持同一方块内共存最多 6 个任意类型/阶层的独立转运端子，重构物品转运端子平滑令牌桶调度与深槽位吞吐并将各阶物品泵速翻倍至 `16/64/144/512 物品/s`；修复卓越物品存储单元与转运端子翻页时因客户端包序导致前几行不渲染的问题；补齐反适应模块、统速挖掘模块、区块破坏器、全套升级插件、安装杆及石英冶炼硅等 11 项新增物品配方。
- `0.1.2a_A_261225_b`：新增诅咒附魔「衰朽（Decayed）」（最高 3 级，`20%/30%/50%` 概率额外消耗 `1/1/2` 倍耐久，采用 `#minecraft:curse` 标签，与耐久/经验修补互斥，可通过战利品箱、村民交易与钓鱼获取，并将满级附魔书加入原版工具/武器及核龙科技创造栏）；为主动采矿机与区块破坏器新增「边界升级」（含淡绿条纹栅栏模型「范围边界」方块，自动封堵范围外 1 格流体并保留含水方块数据，区块破坏器允许破坏自身范围内的边界方块）与「除水升级」（静默清扫范围水体并拦截 `CreateFluidSourceEvent` 防止大面积水回补，采集海带海草并保留含水方块数据，与凝固升级共存时优先除水）；实现采矿机工作期范围区块强制加载、基于空区块段跳过的高速扫描算法，以及每 tick 实时 + 批次中按需自动弹出；区块破坏器基础速度上调至 `32 格/t`，单 tick 上限调整为 `768 格/t`。
- `0.1.1a_A_261225_a`：新增区块破坏器（`3×2×3` 单实体多方块，重型暗钢警示橙外观），以机器所在区块为中心调节 `-X / +X / -Z / +Z` 整区块全高度范围，基础 `1 tick/格` 极速高耗能并兼容全套采矿机升级，严格跳过带方块实体的方块，附带销毁产出开关与世界区块网格线框预览；为装备触及距离属性提示行补齐前置空格；移除主动采矿机与区块破坏器放电槽闪电字符，并将升级/面配置/套件配置界面的关闭与问号按钮改为纯贴图绘制。
- `0.1.0b_A_261224_c`：新增龙之进化（`draconicevolution`）适配类，检测到龙之进化加载时将双足飞龙/神龙/混沌胸甲标记为支持全部四种护甲部位专用模块，并统一护甲槽位属性解析以保证击退抗性等部位模块在胸甲槽位正常生效。
- `0.1.0a_A_261224_b`：升级 NeoForge 开发环境至 `21.1.268`；新增统速挖掘模块（`#BA76F9`，单槽上限 8 个，开启时覆盖挖掘加速并将所有带可挖掘标签方块的破坏耗时按指数统一为 `1.2~0.3s`）；修复反适应模块对重写 `hurt()` 或处于无敌帧目标未触发保底补扣的问题；为已安装套件物品新增自定义名称色彩功能（纯色、整体循环彩色、逐字滚动彩色），精简套件配置界面模块列表仅显示模块名称，并将默认配置快捷键改为 `N`。
- `0.0.21a_A_261224_a`：新增钢制机壳（X 形交叉框架）及地质扫描阵列、共振钻探头等组件与多方块/机器配方；为多线程机器新增「自动均分」开关按钮（默认关闭，按垂直同列均分材料）；无线转运光效升级为发光细圆柱激光并缩短方向脉冲套筒，修复端子与无线发信子顶面纹理对称性；新增反适应模块（后置差值补扣 + 强制保底真伤，支持 `DATA_HEALTH_ID` 回退与归属玩家终结击杀），为单槽模块标注 `Single`，并为满级 `Lv.%d` 与 `Single` 加入整体循环彩色效果。
- `0.0.20c_A_261221_b`：新增触及距离（一/二/三型，武器/工具，同时加成方块与实体交互距离）、击退抗性（一/二/三型，仅护腿，指数成长最高 -60%/-80%/-100%）与精准采集模块（与时运抢夺共存且同时开启时优先）；新增升级套件配置界面（默认 L 键），支持单模块及全开/全关切换，关闭模块不生效并在提示中标记。
- `0.0.20b_A_261221_A`：新增挖掘加速、攻击速度、时运抢夺、伤害反射（兼容 MekaSuit 等取消事件防具）、效果过滤、能效增长（含电动物品节能）与生命提升模块，槽位扩至 4/8/12，拆分护甲四部位标签与“核龙科技 升级系统”创造栏，并为系统安装器接入速度/储能/能耗插件。
- `0.0.20a_B_261220_d`：更新系统安装器 GUI 贴图。
- `0.0.20a_A_261220_c`：精简模组简介，实现装备套件系统与系统安装器，新增伤害提升（一/二/三型）和伤害倍增（一/二/三型）模块，兼容动态属性模组武器。
- `0.0.19b_A_261220_b`：虚空提矿机改为极简拱顶并重绘主核/框架贴图，修复模组矿石（如 Mekanism）识别问题，抽离通用多方块仓体并新增无接口部件。
- `0.0.19a_A_261220_a`：实现虚空提矿机与安装杆，补完主动采矿机 GUI、回填/凝固升级与多方块物品渲染。
- `0.0.18a_A_261219_a`：实现主动采矿机基础结构与核心挖掘逻辑。
- `0.0.17e_A_261217_a`：全加工机器产线调整为 1 / 3 / 5 / 7 线程并补齐卓越级 GUI。
- `0.0.17d_A_261216_a`：调整核龙/腾龙基础工具数值。
- `0.0.17a_A_261215_a` – `0.0.17c_A_261215_c`：上线无线转运系统及界面、渲染与支架模型。
- 更早记录见 Git 标签历史。

### 构建与运行

```powershell
.\gradlew.bat compileJava
.\gradlew.bat runClient
.\gradlew.bat runData
.\gradlew.bat runGameTestServer
```

### 许可

[MIT License](LICENSE) · Copyright (c) 2026 Aestastel

---

## English

A tech mod for Minecraft 1.21.1 / NeoForge, still in development. Adds metals, machines, generators, storage units, wireless transfer, and multiblock mining.

- **Version**: `0.1.3a` (latest commit: `0.1.3a_A_261225-26_a`, 2026-12-26)
- **Environment**: Minecraft 1.21.1 / NeoForge 21.1.268+ / Java 21
- **Note**: Early development—IDs, recipes, and stats may change, and **older saves are not compatible**.

### What's Inside

- **Materials & Tools**: Tin, lead, silver, steel, bronze, silicon, and Coraconic/Aviraconic/Emberaconic series materials, plus tools and a Configurance Handle.
- **Storage Units**: Item, energy, and fluid storage units (Primitive–Superior, plus creative variants for energy and fluid).
- **Machines & Generators**: Six multi-line processing machines, three generator types (heat, solar, geomagnetic), plus Fluid Extraction Pump, Time Converter, and Weather Converter with relative-face I/O config and upgrade plugins (including Shift-click direct install while the plugin panel is open).
- **Wireless Transfer**: Terminals, relays, emitters, forwarders, and a linker for wireless item/fluid/energy transfer, including cross-dimension forwarding.
- **Multiblock Mining**: Active Miner, Chunk Destroyer, and Void Ore Extractor, with shared multiblock ports, a blank port filler, hologram preview, and an installation rod.
- **Equipment Suite System**: System Installer (supporting speed/storage/efficiency plugins) and 4/8/12-slot Coraconic/Aviraconic/Emberaconic cores with Damage Boost, Damage Multiplier, Attack Speed, Mining Speed, Uniform Mining, Fortune & Looting, Silk Touch, Anti-Adaptation, Reach Extension, Knockback Resistance, Damage Reflection, Effect Filter, Energy Efficiency, and Health Boost modules, plus an Upgrade Suite Configuration screen (default N key, supporting module toggles and custom item name colors).
- **Compatibility & Languages**: JEI integration, optional AE2 and Mekanism recipes, and English / Chinese (Simplified & Traditional) localizations. See [VALUE_LIST.md](VALUE_LIST.md) for stats.

### Recent Changes

- `0.1.3a_A_261225-26_a`: Added Fluid Extraction Pump (`12×12×16` symmetrical model with horizontal neighbor struts, 96B buffer, steady interval pumping, top fluid output and 4-side energy input, blue-pipe GUI, and Mekanism compat converting water to `mekanism:heavy_water` when `mekanism:upgrade_filter` is installed); added Time Converter (0–24000 forward time shift, Day/Noon/Evening/Night/Midnight presets, Skip Day, sky timeline slider, and edge-triggered redstone control) and Weather Converter (Clear/Rain/Thunder natural-duration switching with edge-triggered redstone control), both supporting Energy Storage and Energy Consumption upgrades; standardized all 6 functional slot colors and the Alloying Furnace `18×58` energy capsule across GUIs, redrew non-conforming GUI textures, and enabled Shift+left-click direct plugin installation when the upgrade panel is open; enabled up to 6 mixed-type/tier independent Transfer Terminals inside a single block with dynamic baked model composition and per-face isolation, replaced item terminal pulsing with smooth token-bucket throughput fixing deep-slot transfers and doubled item terminal rates to `16/64/144/512 items/s`; fixed paginated Superior Item Storage Unit / Transfer Terminal page-2 top rows failing to render due to client packet ordering; added recipes for 11 newly added items/blocks (Anti-Adaptation and Uniform Mining modules, Chunk Destroyer, upgrade plugins, Installation Rod, and quartz-to-silicon smelting/blasting).
- `0.1.2a_A_261225_b`: Added the Curse of Decay (`Decayed`) enchantment (max level 3, `20%/30%/50%` chance for `+1×/+1×/+2×` extra durability loss, `#minecraft:curse`, mutually exclusive with Unbreaking and Mending, obtainable via loot chests, villager trades, and fishing, with the max-level book added to Coraconic Tech and vanilla Tools/Combat creative tabs); added Boundary Upgrade (placing instabreak obsidian-blast-resistant pale-green striped fence-model Range Boundary blocks on fluids 1m outside bounds while draining waterlogged blocks with data preserved, and allowing Chunk Destroyer to break Range Boundary blocks inside its own bounds) and Dewatering Upgrade (silently clearing water with `CreateFluidSourceEvent` anti-refill protection, harvesting kelp/seagrass, preserving waterlogged block data, and overriding Solidification on water); added active mining chunk force-loading, fast empty-section scanning, and 1-tick/on-demand auto-ejection for Active Miner and Chunk Destroyer; raised Chunk Destroyer base speed to `32 blocks/t` and single-tick cap to `768 blocks/t`.
- `0.1.1a_A_261225_a`: Added the Chunk Destroyer (`3×2×3` single-entity multiblock with heavy-industrial textures), supporting full-height chunk bounds centered on the machine (`-X / +X / -Z / +Z`), base `1 tick/block` high-power mining with all Active Miner upgrades, strict BlockEntity skipping, a Void Output toggle, and 3D chunk-grid wireframe preview; aligned reach attribute tooltip lines with a leading space; removed the discharge slot lightning glyph and replaced close/help button text characters with pixel-art texture sprites.
- `0.1.0b_A_261224_c`: Added Draconic Evolution (`draconicevolution`) compatibility marking `wyvern_chestpiece`, `draconic_chestpiece`, and `chaotic_chestpiece` as accepting all four armor-slot augment types, with dynamic armor slot-group resolution so slot-specific modules like Knockback Resistance work properly in the chest slot.
- `0.1.0a_A_261224_b`: Migrated NeoForge environment to `21.1.268`; added the Uniform Mining module (`#BA76F9`, max 8/slot, overriding Mining Speed when enabled and exponentially unifying break times of all mineable-tagged blocks to `1.2s–0.3s`); fixed Anti-Adaptation floor backfill against entities overriding `hurt()` or inside invulnerability frames; added custom item name colors (solid, whole cycling rainbow, wave rainbow) to the Upgrade Suite Configuration screen, simplified module rows to display module names only, and changed the default keybinding to `N`.
- `0.0.21a_A_261224_a`: Added Steel Casing (X-cross frame), Geological Scanner Array, Resonance Drill Head, and multiblock/machine recipes; added an Auto-Balance toggle button (default off) to multi-threaded machines for vertical column distribution; upgraded transfer beams to additive glowing thin laser cylinders with shorter pulse sleeves and fixed terminal/emitter trim symmetry; added the Anti-Adaptation module (post-damage floor backfill with `DATA_HEALTH_ID` fallback and player-attributed bypass kill), labeled single-slot modules `Single`, and added unified cycling rainbow colors for maxed `Lv.%d` and `Single` tooltips.
- `0.0.20c_A_261221_b`: Added Reach Extension (Mk.I–III, +0.5/+0.75/+1.5 block and entity interaction range, weapons/tools), Knockback Resistance (Mk.I–III, exponential up to -60%/-80%/-100%, leggings only), and Silk Touch (coexists with and takes priority over Fortune & Looting) modules; added the Upgrade Suite Configuration screen (default L key) with per-module and all on/off toggles, with disabled modules inactive and marked in tooltips.
- `0.0.20b_A_261221_A`: Added Mining Speed, Attack Speed, Fortune & Looting, Damage Reflection (including MekaSuit-absorbed hits), Effect Filter, Energy Efficiency (durability + electric item savings), and Health Boost modules; expanded suite slots to 4/8/12, split armor-slot tags and creative tab, and added speed/storage/consumption plugin support to System Installer.
- `0.0.20a_B_261220_d`: Refreshed the System Installer GUI texture.
- `0.0.20a_A_261220_c`: Simplified mod descriptions, added the equipment suite system and System Installer, and added Damage Boost and Damage Multiplier modules (Mk.I–III) with dynamic-attribute weapon compatibility.
- `0.0.19b_A_261220_b`: Simplified the Void Ore Extractor upper arch, redrew core/frame textures, fixed modded ore scanning (e.g. Mekanism), extracted shared multiblock ports, and added the blank port.
- `0.0.19a_A_261220_a`: Added the Void Ore Extractor and Installation Rod, and finished the Active Miner GUI, backfill/solidification upgrades, and multiblock item rendering.
- `0.0.18a_A_261219_a`: Added Active Miner structure and core mining logic.
- `0.0.17e_A_261217_a`: Updated all processing machines to 1 / 3 / 5 / 7 lines with Superior GUIs.
- `0.0.17d_A_261216_a`: Tuned Coraconic/Aviraconic tool stats.
- `0.0.17a_A_261215_a` – `0.0.17c_A_261215_c`: Added the wireless transfer system with GUIs, link rendering, and mounting struts.
- Earlier changes are available in Git tag history.

### Build & Run

```powershell
.\gradlew.bat compileJava
.\gradlew.bat runClient
.\gradlew.bat runData
.\gradlew.bat runGameTestServer
```

### License

[MIT License](LICENSE) · Copyright (c) 2026 Aestastel
