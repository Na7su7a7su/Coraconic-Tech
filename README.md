# 核龙科技 / Coraconic Tech

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green.svg)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1.x-orange.svg)](https://neoforged.net/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[中文](#中文) | [English](#english)

---

## 中文

### 项目简介

核龙科技是一个面向 Minecraft 1.21.1 / NeoForge 的早期开发科技模组。当前内容围绕锡、铅、银、钢、青铜、硅、核龙金属、腾龙金属、烬龙金属、玫瑰金与琥珀金等材料展开，已实现物品、能量与流体存储单元、六类加工机器、三类发电机、相对面（上/下/左/右/前/后）能量/流体输入输出调控、JEI 配方集成、跨模组兼容配方、数据生成与 GameTest 校验体系。

### 目标环境

- Minecraft 1.21.1
- NeoForge 21.1.259+
- Java 21
- Gradle

### 当前版本与状态

- `mod_version`：`0.0.19b`
- 最近版本提交：`0.0.19b_A_261220_b`
- 最后更新：2026-12-20
- 仍处于早期开发阶段，注册名、配方、数值、纹理与数据格式可能继续调整
- **本版本不兼容过去存档**（包含近期将机器面配置迁移至相对面存储且不提供旧存档 NBT 迁移）

### 最近更新

- `0.0.19b_A_261220_b`：重构虚空提矿机上部为极简四角斜拱肋穹顶（`3×4×3` / `5×5×5` / `7×6×7` / `9×7×9`，上部框架精简至 `3/9/9/13` 并动态化 `notifyNearbyCores` 高度搜索）；修复 `VoidMiningPoolManager` 对非原版 `OreConfiguration` 模组矿石特征的识别缺失（通过 `ConfiguredFeature.DIRECT_CODEC` 通用 JSON 扫描自动收录 `mekanism:ore` 等 `#c:ores` 矿石，实测主世界自动新增 10 种 Mekanism 矿石），将同步上限提高至 `4096` 并补充矿池解析日志；将物品/能量输入/输出仓抽象为通用多方块零刻代理部件（`MultiblockPortType`、`MultiblockPortHost`、`MultiblockPortBlock`、`MultiblockPortBlockEntity`），新增 `multiblock_{energy,item}_{input,output}_port` 与 `multiblock_blank_port`（无接口部件），直接迁移替换旧虚空提矿专用端口并更新校验器、全息预览、战利品表、镐掘标签与四语本地化；重绘低眩光哑光钢架四阶框架贴图、统一 I/O 配色的通用仓体/盖板贴图，以及深黑曜装甲 6 面专属四阶主核贴图（`front`/`side`/`top`/`bottom` 待机与运行态，底面发射透镜仅绕 Y 轴旋转始终朝下）；全部 47 项 GameTest 通过；主版本号提升为 `0.0.19b`。
- `0.0.19a_A_261220_a`：完整落地虚空提矿机（Void Ore Extractor）Phase 1–4：新增四阶主核/框架（`3×3×3` / `5×4×5` / `7×5×7` / `9×6×9`，模块位 `4/8/16/24`、端口位 `2/4/6/8`）、2 种通用 I/O 端口与 5 种不分级功能模块、动态世界生成矿池扫描 + 数据包矿池合并（全量收录维度可生成 `c:ores` 矿物）、双标签页 GUI 内部矿物过滤（黑/白名单、30% 空载回能与精准/增产互斥）、全息投影预览、垂直等级光束、JEI 矿池查询及「安装杆」自动建框工具；同步完成主动采矿机 Phase 3–4（控制/过滤双页 GUI、边界渲染、18 件拼装模型与完整多方块物品渲染、仅限 `c:ores` 的回填升级、纯水/熔岩凝固升级及替换栏防自动化回流修复）；优化升级面板二级支持菜单、原版圆角 GUI 窗体、可自由拖动并持久化位置的 I/O 与插件子窗口，以及中继子/转发子顶面贴图对称修复；全部 47 项 GameTest 通过；主版本号提升为 `0.0.19a`。
- `0.0.18a_A_261219_a`：实现主动采矿机（Active Miner）Phase 1–2 骨架与核心挖掘逻辑：新增 `3×2×3` 单实体多方块（1 个主核 `active_miner` + 17 个零实体占位格 `active_miner_part`），实现空间校验、全 18 格交互转发与包围盒距离校验、防重入联动拆除、配置手柄旋转/拆除、`ENERGY_PORT` / `ITEM_PORT` 外露面能力代理，以及 `#c:ores` 等标签/物品/模组 ID 过滤、分帧流式扫描、安全保护底线、真实战利品掉落、精准采集、实心块原位替换、自动弹出、升级插件倍率接入与 `block_entity_data` 掉落保留；补充相关 GameTest 与资源生成；主版本号提升为 `0.0.18a`。
- `0.0.17e_A_261217_a`：将全部 6 类加工机器（合金炉、共振晶化仪、熔炼冶金炉、器械组合仪、电路蚀刻仪、粉碎仪）的产线线程迁移为初始 `1` / 强化 `3` / 跃升 `5` / 卓越 `7`（其余速度倍率与能量参数保持不变）；强化级全部接入多线程框架，新绘制 6 张卓越级 7 线（276px 高）GUI 背景贴图，并将 5 线与 7 线界面的能量条统一固定为初始级 `54px` 长度且随放电槽垂直居中；同步更新 GameTest；主版本号提升为 `0.0.17e`。
- `0.0.17d_A_261216_a`：重新设计核龙与腾龙基础工具的极低脆皮偏科数值（核龙耐久 `48` / 挖速 `1.8F` / 木级 / 附魔 `24`，腾龙耐久 `96` / 挖速 `3.0F` / 石级 / 附魔 `256`）；全套工具调整为偏低面板伤害与略快于原版的攻速（`+0.3~0.4`），修复材料改为对应的核龙元素与腾龙元素；生成对应挖掘限制标签并补充工具 GameTest；主版本号提升为 `0.0.17d`。
- `0.0.17c_A_261215_c`：中继子与无线发信子改为上下对称悬浮节点，可按六个方向相邻完整方块动态生成固定支架并同步碰撞箱；调整能量/流体/物品转运主题色；修复物品存储单元超过原版 256 格上限的问题，改用 `block_entity_data` 保存库存并兼容旧 `container` 组件；将 Mekanism 电路蚀刻兼容配方调整为 8 倍投入/产出与对应耗能；版本标记为 `0.0.17c_A_261215_c`。
- `0.0.17b_A_261215_b`：新增普通传输端子界面（输入/输出/阻断模式切换、能量与流体实时缓存条、物品端子 8 列紧凑分页 8/48/96/128 格）；新增转运连接世界渲染器与各角色专属装饰贴图，更新节点模型与掉落；补充相关 GameTest；版本标记为 `0.0.17b_A_261215_b`。
- `0.0.17a_A_261215_a`：新增无线转运系统，覆盖物品、流体、能量三类介质与初始至卓越四个等级，包含端子、中继子、无线发信子、远程转发子四类节点及转运连接器；支持同维度无线直连/中继延伸、跨维度频道转发、端子输入/输出/阻断模式、发信目标能力面绑定与转发子路由界面；补齐 48 种节点方块、模型、掉落、标签与四语名称；主版本号提升为 `0.0.17a`。
- `0.0.16b_A_261214_b`：跃升与卓越机器补齐专属分面贴图（不再复用初始级机壳）；热力发电机支持流体燃料能力与独立流体面 I/O；面配置弹窗接入流体分栏与 `FluidIOConfigurable` 支持；更新铅矿、深板岩铅矿与升级插件贴图；补充相关 GameTest；版本标记为 `0.0.16b_A_261214_b`。
- `0.0.16a_A_261214_a`：将合金仪更名为合金炉、熔炼冶金仪更名为熔炼冶金炉，并同步方块 ID、合成配方、贴图、模型与四语名称；新增批处理升级插件与批处理支持，可在单次加工中同时处理多份配方；更新升级面板贴图；版本标记为 `0.0.16a_A_261214_a`。
- `0.0.15b_A_261213_a`：将全部加工机器扩展至卓越（合金炉、共振晶化仪、熔炼冶金炉、器械组合仪、电路蚀刻仪、粉碎仪），新增跃升 3 线 / 卓越 5 线的通用多线机器框架与对应 GUI；机器升级插件倍率表改为指数成长（速度最高 24×、容量最高 10×、能耗最低 0.1×）；补齐新等级方块、掉落、模型、GUI 与四语名称；版本标记为 `0.0.15b_A_261213_a`。
- `0.0.15a_A_261208_c`：新增机器升级插件系统（速度、能量存储、能量消耗三种插件，单机最多 8 个；机器 GUI 插件悬浮窗支持安装/取出与 NBT 持久化，倍率查表已预留，当前为 1.0 占位倍率）；新增机器物品面 I/O 配置（按相对面设置物品输入/输出/双向/阻断，并接入面配置弹窗分类标签）；提取 JEI 通用进度箭头并更新机器 GUI 贴图；补充升级系统 GameTest；主版本号提升为 `0.0.15a`。
- `0.0.14e_A_261208_b`：新增太阳能、地磁与热力发电机全等级器械组合仪合成配方（支持消耗上一级发电机时继承内部能量与相对面配置数据）；重构存储单元双向（`输入/输出`）面传输逻辑，取消相邻单元半数均分并改为优先填满直接相邻的更高等级单元（同级停传、创造单元不参与双向等级排序）；使用 Minecraft 原版风格窗体与按钮贴图重构面配置小窗，支持按机器类型分栏展示与 3×3 展开式六面切换；主版本号提升为 `0.0.14e`。
- `0.0.14d_A_261208_a`：将 `ResonanceCrystallizingRecipe` 输出迁移为 `ItemStackReference` 并修复生成 AE2 赛特斯石英晶体共振晶化兼容配方；新增强化/跃升/卓越物品、能量与流体存储单元的器械组合仪配方；新增黄昏矿石（`c:ores/dusk`）熔炼/高炉烧制黄昏羽毛配方；更新流体存储单元（初始–创造）方块贴图；主版本号提升为 `0.0.14d`。
- `0.0.14c_B_261207_d`：新增物品存储单元 卓越（486 格，分 2 页 × 243 格，翻页界面）；新增物品、能量、流体存储单元 初始 的生存合成配方；移除热力发电机强化/跃升/卓越旧合成配方；更新初始级存储单元贴图与四语名称；版本标记为 `0.0.14c_B_261207_d`。
- `0.0.14c_A_261207_c`：新增青铜锭/块/粒、青铜粉及完整标签与压缩/分解、粉碎、熔炼/高炉、合金炉配方；新增粗锡/粗铅/粗银块及压缩/分解配方；新增流体存储单元 创造（空态销毁输入、满态无限输出并可选择全部已注册流体）；新增存储单元统一 tooltip 与等级名称配色；主版本号提升为 `0.0.14c`。
- `0.0.14b_A_261207_b`：新增能量存储单元 创造（空 / 满两态、充放电槽、相对面 I/O、创造栏双物品、恒定电量与 NBT）；拆分「核龙科技 存储单元」创造栏；所有机器的能源/放电/电源槽统一为从物品抽电；配置手柄支持创造能量单元；更新机器顶部与流体存储单元贴图；新增 `clientDebug` 运行配置（`suspend=n`、5005 端口）；主版本号提升为 `0.0.14b`。
- `0.0.14a_A_261207_a`：能量存储单元补齐卓越级（32,000,000,000 FE / 256,000,000 FE/t）；新增流体存储单元初始至卓越（25,600–20,480,000 mB），支持单流体、六面推拉、容器槽与便携流体能力；新增方块内流体观察窗渲染与按比例平铺的 GUI 流体显示；`.gitignore` 忽略 `plan/`；主版本号提升为 `0.0.14a`。
- `0.0.13a_A_261205-261206_a-a`：新增 12 种金属粉物品（含核龙、腾龙、烬龙金属粉）与 `c:dusts/*` 标签；通过粉碎仪实现金属锭 → 金属粉 1:1，通过熔炉、高炉与熔炼冶金炉实现金属粉 → 金属锭 1:1；修正能量面主动传输仲裁，使加工机器可被相邻发电机与能量存储单元主动供能；更新部分机器贴图；新增正版登录客户端运行配置 `runClientAuth`；主版本号提升为 `0.0.13a`。
- `0.0.12a_A_261205_a`：热力发电机扩展至强化、跃升与卓越，跃升及卓越支持更多热源；新增黄昏花与盆栽黄昏花并接入世界生成；重构机器与发电机贴图为分等级分面模型（含热力发电机点亮模型），拆分机器创造栏；统一 CLI `Generation` 等级名称为首字母大写；补充配方、标签、掉落、四语名称与 GameTest；主版本号提升为 `0.0.12a`。
- `0.0.11a_D_261202_e`：四种黄昏矿石方块增加光照等级 `14` 的自发光。
- `0.0.11a_C_261202_d`：调整末地黄昏矿生成：替换目标改为精确匹配末地石，每区块尝试次数提升为 `12`，生成高度收紧为 `Y = 20 ~ 72`。
- `0.0.11a_B_261202_c`：注册并实现主世界、深板岩、下界、末地四种黄昏矿石；掉落黄昏羽毛，受时运影响，精准采集掉落矿石本身；补齐 `c:ores/dusk`、岩层、镐挖掘与铁镐等级标签及四语名称；接入主世界普通/稀有、下界与末地黄昏矿世界生成与群系修饰器；修复放置特征重复注册并补齐双语注释。
- `0.0.11a_A_261202_b`：新增主世界锡矿石（含深板岩锡矿石）自然生成系统，完成 `ModConfiguredFeatures`、`ModPlacementFeature`、`ModBiomeModifiers` 与 `ModWorldgenProvider` Datagen 接入（矿脉大小 `12`、每区块 `12` 次、`Y = -64 ~ 128` 均匀分布），生成世界生成与群系修饰器 JSON 并补全双语注释；主版本号提升为 `0.0.11a`。
- `0.0.10b_A_261202_a`：实现粉碎仪 初始（方块、方块实体、菜单、界面、合成配方、`coraconic:crushing` 配方类型与 JEI 分类）；为全部加工机器与发电机补全水平朝向（`FACING`）及初始级分面占位贴图；将能量输入/输出调控重构为基于相对面（上/下/左/右/前/后）的通用系统并接入全部加工机器、热力发电机与配置手柄；同步更新 GameTest 与文档；主版本号提升为 `0.0.10b`。
- `0.0.10a_A_261201_g`：新增能量中心芯片 初始、热力发电机 初始、合金炉 初始、器械组合仪 初始与电路蚀刻仪 初始的合成配方；补充合成配方生成器注释；主版本号提升为 `0.0.10a`。
- `0.0.9e_A_261201_f`：重构客户端包结构，将界面按机器、存储、发电机与组件归入 `client.screen.machine`、`client.screen.storage`、`client.screen.generator`、`client.screen.widget`，JEI 分类与 `CoraconicJeiPlugin` 归入 `client.jei`，客户端事件归入 `client.event`；主版本号提升为 `0.0.9e`。
- `0.0.9c_C_261201_e`：新增 AE2 兼容配方生成器，提供逻辑、计算与工程处理器电路蚀刻配方；扩展 Mekanism 电路蚀刻兼容链为基础 → 高级 → 精英 → 终极控制电路；补齐 AE2 生成器注释；版本标记为 `0.0.9c_C_261201_e`。
- `0.0.9c_B_261201_d`：分离电路蚀刻原料与器械组合原料，新增 `CircuitEtchingIngredient`；电路蚀刻配方结果改为 `ItemStackReference`，支持无目标模组依赖的跨模组输出；新增 Mekanism 电路蚀刻兼容配方（1 锇锭 + 1 红石 → 1 基础控制电路）；版本标记为 `0.0.9c_B_261201_d`。
- `0.0.9d_A_261201_c`：改造跨模组兼容配方 Datagen，使用 ResourceLocation 表示跨模组输入与输出，支持未安装目标模组时生成完整配方；新增 Mekanism 灌注合金与强化合金兼容配方，并保留 `mod_loaded` 运行时条件；主版本号提升为 `0.0.9d`。
- `0.0.9c_A_261201_b`：注册钢锭、钢粒与钢块；加入钢块/钢锭/钢粒的压缩与分解配方，以及合金炉炼钢配方；钢块接入信标底座、镐挖掘与铁工具等级标签；补齐四语名称、创造栏、模型、掉落表与文档；主版本号提升为 `0.0.9c`。

### 快速开始

1. 在创造模式中打开 `核龙科技`、`核龙科技 机器`、`核龙科技 存储单元` 创造栏，可分别找到材料、晶体与矿石方块，全部加工机器与发电机（合金炉、共振晶化仪、熔炼冶金炉、器械组合仪、电路蚀刻仪、粉碎仪、热力发电机、太阳能发电机与地磁发电机），以及物品、能量（含创造）与流体三类存储单元。
2. `核龙科技工具` 创造栏包含四种材料的完整五件套工具与 `配置手柄`。
3. 所有加工机器、发电机与存储单元放置时正面均朝向玩家，可使用 `配置手柄` 旋转、扳手拆除或配置能量面；也可直接在机器 GUI 左侧外部上方的 `I/O` 弹窗中配置上、下、左、右、前、后六个相对面的能量模式。
4. 能量单元物品既可以直接放置，也可以放入其他能量单元、加工机器或发电机的充/放电槽位中交互；悬浮物品即可查看电量。

### 已实现内容

#### 材料与基础物品

- 锡、铅、银、钢、硅、晶圆、澄澈晶圆、黄昏羽毛、核龙金属、腾龙金属、烬龙金属、玫瑰金与琥珀金
- 对应的金属锭与金属粒；锡、铅、银的粗矿物品
- 常金属核心、核龙金属核心、腾龙金属核心、烬龙核心、效应放大核心、空间放缩核心、相位同步核心、质能补偿核心、中枢计算核心
  - 五个特殊核心（效应放大、空间放缩、相位同步、质能补偿、中枢计算）当前仅通过创造模式获取，暂未添加合成配方
- 能量中心芯片 初始–卓越
- 运算电路 初始–卓越
- 核龙元素、腾龙元素、烬龙元素
- 核龙金刚晶体、腾龙金刚晶体、烬龙金刚晶体
- 烬龙系列物品、方块物品与黄昏羽毛具有抗火属性
- `hcv2` 自定义食物（以 8 个附魔金苹果 + 1 个腾龙金属块合成）

#### 工具与配置手柄

- 四种材料（锡、铅、核龙金属、腾龙金属）各五件套，共 20 种工具：
  - 剑、镐、斧、锹、锄
- 全部工具均有合成配方、解锁进度、手持模型与四语名称，并归入独立 `核龙科技工具` 创造栏
- **配置手柄**：`Shift + 滚轮` 在 **旋转 / 扳手 / 配置** 模式间循环；支持全部 `TieredMachine` 机器/发电机/能量存储单元与 `ItemStorageUnitBlock`（物品存储单元仅支持旋转与扳手）：
  - 旋转模式：右键顺时针旋转，Shift + 右键逆时针旋转
  - 扳手模式：右键正常交互，Shift + 右键直接拆除功能方块
  - 配置模式：不与功能方块正常交互；右键查看所点相对面的能量模式并打印到聊天栏，Shift + 右键按机器允许的模式顺序循环切换
- 工具数值仍处于早期平衡阶段

#### 方块、朝向与世界

- 金属块：锡块、铅块、银块、钢块、青铜块、核龙金属块、腾龙金属块、烬龙金属块、玫瑰金块、琥珀金块（其中锡块、铅块、钢块、核龙金属块、腾龙金属块与青铜块可作为信标底座）
- 矿石方块：锡矿石、铅矿石、银矿石及其深板岩变种（掉落与标签已完成；**锡矿石与深板岩锡矿石已实现主世界自然生成**，矿脉大小 12、每区块 12 次尝试、`Y = -64 ~ 128` 均匀分布；铅矿石、银矿石暂未实现自然生成）
- **方块朝向与贴图**：
  - 全部加工机器、发电机与三类存储单元均支持水平朝向（`FACING`），放置时正面朝向玩家
  - 全部加工机器与发电机当前统一使用初始级分面占位贴图（`primitive_machine_{bottom,top,back,side}`），尚未绘制专属正面的机器暂以 `primitive_smelting_metallurgy_machine_front` 作为正面占位
  - 能量存储单元保留各自独立立方体贴图；物品存储单元保留手写 Blockbench 模型与分级纹理

#### 相对面能量 I/O 配置体系

- 除物品存储单元外，**全部加工机器、发电机与能量存储单元**均已接入基于 `EnergyRelativeFace` 的逐面能量调控：
  - 六个相对面分别为：**上面、下面、左面、右面、前面、后面**（左/右按玩家面向机器正面看过去时的视角定义，例如方块朝北放置时：前=北、后=南、左=东、右=西）
  - 配置直接存储在方块实体的相对面槽位中，使用配置手柄旋转方块时，各相对面的模式绑定会随正面朝向同步旋转
  - 所有支持该系统的界面均在 GUI 左侧外部上方共享统一的 `I/O` 按钮与弹窗（左键正向循环、右键反向循环，展开不遮挡物品栏或界面主体），并与配置手柄的配置模式共用同一套数据
- **按机器类型的模式与传输规则**：
  - **能量存储单元**：默认全面 `输入/输出`，支持 `输入 / 输出 / 输入/输出 / 阻断` 四态切换；在 tick 中按面主动推拉，当常规存储单元通过双向（`输入/输出`）面直接相邻联通时，不再均分平衡存量，而是由低等级优先填满直接相邻的更高等级单元（同级停传；创造单元不参与双向等级排序）
  - **发电机（太阳能 / 地磁 / 热力）**：默认全面 `输出`，支持 `输入 / 输出 / 输入/输出 / 阻断` 四态切换，并在 tick 中按面主动向相邻方块供电（`输入/输出` 与单向接口全速匹配，不再半数均分）
  - **加工机器（合金炉 / 共振晶化仪 / 熔炼冶金炉 / 器械组合仪 / 电路蚀刻仪 / 粉碎仪）**：默认全面 `输入`，仅在 `输入 ↔ 阻断` 间切换；仅通过 `Capabilities.EnergyStorage.BLOCK` 进行被动接收门控，不主动向相邻方块抽电

#### 物品存储单元

四个等级均为固定 9 行，列数随等级增加：

| 等级 |              槽位 | 界面尺寸 | 说明                     |
| ---- | ----------------: | -------- | ------------------------ |
| 初始 |       81（9×9） | 176×276  | 初始物品存储             |
| 强化 |     162（9×18） | 338×276  | 强化物品存储             |
| 跃升 |     243（9×27） | 500×276  | 跃升物品存储             |
| 卓越 | 486（2 页 × 9×27） | 500×276  | 卓越物品存储，分页显示   |

- 物品存储单元的显示名沿用等级后缀形式（初始 / 强化 / 跃升 / 卓越），但不接入机器 Tier 系统
- 卓越级共 486 格，分为 2 页，每页 243 格，通过界面右上角翻页按钮切换
- 支持漏斗、管道等自动化设施通过 `Capabilities.ItemHandler.BLOCK` 访问
- 破坏方块、创造模式破坏与中键选取时，库存写入 `minecraft:container` 组件，放置后恢复
- 物品 tooltip 显示内容是否已保存以及非空槽位数量；物品栏与快捷栏以黄色耐久条显示已占用槽位比例
- 大范围拖拽限制为单次最多 120 个槽位，避免 `container_click` 数据包超过 128 项上限
- 初始级已有生存合成配方；强化及以上尚未添加

#### 能量存储单元

| 等级 |              容量 |         传输速率 |
| ---- | ----------------: | ---------------: |
| 初始 |     32,000,000 FE |   4,000,000 FE/t |
| 强化 |    320,000,000 FE |  16,000,000 FE/t |
| 跃升 |  3,200,000,000 FE |  64,000,000 FE/t |
| 卓越 | 32,000,000,000 FE | 256,000,000 FE/t |

- 提供充电槽（向物品输出）与放电槽（从物品吸收）、能量条与玩家背包
- 能量显示在 `k FE` / `M FE` / `G FE` 阈值上保留两位小数，按住 Shift 显示完整 FE 数值
- 跃升与卓越等级容量超过 `Integer.MAX_VALUE` 时会拆分为多个 int 范围内的能量段按不同世界面暴露；GUI 与内部充放电使用完整 long 值
- 物品形态注册 `Capabilities.EnergyStorage.ITEM`，最大堆叠为 1，破坏/拾取保留能量、内部槽位与六个相对面配置，物品栏显示绿色电量条与 tooltip
- **能量存储单元 创造**（空 / 满两态，对应两个创造栏物品）：空状态恒为 `0 FE`（无限接收并销毁能量，默认全面输入），满状态恒为 `2,147,483,647 FE`（无限输出能量，默认全面输出）；复用能量单元界面（含充/放电槽与 `I/O` 相对面配置）、支持配置手柄配置/拆除、方块与物品充放电不修改自身电量
- 初始级已有生存合成配方；强化及以上尚未添加

#### 流体存储单元

| 等级 |     容量 (mB) | 单面传输速率 (mB/t) |
| ---- | ------------: | ------------------: |
| 初始 |     25,600 mB |            512 mB/t |
| 强化 |    512,000 mB |          1,024 mB/t |
| 跃升 |  1,024,000 mB |         20,480 mB/t |
| 卓越 | 20,480,000 mB |         40,960 mB/t |

- 单一流体储罐：空罐接受任意流体，已有流体时仅接受同种流体且不混合
- 每个服务器 tick 自动处理填充/抽取容器槽，并按六个相对面模式（`输入 / 输出 / 输入/输出 / 阻断`）主动推拉相邻流体方块；常规流体存储单元通过双向面直接相邻联通时不再均分平衡，而是优先填满直接相邻且流体兼容的更高等级单元（同级停传）
- 客户端观察窗按液量比例平铺渲染对应流体材质与着色，支持悬停提示及 Shift 查看完整 mB 数值
- 物品形态注册 `Capabilities.FluidHandler.ITEM`，最大堆叠为 1，破坏/拾取保留流体、内部槽位与六个相对面配置
- **流体存储单元 创造**：容量 `2,147,483,647 mB`；空态销毁所有输入流体（默认全面输入），满态按 `2,147,483,647 mB` 无限输出对应流体并销毁同种输入流体（默认全面输出），自身内容量保持不变；`核龙科技 存储单元` 创造栏提供空单元及所有已注册源流体的满单元；复用流体单元界面、中空观察窗渲染与六面 I/O 配置
- 初始级已有生存合成配方；强化及以上尚未添加

#### 加工机器

| 机器       | 等级 |         能量缓存 |      最大输入 | 槽位构成                           | 配方类型 / 备注                                             |
| ---------- | ---- | ---------------: | ------------: | ---------------------------------- | ----------------------------------------------------------- |
| 合金炉     | 初始 |     `160,000 FE` |  `5,000 FE/t` | 3 原料 + 1 成品 + 1 放电槽         | `coraconic:alloying`；初始级已有合成配方                    |
| 合金炉     | 强化 |     `320,000 FE` | `10,000 FE/t` | 3 原料 + 1 成品 + 1 放电槽         | 同上                                                        |
| 合金炉     | 跃升 |   `1,040,000 FE` | `40,000 FE/t` | 3 条生产线（各 3+1）+ 1 共享放电槽 | 并行 3 线，速度为强化版 `1.2x`，单次配方总耗能不变          |
| 共振晶化仪 | 初始 |     `320,000 FE` |    `500 FE/t` | 2 原料 + 1 成品 + 1 放电槽         | `coraconic:resonance_crystallizing`；放电槽向缓存供电       |
| 共振晶化仪 | 强化 |     `640,000 FE` |  `1,000 FE/t` | 2 原料 + 1 成品 + 1 放电槽         | 同上                                                        |
| 熔炼冶金炉 | 初始 |     `160,000 FE` |  `5,000 FE/t` | 1 原料 + 1 成品 + 1 电源槽         | 复用原版 `smelting` 配方，固定 `2 FE/t`，无燃料无经验       |
| 熔炼冶金炉 | 强化 |     `320,000 FE` | `10,000 FE/t` | 1 原料 + 1 成品 + 1 电源槽         | 同上                                                        |
| 器械组合仪 | 初始 | `128,000,000 FE` |  `9,800 FE/t` | 5 原料 + 1 成品 + 1 放电槽         | `coraconic:instrument_assembling`；初始级已有合成配方       |
| 器械组合仪 | 强化 | `256,000,000 FE` | `19,600 FE/t` | 5 原料 + 1 成品 + 1 放电槽         | 同上；采用最大流匹配处理竞争原料                            |
| 电路蚀刻仪 | 初始 | `128,000,000 FE` |  `9,800 FE/t` | 5 原料 + 1 成品 + 1 放电槽         | `coraconic:circuit_etching`；初始级已有合成配方             |
| 电路蚀刻仪 | 强化 | `256,000,000 FE` | `19,600 FE/t` | 5 原料 + 1 成品 + 1 放电槽         | 同上                                                        |
| 粉碎仪     | 初始 |     `160,000 FE` |  `5,000 FE/t` | 1 原料 + 1 成品 + 1 放电槽         | `coraconic:crushing`；已有合成配方与测试配方（圆石 → 沙砾） |

> 所有加工机器均在破坏（含创造模式破坏）与中键选取时保留缓存能量、槽位内容、加工进度与相对面 I/O 配置；能源/放电/电源槽均从槽内可提取能量的物品抽电输入机器缓存。

#### 发电机

- **热力发电机 初始**（已有合成配方）：
  - 能量缓存 `96,000 FE`，每面最大输入/输出 `600 FE/t`，输出槽充能 `600 FE/t`，热量缓存 `640,000`
  - 燃料槽接受熔炉燃料或含可燃流体的容器（每次消耗 `1000 mB`，按桶装熔炉燃烧时间 `1 tick = 1` 热量转化并保留容器）
  - 发电模式优先级：`Mix > Initiactive > Passive > Null`
    - `Initiactive`：每 tick 最多消耗 `40` 热量，每热量产 `2 FE`（满额 `80 FE/t`）
    - `Passive`：无可用热量且相邻存在熔岩或流动熔岩时，每格熔岩产 `10 FE/t`
    - `Mix`：同时存在热量与相邻熔岩时，消耗热量并按 `80 FE/t + 每格熔岩 5 FE/t` 发电
    - 缓存满时进入 `Null` 且不消耗热量
- **太阳能发电机 初始–卓越**（初始级已有器械组合配方）：
  - 缓存与输出速率：`96k / 600`（初始）、`192k / 1,200`（强化）、`480k / 2,400`（跃升）、`1,920k / 9,600`（卓越）
  - 功率覆盖 `Solar` / `Lunar` / `Reflection` / `Nether` / `Thunder` / `Radiation`（`Radiation` 仅卓越支持：主世界 `Y >= 315`、其余维度 `Y >= 250` 优先触发，产 `1,440 FE/t`）
  - 输出槽优先为可充能物品充电，破坏方块保留能量与相对面配置（输出槽物品单独掉落）
- **地磁发电机 初始–卓越**（暂无生存配方）：
  - 缓存、输出与物品充能速率对齐同级太阳能发电机
  - 发电速率（Overworld / Nether / End）：初始 `2 / 3 / 6`、强化 `6 / 16 / 32`、跃升 `32 / 56 / 112`、卓越 `112 / 320 / 640 FE/t`
  - 触发条件：主世界 `Y < -59` 且正下方为基岩；下界/其他维度 `Y < 6` 且正下方为基岩；末地 `Y < 6` 且正下方为空方块

#### 配方、跨模组兼容、JEI 与战利品

- **基础配方与机器配方**：
  - 金属块 ↔ 金属锭（9:1）、金属锭 ↔ 金属粒（1:9）
  - 粗矿与矿石（锡/铅/银及深板岩变种）熔炉/高炉冶炼（`0.7` 经验）；黄昏矿石（含深板岩、下界、末地）熔炉/高炉冶炼为黄昏羽毛（`0.7` 经验）；晶圆熔炼/高炉烧制澄澈晶圆（`0.2` 经验，`300 ticks`）
  - 核心、元素、金属锭、工具、`hcv2`、`配置手柄`、`能量中心芯片 初始` 与初始级加工/发电机器合成配方（详细数值与配方清单见 [VALUE_LIST.md](VALUE_LIST.md)）
  - 合金炉配方：下界合金锭、核龙/腾龙/烬龙金属锭、玫瑰金锭/块、琥珀金锭/块、青铜锭/块、钢锭（木炭/煤炭）
  - 共振晶化仪配方：钻石/石英/绿宝石增殖、核龙/腾龙金刚晶体
  - 器械组合仪配方：`太阳能发电机 初始`
  - 电路蚀刻仪配方：晶圆/澄澈晶圆蚀刻运算电路 初始、四阶运算电路与四阶能量中心芯片升级链
  - 粉碎仪配方：圆石 → 沙砾（测试配方）
- **跨模组兼容配方（无编译依赖，按 `mod_loaded` 运行时条件加载）**：
  - **AE2 兼容**：电路蚀刻仪合成逻辑、计算与工程处理器（`ae2_compat/*`）
  - **Mekanism 兼容**：合金炉合成灌注合金、强化合金、原子合金；电路蚀刻仪合成基础 → 高级 → 精英 → 终极控制电路（`mekanism_compat/*`）
- **JEI 集成**：[CoraconicJeiPlugin](src/main/java/aestastel/coraconic/client/jei/CoraconicJeiPlugin.java) 已实现合金炉、共振晶化仪、器械组合仪、电路蚀刻仪、粉碎仪与熔炼冶金炉共 6 个配方分类与催化剂注册（熔炼冶金炉同时注册为原版熔炼催化剂）
- **标签与全局战利品规则**：
  - 通用标签：`c:ingots`、`c:nuggets`、`c:raw_materials`、`c:ores`、`c:ores_in_ground`、`c:storage_blocks`、`c:elements`、`c:gems`、`c:silicon`、`c:wafer`、`c:wafers`、`c:circuits`、`c:tools`、`c:foods`
  - 工具同步接入原版 `minecraft:swords`、`pickaxes`、`axes`、`shovels`、`hoes`
  - `c:ores` 有 `10%` 概率额外掉落 1 个核龙元素；石头/深板岩/下界岩/末地石有 `0.2%` 概率额外掉落 1 个核龙元素；凋灵/末影龙/坚守者/远古守卫者掉落 `3–5` 个腾龙元素

#### 本地化与数据生成

- 本地化支持：`en_us`、`zh_cn`、`zh_hk`、`zh_tw`
- 数据生成器（[DataGenerators.java](src/main/java/aestastel/coraconic/common/datagen/DataGenerators.java)）覆盖：方块状态与模型（手写物品存储模型除外）、物品模型、方块/物品/实体标签、合成/冶炼/机器/跨模组兼容配方及解锁进度、方块战利品表、全局战利品修饰器与世界生成数据包条目（配置特征、放置特征与群系修饰器）

### 开发进度

| 模块           | 状态         | 说明                                                                       |
| -------------- | ------------ | -------------------------------------------------------------------------- |
| 金属与基础材料 | 完成         | 10 种金属/合金、硅/晶圆、元素、核心、芯片、电路与金刚晶体                   |
| 矿石方块       | 部分完成     | 锡矿石（含深板岩）已接入自然生成；铅/银矿石方块、掉落与标签完成            |
| 工具与手柄     | 完成         | 20 种工具与配置手柄（旋转/扳手/配置模式）；工具数值待平衡                  |
| 物品存储       | 完成         | 三级容量、GUI、组件保存、自动化能力与自定义 Blockbench 模型                |
| 能量存储       | 完成         | 四级容量、GUI、多段能量、相对面 I/O、线缆能力与物品充放电                  |
| 流体存储       | 完成         | 四级容量、GUI 流体平铺、相对面推拉、容器槽与便携流体能力                   |
| 发电机         | 完成         | 热力（初始）、太阳能（初始–卓越）、地磁（初始–卓越）与相对面 I/O           |
| 加工机器       | 完成核心框架 | 合金炉、共振晶化仪、熔炼冶金炉、器械组合仪、电路蚀刻仪、粉碎仪与相对面 I/O |
| 配方与兼容     | 大部分完成   | 各类机器、基础合成与 AE2/Mekanism 兼容就绪；部分机器/存储缺生存配方        |
| JEI 支持       | 完成         | 6 个独立配方分类、耗时/耗能展示与催化剂注册                                |
| 本地化与生成   | 完成         | 四语本地化、`runData` 全量生成与 NeoForge GameTest 校验                    |
| 世界生成       | 部分完成     | 主世界锡矿（含深板岩）已实现自然生成；铅矿、银矿待实现                     |
| 盔甲           | 未开始       |                                                                            |

### 已知问题

- 铅矿与银矿尚未自然生成（锡矿石已可在主世界自然生成），铅、银矿石目前只能通过创造模式或调试手段获取。
- 三类存储单元、五个特殊核心、共振晶化仪、熔炼冶金炉、地磁发电机及强化/跃升/卓越等级机器与发电机尚未补齐生存模式合成配方。
- 加工机器与发电机当前使用初始级分面占位贴图，部分专属正面与高等级贴图尚未绘制；粉碎仪 GUI 贴图暂复用熔炼冶金炉布局。
- 工具攻击力、攻击速度、等级与耐久仍处于早期平衡阶段。
- 本版本不兼容过去存档（包括相对面 I/O 存储结构变更）。
- 能量与物品存储单元允许嵌套存放；这是当前设计行为，不提供防嵌套限制。

### 后续计划

- [x] 实现锡矿石（含深板岩变种）的主世界自然生成
- [ ] 实现铅矿与银矿的自然生成
- [ ] 扩展粗矿粉碎处理与自动化加工链配方
- [ ] 补齐存储单元、特殊核心及高阶机器/发电机的生存模式合成配方
- [ ] 绘制各机器与各等级专属方块贴图及粉碎仪专用 GUI 贴图
- [ ] 添加盔甲
- [ ] 平衡工具、机器耗能与材料数值

### 构建与运行

```powershell
.\gradlew.bat compileJava
.\gradlew.bat runClient
.\gradlew.bat runData
.\gradlew.bat runGameTestServer
```

> `runData` 与 `runGameTestServer` 当前均可正常完成；手写物品存储方块模型已做跳过处理。

### 许可

本项目采用 [MIT License](LICENSE)。

Copyright (c) 2026 Aestastel

---

## English

### Overview

Coraconic Tech is an early-development NeoForge tech mod for Minecraft 1.21.1. Current content revolves around tin, lead, silver, steel, bronze, silicon, coraconic metal, aviraconic metal, emberaconic metal, rose gold, and amber gold, featuring tiered item, energy, and fluid storage units, six processing machine families, three generator families, relative-face (`Top/Bottom/Left/Right/Front/Back`) energy/fluid I/O configuration, JEI recipe integration, dependency-free cross-mod compatibility recipes, full data generation, and NeoForge GameTests.

### Target Environment

- Minecraft 1.21.1
- NeoForge 21.1.259+
- Java 21
- Gradle

### Current Version and Status

- `mod_version`: `0.0.19b`
- Latest version commit: `0.0.19b_A_261220_b`
- Last updated: 2026-12-20
- Early development: registry names, recipes, stats, textures, and data formats may still change
- **This version is not compatible with previous saves** (including the switch to relative-face storage with no NBT migration)

### Recent Changes

- `0.0.19b_A_261220_b`: reshaped the Void Ore Extractor upper structure into minimal 45° diagonal vaulted ribs (`3×4×3` / `5×5×5` / `7×6×7` / `9×7×9`, reducing upper frame blocks to `3/9/9/13` and deriving `notifyNearbyCores` bounds dynamically from `VoidExtractorProfile`); fixed `VoidMiningPoolManager` to discover modded non-`OreConfiguration` ore features (such as `mekanism:ore`) via a generic `ConfiguredFeature.DIRECT_CODEC` JSON scanner filtering `#c:ores` outputs (auto-discovering all 10 Mekanism overworld ores), raised sync payload decode limits to `4096`, and added pool resolution logging; extracted zero-tick universal multiblock ports (`MultiblockPortType`, `MultiblockPortHost`, `MultiblockPortBlock`, `MultiblockPortBlockEntity`), registering `multiblock_{energy,item}_{input,output}_port` and `multiblock_blank_port`, migrating Void Extractor off its legacy dedicated ports, and updating validation, hologram previews, loot tables, pickaxe tags, and four-language localizations; redrew low-glare matte steel frame textures, color-coded universal port/blank-port textures, and distinct 6-face obsidian/metallic Void Extractor core textures (`front`/`side`/`top`/`bottom`, idle & active) with the downward emitter lens locked to `Direction.DOWN` via Y-only rotation; all 47 GameTests pass; raised the main mod version to `0.0.19b`.
- `0.0.19a_A_261220_a`: implemented Void Ore Extractor Phases 1–4 (four-tier cores and frames spanning `3×3×3` to `9×6×9` with `4/8/16/24` module slots and `2/4/6/8` port slots, 2 untiered I/O ports, 5 untiered functional modules, dynamic worldgen `OreConfiguration` + datapack mining pool merging, dual-tab GUI with ore-based blacklist/whitelist filtering, 30% filtered energy refund, precision/fortune exclusivity, hologram preview, vertical tier laser beam, JEI mining pool category, and the Installation Rod auto-frame builder); completed Active Miner Phases 3–4 (control/filter GUI, bounds renderer, 18-part models & full multiblock item renderer, `#c:ores`-only Backfill upgrade, Solidification upgrade, and extract-only item port protection); polished upgrade panel supported-list submenu, vanilla rounded GUI corners, draggable persistent I/O & upgrade sub-windows, and symmetric relay/forwarder top textures; all 47 GameTests pass; raised the main mod version to `0.0.19a`.
- `0.0.18a_A_261219_a`: implemented Active Miner Phases 1–2 (single-entity `3×2×3` multiblock with 1 master core `active_miner` and 17 entity-less `active_miner_part` frames, placement obstruction check, 18-block interaction forwarding & multiblock reach check, re-entrant-safe dismantle, Configurance Handle rotation/wrench support, exterior-only `ENERGY_PORT` / `ITEM_PORT` capability proxies, tag/block/mod-id whitelist/blacklist filters defaulting to `#c:ores`, chunk-safe streaming scan cursor, bedrock/fluid/BE protection, real loot drops with silk touch & solid-block replacement, auto-eject, upgrade plugin scaling, and `block_entity_data` break-drop preservation); added Phase 1–2 GameTests and datagen outputs; raised the main mod version to `0.0.18a`.
- `0.0.17e_A_261217_a`: migrated processing line counts across all six machine families (Alloying, Resonance Crystallizing, Smelting-Metallurgy, Instrument Assembling, Circuit Etching, Crushing) to Primitive `1` / Enhanced `3` / Ascendant `5` / Superior `7` while keeping all existing speed multipliers and energy parameters unchanged; moved Enhanced tiers onto the multi-line architecture, drew six 7-line Superior GUI backgrounds (`276px` tall), and kept all multi-line energy bars at the Primitive `54px` height vertically centered with the discharge slot; updated GameTests; raised the main mod version to `0.0.17e`.
- `0.0.17d_A_261216_a`: rebalanced Coraconic and Aviraconic basic tools around fragile, low-damage, high-enchantability profiles (`48` durability / `1.8F` speed / wood mining tier / `24` enchantability for Coraconic; `96` durability / `3.0F` speed / stone mining tier / `256` enchantability for Aviraconic); tuned per-tool damage lower while keeping attack speeds `+0.3–0.4` faster than vanilla, switched anvil repair items to Coraconic and Aviraconic Elements, generated the corresponding mining restriction block tags, and added tool GameTests; raised the main mod version to `0.0.17d`.
- `0.0.17c_A_261215_c`: converted Relays and Emitters into vertically symmetric floating nodes that dynamically grow mounting struts and collision shapes toward adjacent full blocks; updated energy/fluid/item transfer accent colors; fixed Item Storage Unit inventories above the vanilla 256-slot limit by storing contents in `block_entity_data` while remaining compatible with legacy `container` components; scaled the Mekanism circuit etching compatibility recipes to 8× input/output with matching energy; version marked as `0.0.17c_A_261215_c`.
- `0.0.17b_A_261215_b`: added the Transfer Terminal GUI with Input/Output/Blocked mode switching, live energy and fluid buffer bars, and compact 8-column paginated item slots (8/48/96/128); added transfer-link world rendering and role-specific trim textures, and refreshed node models and loot; added related GameTests; version marked as `0.0.17b_A_261215_b`.
- `0.0.17a_A_261215_a`: added the wireless transfer system for item, fluid, and energy media across Primitive–Superior tiers, with Terminal, Relay, Emitter, and Forwarder nodes plus the Transfer Linker; supports same-dimension wireless links and relay extension, cross-dimension channel forwarding, terminal input/output/blocked modes, emitter target face binding, and the forwarder routing GUI; added 48 node blocks with models, loot, tags, and four-language names; raised the main mod version to `0.0.17a`.
- `0.0.16b_A_261214_b`: added dedicated multi-face textures for Ascendant and Superior machines; heat generators now expose fluid fuel capability with independent per-face fluid I/O; integrated the fluid tab and `FluidIOConfigurable` support into the face-config popup; refreshed lead/deepslate lead ore and upgrade plugin textures; added related GameTests; version marked as `0.0.16b_A_261214_b`.
- `0.0.16a_A_261214_a`: renamed the Alloying Machine to Alloying Furnace and the Smelting-Metallurgy Machine to Smelting-Metallurgy Furnace, updating block IDs, recipes, textures, models, and four-language names; added the Batch Upgrade Plugin and batch processing so one cycle can process multiple recipe batches; refreshed the upgrade panel texture; version marked as `0.0.16a_A_261214_a`.
- `0.0.15b_A_261213_a`: extended all processing machines to Superior (Alloying, Resonance Crystallizing, Smelting-Metallurgy, Instrument Assembling, Circuit Etching, and Crushing), added a generic Ascendant 3-line / Superior 5-line machine framework with dedicated GUIs; changed machine upgrade multipliers to exponential curves (speed up to 24×, capacity up to 10×, energy use down to 0.1×); added the new tiers' blocks, loot, models, GUIs, and four-language names; version marked as `0.0.15b_A_261213_a`.
- `0.0.15a_A_261208_c`: added the machine upgrade plugin system (speed, energy storage, and energy consumption plugins, up to 8 per machine, with a floating install/extract panel and NBT persistence; multiplier tables are reserved and currently use 1.0 placeholders); added per-relative-face item I/O configuration for machines (input/output/both/blocked) integrated into the face-config tabs; extracted a shared JEI progress arrow and refreshed machine GUI textures; added upgrade-system GameTests; raised the main mod version to `0.0.15a`.
- `0.0.14e_A_261208_b`: added Instrument Assembling recipes for all Solar, Geomagnetic, and Heat Generator tiers with `inheritData` NBT/component preservation; replaced storage-unit bidirectional (`INPUT_OUTPUT`) half-balancing with direct-neighbor tier priority filling higher-tier units first (same-tier stops transferring, creative units excluded); refactored the face-configuration popup with vanilla-style panel/tab textures, vanilla `widget/button` sprites, extensible category tabs, and a 3x3 unfolded face grid; raised the main mod version to `0.0.14e`.
- `0.0.14d_A_261208_a`: migrated `ResonanceCrystallizingRecipe` results to `ItemStackReference` and restored AE2 Certus Quartz Crystal compat recipe generation; added Instrument Assembling recipes for Enhanced, Ascendant, and Superior Item, Energy, and Fluid Storage Units; added smelting/blasting recipes from Dusk Ores (`c:ores/dusk`) to Plume of Dusk; refreshed Fluid Storage Unit block textures (Primitive–Creative); raised the main mod version to `0.0.14d`.
- `0.0.14c_B_261207_d`: added Item Storage Unit Superior (486 slots across 2 pages of 243, with page controls); added survival crafting recipes for the Primitive Item, Energy, and Fluid Storage Units; removed the old Heat Generator Enhanced/Ascendant/Superior crafting recipes; refreshed Primitive storage unit textures and four-language names; version marked as `0.0.14c_B_261207_d`.
- `0.0.14c_A_261207_c`: added bronze ingot/block/nugget and bronze dust with tags, packing, crushing, smelting/blasting, and alloying recipes; added raw tin/lead/silver blocks with packing recipes; added the Fluid Storage Unit Creative (voids input when empty, infinite output when full, with selectable registered fluids); added shared storage-unit tooltips and tier-colored item names; raised the main mod version to `0.0.14c`.
- `0.0.14b_A_261207_b`: added Energy Storage Unit Creative with empty/full states, charge/discharge slots, relative-face I/O, two creative-tab items, fixed energy, and NBT persistence; split the Coraconic Tech Storage Units creative tab; unified all machine energy/discharge/power slots to drain inserted items; added Configurance Handle support for the creative unit; refreshed machine top and fluid storage unit textures; added the clientDebug run configuration (`suspend=n`, port 5005); raised the main mod version to `0.0.14b`.
- `0.0.14a_A_261207_a`: added Energy Storage Unit Superior (32,000,000,000 FE / 256,000,000 FE/t); added Fluid Storage Units Primitive–Superior (25,600–20,480,000 mB) with single-fluid storage, six-face push/pull, container slots, and portable fluid capability; added in-world fluid chamber rendering and ratio-tiled fluid GUI rendering; ignored `plan/`; raised the main mod version to `0.0.14a`.
- `0.0.13a_A_261205-261206_a-a`: added 12 metal dust items (including Coraconic, Aviraconic, and Emberaconic Dust) with `c:dusts/*` tags; added 1:1 ingot-to-dust crushing and 1:1 dust-to-ingot smelting through the furnace, blast furnace, and Smelting-Metallurgy Furnace; fixed active energy-face transfer arbitration so processing machines can be supplied by adjacent generators and energy storage units; refreshed several machine textures; added the authenticated `runClientAuth` run configuration; raised the main mod version to `0.0.13a`.
- `0.0.12a_A_261205_a`: extended Heat Generators to Enhanced, Ascendant, and Superior, with extended heat sources on the upper tiers; added Dusk Flower and Potted Dusk Flower with world generation; reworked machine and generator textures into per-tier multi-face models (including lit Heat Generator models) and split the machines creative tab; normalized CLI `Generation` tier names to title case; added recipes, tags, loot, four-language names, and GameTests; raised the main mod version to `0.0.12a`.
- `0.0.11a_D_261202_e`: made all four dusk ore variants emit light level `14`.
- `0.0.11a_C_261202_d`: tuned end dusk ore generation to match End Stone exactly, raised the attempt count to `12` per chunk, and narrowed the height range to `Y = 20..72`.
- `0.0.11a_B_261202_c`: registered the overworld, deepslate, nether, and end Dusk Ore variants; they drop a Plume of Dusk with fortune bonus, or the ore itself with silk touch; added `c:ores/dusk`, host-stone, pickaxe, and iron-tool tags plus four-language names; added overworld normal/rare, nether, and end dusk ore world generation and biome modifiers; fixed duplicate placed-feature registration and completed bilingual comments.
- `0.0.11a_A_261202_b`: added natural overworld generation for Tin Ore and Deepslate Tin Ore (`ModConfiguredFeatures`, `ModPlacementFeature`, `ModBiomeModifiers`, and `ModWorldgenProvider` datagen integration; vein size `12`, `12` attempts per chunk, uniform `Y = -64..128`), generated worldgen and biome modifier JSONs, and completed bilingual documentation comments; raised the main mod version to `0.0.11a`.
- `0.0.10b_A_261202_a`: implemented Crushing Machine Primitive (block, block entity, menu, screen, crafting recipe, `coraconic:crushing` recipe type, and JEI category); added horizontal `FACING` and primitive multi-face placeholder textures across all processing machines and generators; migrated energy face I/O configuration to relative faces (`Top/Bottom/Left/Right/Front/Back`) across all processing machines, generators, energy storage units, and the Configurance Handle; added GameTests and refreshed documentation; raised the main mod version to `0.0.10b`.
- `0.0.10a_A_261201_g`: added crafting recipes for the Primitive Energy Center Chip, Heat Generator, Alloying Furnace, Instrument Assembling Machine, and Circuit Etching Machine; documented the crafting recipe provider; raised the main mod version to `0.0.10a`.
- `0.0.9e_A_261201_f`: reorganized the client package, grouping screens under `client.screen.machine`, `client.screen.storage`, `client.screen.generator`, and `client.screen.widget`, moving JEI categories and `CoraconicJeiPlugin` to `client.jei`, and moving client events to `client.event`; raised the main mod version to `0.0.9e`.
- `0.0.9c_C_261201_e`: added the AE2 compatibility recipe provider with logic, calculation, and engineering processor circuit etching recipes; extended the Mekanism circuit etching compatibility chain from basic through advanced, elite, and ultimate control circuits; documented the AE2 provider; version marked as `0.0.9c_C_261201_e`.
- `0.0.9c_B_261201_d`: separated the circuit etching ingredient from the instrument assembling ingredient by adding `CircuitEtchingIngredient`; changed the circuit etching recipe result to `ItemStackReference` so compatibility outputs work without the target mod installed; added a Mekanism circuit etching compatibility recipe (1 Osmium Ingot + 1 Redstone → 1 Basic Control Circuit); version marked as `0.0.9c_B_261201_d`.
- `0.0.9d_A_261201_c`: reworked cross-mod compatibility recipe datagen to represent modded inputs and outputs as ResourceLocations, allowing complete recipe generation without the target mod installed; added Mekanism infused-alloy and reinforced-alloy compatibility recipes with runtime `mod_loaded` conditions; raised the main mod version to `0.0.9d`.
- `0.0.9c_A_261201_b`: registered Steel Ingot, Steel Nugget, and Steel Block; added steel block/ingot/nugget packing and unpacking recipes plus alloying steel recipes; added the Steel Block to beacon bases, pickaxe mining, and iron-tool tags; completed four-language names, creative entries, models, loot tables, and documentation; raised the main mod version to `0.0.9c`.

### Quick Start

1. Open the `Coraconic Tech`, `Coraconic Tech Machines`, and `Coraconic Tech Storage Units` creative tabs to find materials, crystals, and ore blocks; all processing machines and generators; and all item, energy (including creative), and fluid storage units.
2. The `Coraconic Tech Tools` tab contains complete five-piece tool sets for four materials plus the `Configurance Handle`.
3. All processing machines, generators, and storage units face the player when placed. Use the `Configurance Handle` to rotate, wrench-dismantle, or configure faces, or click the `I/O` button at the upper-left outside any energy-capable machine GUI to configure `Top`, `Bottom`, `Left`, `Right`, `Front`, and `Back`.
4. Energy storage unit items can be placed as blocks or inserted into charge/discharge slots across units, machines, and generators; hover to inspect stored FE.

### Implemented Content

#### Materials and Basic Items

- Tin, lead, silver, steel, silicon, wafer, clear wafer, Plume of Dusk, coraconic metal, aviraconic metal, emberaconic metal, rose gold, and amber gold
- Matching ingots and nuggets; raw ore items for tin, lead, and silver
- Common-metal, coraconic, aviraconic, emberaconic, effect amplification, spatial scaling, phase synchronization, mass-energy compensation, and central computation cores
  - The five special cores (effect amplification, spatial scaling, phase synchronization, mass-energy compensation, central computation) are currently creative-only without crafting recipes
- Energy Center Chips Primitive–Superior
- Computation Circuits Primitive–Superior
- Coraconic, aviraconic, and emberaconic elements
- Coraconic, aviraconic, and emberaconic diamond-structured crystals
- Emberaconic items, block items, and the Plume of Dusk are fire-resistant
- `hcv2`, a custom food item (crafted with 8 enchanted golden apples and 1 aviraconic metal block)

#### Tools and Configurance Handle

- Five tools for each of four materials (tin, lead, coraconic metal, aviraconic metal), 20 tools in total:
  - Sword, pickaxe, axe, shovel, hoe
- Recipes, advancements, handheld models, and four-language names for every tool in the dedicated `Coraconic Tech Tools` creative tab
- **Configurance Handle**: `Shift + mouse wheel` cycles **Rotate / Wrench / Configure** modes across all `TieredMachine` blocks and `ItemStorageUnitBlock` (item storage supports Rotate and Wrench):
  - Rotate mode: right-click rotates clockwise; Shift + right-click rotates counter-clockwise
  - Wrench mode: right-click interacts normally; Shift + right-click dismantles the machine block
  - Configure mode: skips normal block interaction; right-click prints the clicked relative face's energy mode to chat, and Shift + right-click cycles through the modes allowed by that machine
- Tool stats are still in an early balancing stage

#### Blocks, Facing, and World

- Storage blocks: tin, lead, silver, steel, bronze, coraconic metal, aviraconic metal, emberaconic metal, rose gold, and amber gold blocks (`tin_block`, `lead_block`, `steel_block`, `coraconic_metal_block`, `aviraconic_metal_block`, and `bronze_block` can be used as beacon bases)
- Ore blocks: tin, lead, and silver ores plus deepslate variants (drops and tags are implemented; **natural overworld generation is implemented for tin and deepslate tin ores**, vein size 12, 12 attempts/chunk, uniform `Y = -64..128`; lead and silver worldgen are not implemented yet)
- **Block Facing and Placeholder Textures**:
  - All processing machines, generators, and storage units support horizontal `FACING`, placing with their front toward the player
  - All processing machines and generators currently reuse the primitive multi-face placeholder textures (`primitive_machine_{bottom,top,back,side}`), with `primitive_smelting_metallurgy_machine_front` serving as placeholder front for machines without a dedicated front texture yet
  - Energy storage units retain their dedicated cube textures; item storage units retain hand-authored Blockbench models and tier textures

#### Relative-Face Energy I/O Configuration

- Every **processing machine, generator, and energy storage unit** now uses `EnergyRelativeFace` for per-face energy I/O control:
  - Six relative faces: **Top, Bottom, Left, Right, Front, Back** (`Left`/`Right` are defined from the observer perspective facing the machine's front; e.g., when placed facing north, `Front = North`, `Back = South`, `Left = East`, `Right = West`)
  - Configuration is stored per relative face and rotates along with the block when rotated with the Configurance Handle
  - All supported screens share the `I/O` toggle button and popup outside the upper-left GUI edge (left-click cycles forward, right-click backward, never covering the inventory or main UI), synchronized with the Configurance Handle's configure mode
- **Per-family mode and transfer behavior**:
  - **Energy Storage Units**: default all faces to `Input/Output`, support all four modes (`Input / Output / Input/Output / Blocked`), and actively push/pull/balance across faces each tick
  - **Generators (Solar, Geomagnetic, Heat)**: default all faces to `Output`, support all four modes (`Input / Output / Input/Output / Blocked`), and actively push/pull/balance across faces each tick
  - **Processing Machines (Alloying, Resonance Crystallizing, Smelting-Metallurgy, Instrument Assembling, Circuit Etching, Crushing)**: default all faces to `Input` and cycle only between `Input` and `Blocked`; gated passively via `Capabilities.EnergyStorage.BLOCK` without active pulling

#### Item Storage Units

All four tiers use a fixed 9 rows; the column count grows with the tier:

| Tier      |                  Slots | GUI size | Notes                          |
| --------- | ---------------------: | -------- | ------------------------------ |
| Primitive |              81 (9×9) | 176×276  | Primitive item storage         |
| Enhanced  |            162 (9×18) | 338×276  | Enhanced item storage          |
| Ascendant |            243 (9×27) | 500×276  | Ascendant item storage         |
| Superior  | 486 (2 pages × 9×27) | 500×276  | Superior item storage, paged   |

- Display names follow the tier suffix form, without connecting to the machine Tier system
- Superior has 486 slots across 2 pages of 243 slots, switched with the page buttons in the upper-right of the GUI
- Accessible to hoppers and pipes via `Capabilities.ItemHandler.BLOCK`
- Breaking, creative-breaking, or pick-blocking preserves contents in `minecraft:container`
- Tooltip reports saved status and occupied slot count; slots show a yellow fullness bar
- Single drag is capped at 120 slots to stay below the 128-entry `container_click` packet limit
- Primitive has a survival crafting recipe; higher tiers do not yet

#### Energy Storage Units

| Tier      |          Capacity |    Transfer rate |
| --------- | ----------------: | ---------------: |
| Primitive |     32,000,000 FE |   4,000,000 FE/t |
| Enhanced  |    320,000,000 FE |  16,000,000 FE/t |
| Ascendant |  3,200,000,000 FE |  64,000,000 FE/t |
| Superior  | 32,000,000,000 FE | 256,000,000 FE/t |

- Provides a charge slot (unit → item), discharge slot (item → unit), energy bar, and player inventory
- Abbreviates energy with `k FE`, `M FE`, or `G FE` to two decimal places; hold Shift for full FE values
- Ascendant and Superior capacities above `Integer.MAX_VALUE` are split into multiple int-sized banks exposed across faces while GUI and item transfer use the full long value
- Item form registers `Capabilities.EnergyStorage.ITEM`, stacks to 1, preserves energy, slots, and relative face modes across breaking/pick-blocking, and renders a green charge bar and tooltip
- **Energy Storage Unit Creative** (empty / full block states exposed as two creative-tab items): Empty stays at `0 FE` (infinite sink, defaults all faces to `Input`), Full stays at `2,147,483,647 FE` (infinite source, defaults all faces to `Output`); reuses the Energy Storage Unit screen (charge/discharge slots + `I/O` relative-face configuration), supports Configurance Handle face configuration/wrenching, and keeps stored energy constant across transfers

#### Fluid Storage Units

| Tier      | Capacity (mB) | Per-Face Transfer (mB/t) |
| --------- | ------------: | -----------------------: |
| Primitive |     25,600 mB |                 512 mB/t |
| Enhanced  |    512,000 mB |               1,024 mB/t |
| Ascendant |  1,024,000 mB |              20,480 mB/t |
| Superior  | 20,480,000 mB |              40,960 mB/t |

- Single-fluid tank: accepts any fluid when empty and restricts to matching fluids when occupied
- Server ticks process fill/drain container slots and push/pull/balance across all six relative faces (`Input / Output / Input/Output / Blocked`)
- Client viewport renders tiled fluid textures with fluid tint by fill ratio, with hover tooltips and Shift-for-exact mB values
- Item form registers `Capabilities.FluidHandler.ITEM`, stacks to 1, and preserves fluid, slots, and face modes across breaking/pick-blocking
- **Fluid Storage Unit Creative**: capacity `2,147,483,647 mB`; voids all incoming fluids when empty (defaults all faces to `Input`), and infinitely outputs its fluid while voiding matching incoming fluid without changing stored volume when full (defaults all faces to `Output`); the `Coraconic Tech Storage Units` tab provides an empty unit plus a full unit for every registered source fluid; reuses the Fluid Storage Unit screen, in-world fluid renderer, and six-face I/O config
- Primitive has a survival crafting recipe; higher tiers do not yet

#### Processing Machines

| Machine                 | Tier      |           Buffer |     Max input | Slots                                    | Recipe type / Notes                                              |
| ----------------------- | --------- | ---------------: | ------------: | ---------------------------------------- | ---------------------------------------------------------------- |
| Alloying                | Primitive |     `160,000 FE` |  `5,000 FE/t` | 3 input + 1 output + 1 discharge         | `coraconic:alloying`; Primitive has a crafting recipe            |
| Alloying                | Enhanced  |     `320,000 FE` | `10,000 FE/t` | 3 input + 1 output + 1 discharge         | Same                                                             |
| Alloying                | Ascendant |   `1,040,000 FE` | `40,000 FE/t` | 3 lines (3+1 each) + 1 shared discharge  | 3 parallel lines at `1.2x` Enhanced speed, same total recipe FE  |
| Resonance Crystallizing | Primitive |     `320,000 FE` |    `500 FE/t` | 2 input + 1 output + 1 discharge         | `coraconic:resonance_crystallizing`; drains items into buffer    |
| Resonance Crystallizing | Enhanced  |     `640,000 FE` |  `1,000 FE/t` | 2 input + 1 output + 1 discharge         | Same                                                             |
| Smelting-Metallurgy     | Primitive |     `160,000 FE` |  `5,000 FE/t` | 1 input + 1 output + 1 power (discharge) | Uses all vanilla `smelting` recipes at `2 FE/t`, no fuel/XP      |
| Smelting-Metallurgy     | Enhanced  |     `320,000 FE` | `10,000 FE/t` | 1 input + 1 output + 1 power (discharge) | Same                                                             |
| Instrument Assembling   | Primitive | `128,000,000 FE` |  `9,800 FE/t` | 5 input + 1 output + 1 discharge         | `coraconic:instrument_assembling`; Primitive has crafting recipe |
| Instrument Assembling   | Enhanced  | `256,000,000 FE` | `19,600 FE/t` | 5 input + 1 output + 1 discharge         | Same; max-flow ingredient matching for competing inputs          |
| Circuit Etching         | Primitive | `128,000,000 FE` |  `9,800 FE/t` | 5 input + 1 output + 1 discharge         | `coraconic:circuit_etching`; Primitive has crafting recipe       |
| Circuit Etching         | Enhanced  | `256,000,000 FE` | `19,600 FE/t` | 5 input + 1 output + 1 discharge         | Same                                                             |
| Crushing                | Primitive |     `160,000 FE` |  `5,000 FE/t` | 1 input + 1 output + 1 discharge         | `coraconic:crushing`; has crafting recipe and test recipe        |

> All processing machines preserve buffered energy, slot contents, progress, and relative-face configuration when broken or pick-blocked; every processing machine's energy/discharge/power slot drains inserted items into the machine buffer.

#### Generators

- **Heat Generator Primitive** (has crafting recipe):
  - `96,000 FE` buffer, `600 FE/t` per-face I/O, `600 FE/t` output-slot charge, `640,000` heat buffer
  - Accepts standard furnace fuel or fluid containers with burnable fluid (`1000 mB` per conversion using bucket burn time at `1 tick = 1` heat, keeping containers)
  - Mode priority: `Mix > Initiactive > Passive > Null` (`Initiactive`: up to `40` heat/t at `2 FE/heat` = `80 FE/t`; `Passive`: `10 FE/t` per adjacent lava block when heat is empty; `Mix`: `80 FE/t` + `5 FE/t` per adjacent lava block)
- **Solar Generators Primitive–Superior** (Primitive has an Instrument Assembling recipe):
  - Buffer / per-face output: `96k / 600` (Primitive), `192k / 1,200` (Enhanced), `480k / 2,400` (Ascendant), `1,920k / 9,600` (Superior)
  - Modes include `Solar`, `Lunar`, `Reflection`, `Nether`, `Thunder`, and `Radiation` (Superior only: `Y >= 315` Overworld / `Y >= 250` elsewhere, `1,440 FE/t`)
  - Charges the output-slot item first before external transfer; breaking keeps energy and face config in the block item while output-slot contents drop separately
- **Geomagnetic Generators Primitive–Superior** (no survival recipes yet):
  - Matches the corresponding solar tier's buffer, per-face output, and item charging rate
  - Generation rates (Overworld / Nether / End): Primitive `2 / 3 / 6`, Enhanced `6 / 16 / 32`, Ascendant `32 / 56 / 112`, Superior `112 / 320 / 640 FE/t`
  - Conditions: Overworld `Y < -59` above bedrock; Nether/modded `Y < 6` above bedrock; End `Y < 6` above air

#### Recipes, Cross-Mod Compat, JEI, and Loot

- **Core & Machine Recipes** (full value & recipe tables in [VALUE_LIST.md](VALUE_LIST.md)):
  - Packing/unpacking: metal blocks ↔ ingots (9:1), ingots ↔ nuggets (1:9)
  - Smelting & blasting: raw tin/lead/silver and ores (including deepslate) → ingots (`0.7 XP`); dusk ores (including deepslate, nether, and end variants) → Plume of Dusk (`0.7 XP`); wafers → clear wafers (`0.2 XP`, `300 ticks`)
  - Crafting: cores, elements, ingots, tools, `hcv2`, `Configurance Handle`, `Energy Center Chip Primitive`, and Primitive machines/Heat Generator
  - Alloying: netherite ingot, coraconic/aviraconic/emberaconic ingots, rose gold, amber gold, steel (charcoal & coal)
  - Resonance Crystallizing: diamond/quartz/emerald multiplication and coraconic/aviraconic diamond-structured crystals
  - Instrument Assembling: `Solar Generator Primitive`
  - Circuit Etching: wafer/clear wafer → Primitive Computation Circuit, four-tier Computation Circuit and Energy Center Chip upgrade chains
  - Crushing: cobblestone → gravel (test recipe)
- **Cross-Mod Compatibility Recipes** (dependency-free datagen, gated at runtime by `mod_loaded`):
  - **AE2**: Logic, Calculation, and Engineering Processors in the Circuit Etching Machine (`ae2_compat/*`)
  - **Mekanism**: Infused, Reinforced, and Atomic Alloys in the Alloying Furnace; Basic → Advanced → Elite → Ultimate Control Circuits in the Circuit Etching Machine (`mekanism_compat/*`)
- **JEI Integration**: [CoraconicJeiPlugin](src/main/java/aestastel/coraconic/client/jei/CoraconicJeiPlugin.java) registers six full JEI recipe categories and catalysts (Alloying, Resonance Crystallizing, Instrument Assembling, Circuit Etching, Crushing, and Smelting-Metallurgy, plus vanilla smelting catalysts)
- **Tags & Global Loot Modifiers**:
  - Common tags: `c:ingots`, `c:nuggets`, `c:raw_materials`, `c:ores`, `c:ores_in_ground`, `c:storage_blocks`, `c:elements`, `c:gems`, `c:silicon`, `c:wafer`, `c:wafers`, `c:circuits`, `c:tools`, `c:foods`
  - Vanilla tool tags: `minecraft:swords`, `pickaxes`, `axes`, `shovels`, `hoes`
  - Global loot: `c:ores` have a 10% chance to drop 1 extra coraconic element; stone/deepslate/netherrack/end stone have a 0.2% chance; wither/ender dragon/warden/elder guardian drop `3–5` aviraconic elements

#### Localization and Data Generation

- Localizations: `en_us`, `zh_cn`, `zh_hk`, `zh_tw`
- Data generators ([DataGenerators.java](src/main/java/aestastel/coraconic/common/datagen/DataGenerators.java)): block states and block models (excluding hand-authored item storage models), item models, block/item/entity tags, crafting/smelting/machine/compat recipes and advancements, block loot tables, global loot modifiers, and worldgen datapack entries (configured/placed features and biome modifiers)

### Progress

| Module              | Status          | Notes                                                                             |
| ------------------- | --------------- | --------------------------------------------------------------------------------- |
| Materials & cores   | Complete        | 9 metals/alloys, silicon/wafers, elements, cores, chips, circuits, and crystals   |
| Ore blocks          | Partial         | Tin/deepslate tin ores generate naturally; lead/silver blocks, drops, tags ready  |
| Tools & handle      | Complete        | 20 tools + Configurance Handle (rotate/wrench/configure); stats pending balance   |
| Item storage        | Complete        | Three tiers, GUI, component persistence, automation capability, custom models     |
| Energy storage      | Complete        | Four tiers, GUI, multi-bank storage, relative-face I/O, cable/item capabilities   |
| Fluid storage       | Complete        | Four tiers, tiled fluid GUI, relative-face transfer, container slots & item cap   |
| Generators          | Complete        | Heat (Primitive), Solar (Primitive–Superior), Geomagnetic (Primitive–Superior)    |
| Processing machines | Core complete   | Alloying, Crystallizing, Smelting-Metallurgy, Assembling, Etching, Crushing + I/O |
| Recipes & compat    | Mostly complete | Core, machine, AE2/Mekanism compat ready; higher-tier & storage recipes pending   |
| JEI support         | Complete        | Six dedicated categories, energy/time display, and recipe catalysts               |
| Localization & data | Complete        | Four-language localization, full `runData` coverage, and NeoForge GameTests       |
| World generation    | Partial         | Overworld tin & deepslate tin ore generation ready; lead and silver pending       |
| Armor               | Not started     |                                                                                   |

### Known Issues

- Lead and silver ores do not generate naturally yet (tin ore now generates in the overworld); lead and silver ores are only obtainable via creative mode or debugging.
- Item storage units, energy storage units, the five special cores, Resonance Crystallizing, Smelting-Metallurgy, Geomagnetic Generators, and Enhanced/Ascendant/Superior machines/generators do not have survival crafting recipes yet.
- Processing machines and generators currently use primitive multi-face placeholder textures; dedicated machine fronts/higher-tier textures and a dedicated Crushing Machine GUI texture are pending.
- Tool attack damage, attack speed, tier, and durability values are still being balanced.
- This version is not compatible with previous saves (including the relative-face storage change).
- Storage units may be nested inside each other by design; there is no anti-nesting restriction.

### Roadmap

- [x] Implement natural overworld tin ore (and deepslate variant) generation
- [ ] Implement natural lead and silver ore generation
- [ ] Expand ore crushing and automated processing chains
- [ ] Add survival crafting recipes for storage units, special cores, and higher-tier machines/generators
- [ ] Author dedicated block textures per machine/tier and a dedicated Crushing Machine GUI texture
- [ ] Add armor
- [ ] Balance tool, machine energy, and material stats

### Build and Run

```powershell
.\gradlew.bat compileJava
.\gradlew.bat runClient
.\gradlew.bat runData
.\gradlew.bat runGameTestServer
```

> `runData` and `runGameTestServer` both complete successfully; hand-authored item storage block models are skipped as intended.

### License

This project is licensed under the [MIT License](LICENSE).

Copyright (c) 2026 Aestastel
