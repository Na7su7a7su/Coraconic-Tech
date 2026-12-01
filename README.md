# 核龙科技 / Coraconic Tech

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green.svg)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1.x-orange.svg)](https://neoforged.net/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[中文](#中文) | [English](#english)

---

## 中文

### 项目简介

核龙科技是一个面向 Minecraft 1.21.1 / NeoForge 的早期开发科技模组。当前内容围绕锡、铅、银、钢、硅、核龙金属、腾龙金属、烬龙金属、玫瑰金与琥珀金等材料展开，并已加入物品存储单元、能量存储单元、能量物品交互与相关数据生成体系。

### 目标环境

- Minecraft 1.21.1
- NeoForge 21.1.259+
- Java 21
- Gradle

### 当前版本与状态

- `mod_version`：`0.0.10a`
- 最近版本提交：`0.0.10a_A_261201_g`
- 最后更新：2026-12-01
- 仍处于早期开发阶段，注册名、配方、数值、纹理与数据格式可能继续调整
- **本版本不兼容过去存档**

### 最近更新

- `0.0.10a_A_261201_g`：新增能量中心芯片 初始、热力发电机 初始、合金仪 初始、器械组合仪 初始与电路蚀刻仪 初始的合成配方；补充合成配方生成器注释；主版本号提升为 `0.0.10a`。
- `0.0.9e_A_261201_f`：重构客户端包结构，将界面按机器、存储、发电机与组件归入 `client.screen.machine`、`client.screen.storage`、`client.screen.generator`、`client.screen.widget`，JEI 分类与 `CoraconicJeiPlugin` 归入 `client.jei`，客户端事件归入 `client.event`；主版本号提升为 `0.0.9e`。
- `0.0.9c_C_261201_e`：新增 AE2 兼容配方生成器，提供逻辑、计算与工程处理器电路蚀刻配方；扩展 Mekanism 电路蚀刻兼容链为基础 → 高级 → 精英 → 终极控制电路；补齐 AE2 生成器注释；版本标记为 `0.0.9c_C_261201_e`。
- `0.0.9c_B_261201_d`：分离电路蚀刻原料与器械组合原料，新增 `CircuitEtchingIngredient`；电路蚀刻配方结果改为 `ItemStackReference`，支持无目标模组依赖的跨模组输出；新增 Mekanism 电路蚀刻兼容配方（1 锇锭 + 1 红石 → 1 基础控制电路）；版本标记为 `0.0.9c_B_261201_d`。
- `0.0.9d_A_261201_c`：改造跨模组兼容配方 Datagen，使用 ResourceLocation 表示跨模组输入与输出，支持未安装目标模组时生成完整配方；新增 Mekanism 灌注合金与强化合金兼容配方，并保留 `mod_loaded` 运行时条件；主版本号提升为 `0.0.9d`。
- `0.0.9c_A_261201_b`：注册钢锭、钢粒与钢块；加入钢块/钢锭/钢粒的压缩与分解配方，以及合金仪炼钢配方；钢块接入信标底座、镐挖掘与铁工具等级标签；补齐四语名称、创造栏、模型、掉落表与文档；主版本号提升为 `0.0.9c`。
- `0.0.9b_B_261201_a`：新增电路蚀刻仪配方：晶圆与澄澈晶圆蚀刻为运算电路 初始，四阶运算电路升级链，以及四阶能量中心芯片升级链；新增独立 `CircuitEtchingRecipe` 与序列化器；补齐 JEI 与文档。
- `0.0.9b_A_261130_e`：实现电路蚀刻仪 初始/强化；新增 `coraconic:circuit_etching` 配方类型、JEI 分类与催化剂；补齐方块、方块实体、菜单、界面、能量能力、掉落表、创造栏、四语名称、模型与贴图；修正 GUI 贴图拼写；主版本号提升为 `0.0.9b`。
- `0.0.9a_A_261130_b`：实现合金仪、共振晶化仪、熔炼冶金仪与器械组合仪的初始版本；将共振晶化仪与器械组合仪的 Registry ID 调整为 `_enhanced` 并新增 `_primitive`；器械组合仪改为 Profile 驱动；补齐方块、方块实体、菜单、界面、创造栏、JEI、掉落表、四语名称、模型与贴图；主版本号提升为 `0.0.9a`。
- `0.0.8c_A_261130_a`：将 Tier 命名统一为 Primitive / Enhanced / Ascendant / Superior（初始 / 强化 / 跃升 / 卓越）；重命名相关方块、物品、贴图、标签与语言键；将能量存储单元与能量中心芯片对齐到四个 Tier；注册晶圆、澄澈晶圆与运算电路，补齐配方、标签和语言；黄昏羽毛加入抗火属性并补全四语；主版本号提升为 `0.0.8c`。
- `0.0.8b_B_261120_b`：注册晶圆与澄澈晶圆；加入晶圆合成配方、澄澈晶圆熔炉/高炉配方及对应解锁进度；新增 `c:wafer`、`c:wafers`、`c:wafer/basic`、`c:wafer/clear` 标签；修正澄澈晶圆配方 ID 冲突。
- `0.0.8b_A_261120_a`：注册运算电路 初始/强化/跃升/卓越，使用现有贴图并加入主创造栏；新增 `c:circuits` 总标签与 `c:circuits/basic`、`primitive`、`advanced`、`enhanced`、`elite`、`ascendant`、`ultimate`、`superior` 等级标签；主版本号提升为 `0.0.8b`。
- `0.0.8a_A_261119_d`：完成机器 Tier 迁移与语义化命名；移除机器、存储单元、语言键、纹理与配方中的 MK 命名；统一中英文为“机器名 + 等级后缀”，中文等级为初始/强化/跃升/卓越，英文为 Primitive/Enhanced/Ascendant/Superior；物品存储单元改用 `item_storage_unit_primitive` / `enhanced` / `ascendant`，但不接入 Tier 系统；新增 NeoForge GameTest 覆盖 Tier、持久化、Capability 与生产线布局；主版本号提升为 `0.0.8a`。
- `0.0.7i|C_261119_b`：修复器械组合仪原料竞争时的匹配与扣除逻辑，改用最大流分配；增加能耗非负校验；将 `insassemble` 配方路径更正为 `instrument_assembling`，并清理旧资源。
### 快速开始

1. 在创造模式中打开 `核龙科技` 创造栏，可找到材料、晶体、矿石方块、两类存储单元、合金仪 初始 / 合金仪 强化 / 合金仪 跃升、共振晶化仪 初始 / 强化、熔炼冶金仪 初始 / 强化、器械组合仪 初始 / 强化、电路蚀刻仪 初始 / 强化、热力发电机 初始、太阳能发电机 初始至卓越、地磁发电机 初始至卓越。
2. `核龙科技工具` 创造栏包含四种材料的完整五件套工具。
3. 物品存储单元支持潜影盒式内容保存；能量存储单元提供充电槽、放电槽、能量条与玩家背包。
4. 能量单元物品既可以直接放置，也可以放入其他能量单元的槽位中充放电；悬浮物品即可查看电量。

### 已实现内容

#### 材料与基础物品

- 锡、铅、银、钢、硅、晶圆、澄澈晶圆、黄昏羽毛、核龙金属、腾龙金属、烬龙金属、玫瑰金、琥珀金
- 对应的金属锭与金属粒；锡、铅、银的粗矿物品
- 常金属核心、核龙金属核心、腾龙金属核心、烬龙核心、效应放大核心、空间放缩核心、相位同步核心、质能补偿核心、中枢计算核心
- 五个特殊核心当前仅通过创造模式获取，暂未添加合成配方
- 能量中心芯片 初始–卓越
- 运算电路 初始–卓越
- 核龙元素、腾龙元素、烬龙元素
- 核龙金刚晶体、腾龙金刚晶体、烬龙金刚晶体
- 烬龙系列物品、方块物品与黄昏羽毛具有抗火属性
- `hcv2` 自定义食物

#### 工具

- 四种材料各五件套，共 20 种工具：
    - 剑、镐、斧、锹、锄
- 全部工具均有合成配方、解锁进度、手持模型与四语名称
- 独立的工具创造栏
- 配置手柄：Shift + 滚轮在旋转/扳手/配置模式间循环
    - 旋转模式：右键顺时针旋转，Shift + 右键逆时针旋转
    - 扳手模式：右键正常交互，Shift + 右键拆除七种功能方块
    - 配置模式：不与功能方块正常交互；右键查看所点面的能量模式并打印到聊天栏，Shift + 右键按输入 → 输出 → 输入/输出 → 阻断 → 输入切换
- 工具数值仍处于早期平衡阶段

#### 方块与世界

- 锡块、铅块、银块、钢块、核龙金属块、腾龙金属块、烬龙金属块、玫瑰金块、琥珀金块
- 钢块可作为信标底座
- 锡矿石、铅矿石、银矿石
- 深板岩锡矿石、深板岩铅矿石、深板岩银矿石
- 矿石方块、掉落物与标签已完成，但尚未实现自然生成

#### 物品存储单元

三个等级均为固定 9 行，列数随等级增加：

| 等级 |        槽位 | 界面尺寸 | 说明         |
| ---- | ----------: | -------- | ------------ |
| 初始 |   81（9×9） | 176×276  | 初始物品存储 |
| 强化 | 162（9×18） | 338×276  | 强化物品存储 |
| 跃升 | 243（9×27） | 500×276  | 跃升物品存储 |

- 物品存储单元的显示名沿用等级后缀形式（初始 / 强化 / 跃升），但不接入机器 Tier 系统
- 支持漏斗、管道等自动化设施通过 `Capabilities.ItemHandler.BLOCK` 访问
- 破坏方块、创造模式破坏与中键选取时，库存写入 `minecraft:container` 组件，放置后恢复
- 物品 tooltip 显示内容是否已保存以及非空槽位数量
- 物品栏与快捷栏以黄色耐久条显示已占用槽位比例
- 大范围拖拽限制为单次最多 120 个槽位，避免 `container_click` 数据包超过 128 项上限
- 三个等级使用手写 Blockbench 方块模型与分级纹理，数据生成器不会覆盖这些模型

#### 能量存储单元

| 等级 |             容量 |    传输速率 |
| ---- | ---------------: | ----------: |
| 初始 |    32,000,000 FE |  4,000,000 FE/t |
| 强化 |   320,000,000 FE | 16,000,000 FE/t |
| 跃升 | 3,200,000,000 FE | 64,000,000 FE/t |

- 每个单元提供两个机器槽位：
    - 充电槽：把单元能量输入到物品
    - 放电槽：把物品能量输入到单元
- GUI 显示当前能量、容量、能量条与玩家背包
- 能量显示在 1,000 以上使用 `k FE`，1,000,000 以上使用 `M FE`，1,000,000,000 以上使用 `G FE`；保留两位小数，按住 Shift 显示完整 FE 数值
- 卓越等级的容量超过 `Integer.MAX_VALUE` 时会拆分为多个 int 范围内的能量段；不同面可访问不同段，GUI 与内部充放电使用完整 long 值
- 六个面可分别设置为输入、输出、输入/输出或阻断，默认全部为输入/输出
- GUI 左侧外部上方提供统一的面配置按钮与弹窗：左键正向循环、右键反向循环，展开后不遮挡物品栏或界面主体，并与配置手柄的配置模式共用同一套设置
- 输入面会主动从相邻能量方块抽取能量，输出面会主动向相邻能量方块发送能量；阻断面拒绝所有外部输入输出
- 通过 `Capabilities.EnergyStorage.BLOCK` 向线缆与机器暴露经过面模式门控的能量能力

#### 合金仪 初始

- 内部缓存：`160,000 FE`，从所有面接收能量，最高 `5,000 FE/t`
- 三个原料槽、一个成品槽和一个放电槽；成品槽只能取出，不能放入
- 放电槽只接受可提取能量的物品，每 tick 最多向缓存输入 `5,000 FE`，不会给物品充电
- GUI 中央提供加工进度条
- 使用现有合金配方，不需要新增配方类型
- JEI 提供独立的合金仪配方分类、带数量的原料槽、加工箭头、成品槽与耗能/时间信息
- 破坏方块时保留缓存能量、五个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 合金仪 强化

- 内部缓存：`320,000 FE`，从所有面接收能量，最高 `10,000 FE/t`
- 三个原料槽、一个成品槽和一个放电槽；成品槽只能取出，不能放入
- 放电槽只接受可提取能量的物品，每 tick 最多向缓存输入 `10,000 FE`，不会给物品充电
- GUI 中央提供加工进度条
- 测试配方：4 个金锭 + 4 个下界合金碎片 → 1 个下界合金锭
- 测试配方耗能 `20,000 FE`，加工时间 `100 ticks`
- JEI 提供独立的合金仪配方分类、带数量的原料槽、加工箭头、成品槽与耗能/时间信息
- 破坏方块时保留缓存能量、五个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 合金仪 跃升

- 内部缓存：`1,040,000 FE`，从所有面接收能量，最高 `40,000 FE/t`
- 三条独立生产线，每条拥有三个原料槽和一个成品槽，可同时加工
- 所有生产线共用能量缓存和一个放电槽
- 默认处理速度为合金仪 强化的 `1.2` 倍，单次配方总耗能保持不变
- 成品槽只能取出，不能放入
- 放电槽只接受可提取能量的物品，每 tick 最多向缓存输入 `40,000 FE`，不会给物品充电
- 三条生产线各自显示独立加工进度条
- 使用现有合金配方，不需要新增配方类型
- JEI 合金仪分类同时显示强化与跃升催化剂
- 破坏方块时保留缓存能量、13 个槽位的内容和三条生产线的进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 共振晶化仪 初始

- 内部缓存：`320,000 FE`，从所有面接收能量，最高 `500 FE/t`
- 两个原料槽、一个成品槽和一个能源槽；成品槽只能取出，不能放入
- 能源槽只接受可接收能量的物品，每 tick 最多从缓存充能 `500 FE`
- GUI 中央提供加工进度条
- 使用现有共振晶化配方，不需要新增配方类型
- JEI 提供独立的共振晶化仪配方分类、带数量的原料槽、加工箭头、成品槽与耗能/时间信息
- 破坏方块时保留缓存能量、四个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 共振晶化仪 强化

- 内部缓存：`640,000 FE`，从所有面接收能量，最高 `1,000 FE/t`
- 两个原料槽、一个成品槽和一个能源槽；成品槽只能取出，不能放入
- 能源槽只接受可接收能量的物品，每 tick 最多从缓存充能 `1,000 FE`
- GUI 中央提供加工进度条
- 当前配方：
  - 1 个钻石 + 1 个木炭 → 2 个钻石（`100,000 FE`，`150 ticks`）
  - 2 个钻石 + 1 个煤炭 → 3 个钻石（`100,000 FE`，`150 ticks`）
  - 1 个钻石 + 1 个核龙元素 → 1 个核龙钻石结构晶体（`1,000,000 FE`，`600 ticks`）
  - 1 个钻石 + 1 个腾龙元素 → 1 个腾龙钻石结构晶体（`1,000,000 FE`，`600 ticks`）
  - 1 个石英 + 1 个下界岩 → 2 个石英（`10,000 FE`，`80 ticks`）
  - 1 个绿宝石 + 1 个粗铜 → 2 个绿宝石（`100,000 FE`，`50 ticks`）
- JEI 提供独立的共振晶化仪配方分类、带数量的原料槽、加工箭头、成品槽与耗能/时间信息
- 破坏方块时保留缓存能量、四个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 熔炼冶金仪 初始

- 内部缓存：`160,000 FE`，从所有面接收能量，最高 `5,000 FE/t`
- 一个原料槽、一个成品槽和一个电源槽；成品槽只能取出，不能放入
- 电源槽只接受可提取能量的物品，每 tick 最多向缓存输入 `5,000 FE`，不会给物品充电
- 使用全部原版熔炼配方，不使用燃料，也不产生经验
- 每运行一个 tick 消耗 `2 FE`，能量不足或成品槽已满时暂停
- GUI 中央提供加工进度条
- 破坏方块时保留缓存能量、三个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 熔炼冶金仪 强化

- 内部缓存：`320,000 FE`，从所有面接收能量，最高 `10,000 FE/t`
- 一个原料槽、一个成品槽和一个电源槽；成品槽只能取出，不能放入
- 电源槽只接受可提取能量的物品，每 tick 最多向缓存输入 `10,000 FE`，不会给物品充电
- 使用全部原版熔炼配方，不使用燃料，也不产生经验
- 每运行一个 tick 消耗 `2 FE`，能量不足或成品槽已满时暂停
- GUI 中央提供加工进度条
- 破坏方块时保留缓存能量、三个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 器械组合仪 初始

- 内部缓存：`128,000,000 FE`，从所有面接收能量，最高 `9,800 FE/t`
- 五个原料槽、一个成品槽和一个充电槽；成品槽只能取出，不能放入
- 充电槽只接受可接收能量的物品，每 tick 最多从缓存充能 `9,800 FE`
- GUI 中央提供加工进度条
- 使用现有器械组合配方，不需要新增配方类型
- JEI 提供独立的器械组合仪配方分类、带数量的原料槽、加工箭头、成品槽与耗能/时间信息
- 破坏方块时保留缓存能量、七个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 器械组合仪 强化

- 内部缓存：`256,000,000 FE`，从所有面接收能量，最高 `19,600 FE/t`
- 五个原料槽、一个成品槽和一个充电槽；成品槽只能取出，不能放入
- 充电槽只接受可接收能量的物品，每 tick 最多从缓存充能 `19,600 FE`
- GUI 中央提供加工进度条
- 当前配方：
  - 1 个常金属核心 + 1 个玻璃板标签（`c:glass_panes`） → 1 个太阳能发电机 初始（`640 FE`，`40 ticks`）
- JEI 提供独立的器械组合仪配方分类、带数量的原料槽、加工箭头、成品槽与耗能/时间信息
- 破坏方块时保留缓存能量、七个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 电路蚀刻仪 初始

- 内部缓存：`128,000,000 FE`，从所有面接收能量，最高 `9,800 FE/t`
- 五个原料槽、一个成品槽和一个充电槽；成品槽只能取出，不能放入
- 充电槽只接受可接收能量的物品，每 tick 最多从缓存充能 `9,800 FE`
- GUI 中央提供加工进度条
- 使用 `coraconic:circuit_etching` 配方类型
- 当前配方：
  - 1 晶圆 + 1 金锭 + 1 红石 → 2 运算电路 初始（`1,280 FE`，`40 ticks`）
  - 1 澄澈晶圆 + 1 金锭 + 1 红石 → 4 运算电路 初始（`2,560 FE`，`40 ticks`）
  - 4 运算电路 初始 + 1 核龙金属锭 + 1 核龙元素 → 4 运算电路 强化（`5,120 FE`，`60 ticks`）
  - 4 运算电路 强化 + 1 腾龙金属锭 + 1 腾龙元素 → 4 运算电路 跃升（`10,240 FE`，`80 ticks`）
  - 4 运算电路 跃升 + 1 烬龙金属锭 + 1 烬龙元素 → 4 运算电路 卓越（`20,480 FE`，`100 ticks`）
  - 1 铜块 + 1 红石 + 1 锡锭 + 1 铅锭 → 4 能量中心芯片 初始（`2,560 FE`，`40 ticks`）
  - 4 能量中心芯片 初始 + 1 红石 + 1 核龙金属锭 + 1 金锭 → 4 能量中心芯片 强化（`5,120 FE`，`60 ticks`）
  - 4 能量中心芯片 强化 + 1 红石 + 1 腾龙金属锭 + 1 钻石 → 4 能量中心芯片 跃升（`10,240 FE`，`80 ticks`）
  - 4 能量中心芯片 跃升 + 1 红石 + 1 烬龙金属锭 + 1 下界合金碎片 → 4 能量中心芯片 卓越（`20,480 FE`，`100 ticks`）
- JEI 提供独立的电路蚀刻仪配方分类
- 破坏方块时保留缓存能量、七个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 电路蚀刻仪 强化

- 内部缓存：`256,000,000 FE`，从所有面接收能量，最高 `19,600 FE/t`
- 五个原料槽、一个成品槽和一个充电槽；成品槽只能取出，不能放入
- 充电槽只接受可接收能量的物品，每 tick 最多从缓存充能 `19,600 FE`
- GUI 中央提供加工进度条
- 使用 `coraconic:circuit_etching` 配方类型
- 当前配方：
  - 1 晶圆 + 1 金锭 + 1 红石 → 2 运算电路 初始（`1,280 FE`，`40 ticks`）
  - 1 澄澈晶圆 + 1 金锭 + 1 红石 → 4 运算电路 初始（`2,560 FE`，`40 ticks`）
  - 4 运算电路 初始 + 1 核龙金属锭 + 1 核龙元素 → 4 运算电路 强化（`5,120 FE`，`60 ticks`）
  - 4 运算电路 强化 + 1 腾龙金属锭 + 1 腾龙元素 → 4 运算电路 跃升（`10,240 FE`，`80 ticks`）
  - 4 运算电路 跃升 + 1 烬龙金属锭 + 1 烬龙元素 → 4 运算电路 卓越（`20,480 FE`，`100 ticks`）
  - 1 铜块 + 1 红石 + 1 锡锭 + 1 铅锭 → 4 能量中心芯片 初始（`2,560 FE`，`40 ticks`）
  - 4 能量中心芯片 初始 + 1 红石 + 1 核龙金属锭 + 1 金锭 → 4 能量中心芯片 强化（`5,120 FE`，`60 ticks`）
  - 4 能量中心芯片 强化 + 1 红石 + 1 腾龙金属锭 + 1 钻石 → 4 能量中心芯片 跃升（`10,240 FE`，`80 ticks`）
  - 4 能量中心芯片 跃升 + 1 红石 + 1 烬龙金属锭 + 1 下界合金碎片 → 4 能量中心芯片 卓越（`20,480 FE`，`100 ticks`）
- JEI 提供独立的电路蚀刻仪配方分类
- 破坏方块时保留缓存能量、七个槽位的内容和加工进度
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 热力发电机 初始

- 内部缓存：`96,000 FE`，每面最大输入/输出 `600 FE/t`
- 输出槽充能速率：`600 FE/t`
- 一个输出槽、一个燃料槽
- 燃料槽接受普通熔炉燃料，或含有可燃烧流体的流体容器
- 流体容器每次消耗 `1000 mB`，按对应桶装物品的熔炉燃烧时间转化为热量
- 使用桶装燃料（如熔岩桶）时会保留空容器，其他流体容器会保留更新后的容器
- 燃料燃烧时间按 `1 tick = 1` 单位热量转化
- 热量缓存上限：`640,000`
- 燃烧时间无法完整放入热量缓存时停止转化
- 主动模式 `Initiactive`：每 tick 最多消耗 `40` 单位热量，每单位热量产生 `2 FE`；不足 `40` 热量时按剩余热量发电并消耗至 `0`
- 被动模式 `Passive`：六个相邻方块中至少一个为熔岩或流动熔岩且没有可消耗热量时触发，每格熔岩发电 `10 FE/t`，不消耗热量
- 混合模式 `Mix`：同时存在热量和相邻熔岩时触发，每 tick 最多消耗 `40` 热量，满 tick 发电为主动模式 `80 FE/t` + 每格熔岩 `5 FE/t`
- 热量优先消耗；无热量时才进入 `Passive`。模式顺序为 `Mix > Initiactive > Passive > Null`
- 无热量、无相邻熔岩或能量缓存空间不足时进入 `Null` 模式；能量空间不足时不消耗热量
- 热量缓存不提供外部输入/输出能力
- 破坏方块时保留缓存能量、热量与两个槽位的内容
- 当前仅通过创造模式获取，机器本体尚未添加合成配方

#### 太阳能发电机 初始

- 内部缓存：`96,000 FE`
- 白天、维度不是下界、天空光大于 10，且上方整条天空柱没有完整不透明方块遮挡时，每个 tick 发电 `30 FE/t`
- 六个面可分别设置为输入、输出、输入/输出或阻断，默认全部为输出
- GUI 左侧外部上方提供与能量存储单元相同的面配置按钮与弹窗：左键正向循环、右键反向循环，展开后不遮挡物品栏或界面主体，也可使用配置手柄的配置模式
- 输出面每面最高主动输出 `600 FE/t`，输入面也可主动抽取相邻能量；阻断面不接受外部输入输出
- GUI 中央为黑底绿字 CLI 面板，输出/充电槽位于右侧，左侧保留竖直能量条、能量数值与玩家背包
- CLI 显示 `>Power Generating System`、`>Generation <tier> - Version <mod_version>`、`>Power: <规则速率> FE/t`、`>Mode: <模式>`
- 模式优先级为 `Radiation (卓越) > Nether > Reflection > End/Solar > Thunder > Solar/Lunar`；末地无遮挡时固定为 `Solar`，遮挡时仍为 `Reflection`；初始 / 强化白天天空光不足时模式为 `Null`；功率由模式决定，`Power` 不因缓存已满而归零
- 输出槽只接受可接收能量的物品；缓存优先给输出槽物品充能，剩余能量再对外开放
- 破坏方块时，方块物品保留缓存能量与面配置；输出槽物品单独掉落
- 通过 `Capabilities.EnergyStorage.BLOCK` 向线缆与机器暴露经过面模式门控的能量能力

#### 地磁发电机 初始至卓越

| 等级 |     缓存容量 |   每面输出 |   物品充能 | Overworld | Nether | End |
| ---- | -----------: | ---------: | ---------: | --------: | -----: | --: |
| 初始 |    96,000 FE |  600 FE/t |  600 FE/t |    2 FE/t | 3 FE/t | 6 FE/t |
| 强化 |   192,000 FE | 1,200 FE/t | 1,200 FE/t |    6 FE/t | 16 FE/t | 32 FE/t |
| 跃升 |   480,000 FE | 2,400 FE/t | 2,400 FE/t |   32 FE/t | 56 FE/t | 112 FE/t |
| 卓越 | 1,920,000 FE | 9,600 FE/t | 9,600 FE/t |  112 FE/t | 320 FE/t | 640 FE/t |

- 各等级复用对应太阳能等级的缓存、每面输出、物品充能、输出槽、面配置、GUI 与掉落保留逻辑
- 主世界：Y 坐标必须小于 -59
- 下界、其他模组维度与末地：Y 坐标必须小于 6
- 主世界：正下方为基岩时工作，发电 `2 FE/t`，模式为 `Overworld`
- 下界与其他模组维度：正下方为基岩时工作，发电 `3 FE/t`，模式为 `Nether`
- 末地：正下方没有方块时工作，发电 `6 FE/t`，模式为 `End`
- 其他情况模式为 `Null`，发电 `0 FE/t`
- GUI 复用太阳能发电机贴图与 CLI，最后一行显示 `>Geomagnetic Energy`
- 当前仅通过创造模式获取，尚未添加合成配方

#### 太阳能发电机 强化至卓越

| 等级 |     缓存容量 |   每面输出 |   物品充能 |
| ---- | -----------: | ---------: | ---------: |
| 强化 |   192,000 FE | 1,200 FE/t | 1,200 FE/t |
| 跃升 |   480,000 FE | 2,400 FE/t | 2,400 FE/t |
| 卓越 | 1,920,000 FE | 9,600 FE/t | 9,600 FE/t |

- 三个新等级共用太阳能发电机 初始的输出槽、面模式配置、GUI 与掉落保留逻辑
- 强化：维度不是下界、白天、天空光大于 10、上方无完整不透明遮挡时发电 `120 FE/t`；雷暴时天空光为 10，因此不发电
- 跃升：维度不是下界且上方无完整遮挡时工作；雷暴 `120 FE/t`；白天 `240 FE/t`；黑夜 `120 FE/t`
- 卓越：下界始终 `80 FE/t`；非下界有完整遮挡时 `80 FE/t`；无遮挡时雷暴 `360 FE/t`、白天 `960 FE/t`、黑夜 `240 FE/t`
- 卓越：主世界 `Y >= 315`，下界、末地与其他模组维度 `Y >= 250` 时进入 `Radiation` 模式，优先于其他所有模式，发电 `1,440 FE/t`；初始至跃升不支持该模式
- 当前仅通过创造模式获取，尚未添加合成配方

#### 能量存储单元物品

- 物品 tooltip 显示当前电量与容量，例如 `能量：1.00 G / 3.20 G FE`
- 物品栏与快捷栏通过类似耐久条的绿色电量条显示当前电量
- 物品自身注册 `Capabilities.EnergyStorage.ITEM`，可作为可携带的 FE 容器
- 可放入其他能量单元的充电槽或放电槽，进行双向充放电
- 破坏、创造模式破坏与中键选取时保留能量、内部槽位与六个面配置
- 充放电会写回 `minecraft:block_entity_data`，并保留物品内部库存
- 能量单元物品最大堆叠数为 1，避免多个物品共享同一份能量数据
- 写入方块实体数据时包含类型 `id`，修复此前保存玩家背包时因缺少 `id` 导致的崩溃

#### 配方、标签与战利品

- 金属块 ↔ 金属锭（9:1）
- 金属锭 ↔ 金属粒（1:9）
- 粗锡、粗铅可在熔炉或高炉中冶炼为对应金属锭（0.7 经验）
- 锡矿石、铅矿石也可在熔炉或高炉中冶炼为对应金属锭，包含深板岩变种（0.7 经验）
- 核心、元素、金属锭与工具相关配方
- 通用标签：
    - `c:ingots`、`c:nuggets`、`c:raw_materials`、`c:ores`
    - `c:storage_blocks`、`c:elements`、`c:gems`
    - `c:tools`、`c:foods`
- 工具同时接入原版 `minecraft:swords`、`pickaxes`、`axes`、`shovels`、`hoes`
- 全局战利品规则：
    - `c:ores` 矿石有 10% 概率额外掉落 1 个核龙元素
    - 石头、深板岩、下界岩、末地石有 0.2% 概率额外掉落 1 个核龙元素
    - 凋灵、末影龙、坚守者、远古守卫者掉落 3-5 个腾龙元素

> 物品存储单元、能量存储单元与太阳能发电机目前主要通过创造模式获取，生存模式合成配方尚未加入。

#### 本地化

- 英语：`en_us`
- 简体中文：`zh_cn`
- 繁体中文：`zh_hk`、`zh_tw`

#### 数据生成

- 方块状态与方块模型（手写存储模型除外）
- 物品模型，包括工具手持模型
- 方块标签与物品标签
- 配方与解锁进度
- 方块战利品表
- 全局战利品修饰器
- 数据生成器按 `recipe`、`tag`、`model`、`loot` 分类

### 开发进度

| 模块       | 状态       | 说明                                                    |
| ---------- | ---------- | ------------------------------------------------------- |
| 金属材料   | 完成       | 四种金属及锭、粒、粗矿                                  |
| 金属块     | 完成       | 四种金属块与压缩/解压配方                               |
| 矿石方块   | 部分完成   | 方块、掉落与标签完成；无自然生成                        |
| 工具       | 完成       | 20 种工具、配方、模型、标签与创造栏；数值待平衡         |
| 晶体       | 完成       | 物品、纹理、标签与四语名称                              |
| 物品存储   | 完成       | 三级容量、GUI、组件保存、自动化能力与自定义模型         |
| 能量存储   | 完成       | 三级容量、GUI、多段能量、线缆能力与物品充放电           |
| 太阳能发电 | 完成       | 初始至卓越、分级缓存/输出与维度/天气/遮挡规则              |
| 配方与标签 | 大部分完成 | 基础材料与工具完成；存储单元配方待补                    |
| 本地化     | 完成       | `en_us`、`zh_cn`、`zh_hk`、`zh_tw`                      |
| 数据生成   | 完成       | 模型、标签、配方、进度、战利品与全局修饰器              |
| 世界生成   | 未开始     | 锡矿、铅矿的自然生成                                    |
| 加工链     | 部分完成   | 粗锡/粗铅与矿石可通过熔炉、高炉冶炼；自动化加工链待扩展 |
| 盔甲       | 未开始     |                                                         |
| JEI 支持   | 占位       | 插件为空实现                                            |
| 代码清理   | 完成       | MDK 示例注册器与演示配置已移除                          |

### 已知问题

- 锡矿与铅矿尚未自然生成，只能通过创造模式或调试手段获取。
- 物品存储单元、能量存储单元与太阳能发电机尚未加入生存模式合成配方。
- JEI 插件仍为空实现，没有额外的配方展示。
- 工具攻击力、攻击速度、等级与耐久仍处于早期平衡阶段。
- 本版本不兼容过去存档。
- 能量与物品存储单元允许嵌套存放；这是当前设计行为，不提供防嵌套限制。

### 后续计划

- [ ] 实现锡矿、铅矿的自然生成
- [ ] 扩展粗矿处理与自动化冶炼流程
- [ ] 补齐存储单元与太阳能发电机的生存模式合成配方
- [ ] 添加盔甲
- [ ] 扩展机器与自动化加工链
- [ ] 完善 JEI 配方展示
- [ ] 平衡工具与材料数值

### 构建与运行

```powershell
.\gradlew.bat compileJava
.\gradlew.bat runClient
.\gradlew.bat runData
```

> `runData` 当前可正常完成；手写方块模型与对应生成资源已做跳过处理。

### 许可

本项目采用 [MIT License](LICENSE)。

Copyright (c) 2026 Aestastel

---

## English

### Overview

Coraconic Tech is an early-development NeoForge tech mod for Minecraft 1.21.1. Its current content revolves around tin, lead, silver, silicon, coraconic metal, aviraconic metal, emberaconic metal, rose gold, and amber gold, and now includes item storage units, energy storage units, energy-capable storage items, and the related data-generation foundation.

### Target Environment

- Minecraft 1.21.1
- NeoForge 21.1.259+
- Java 21
- Gradle

### Current Version and Status

- `mod_version`: `0.0.10a`
- Latest version commit: `0.0.10a_A_261201_g`
- Last updated: 2026-12-01
- Early development: registry names, recipes, stats, textures, and data formats may still change
- **This version is not compatible with previous saves**

### Recent Changes

- `0.0.10a_A_261201_g`: added crafting recipes for the Primitive Energy Center Chip, Heat Generator, Alloying Machine, Instrument Assembling Machine, and Circuit Etching Machine; documented the crafting recipe provider; raised the main mod version to `0.0.10a`.
- `0.0.9e_A_261201_f`: reorganized the client package, grouping screens under `client.screen.machine`, `client.screen.storage`, `client.screen.generator`, and `client.screen.widget`, moving the JEI categories and `CoraconicJeiPlugin` to `client.jei`, and moving client events to `client.event`; raised the main mod version to `0.0.9e`.
- `0.0.9c_C_261201_e`: added the AE2 compatibility recipe provider with logic, calculation, and engineering processor circuit etching recipes; extended the Mekanism circuit etching compatibility chain from basic through advanced, elite, and ultimate control circuits; documented the AE2 provider; version marked as `0.0.9c_C_261201_e`.
- `0.0.9c_B_261201_d`: separated the circuit etching ingredient from the instrument assembling ingredient by adding `CircuitEtchingIngredient`; changed the circuit etching recipe result to `ItemStackReference` so compatibility outputs work without the target mod installed; added a Mekanism circuit etching compatibility recipe (1 Osmium Ingot + 1 Redstone → 1 Basic Control Circuit); version marked as `0.0.9c_B_261201_d`.
- `0.0.9d_A_261201_c`: reworked cross-mod compatibility recipe datagen to represent modded inputs and outputs as ResourceLocations, allowing complete recipe generation without the target mod installed; added Mekanism infused-alloy and reinforced-alloy compatibility recipes with runtime `mod_loaded` conditions; raised the main mod version to `0.0.9d`.
- `0.0.9c_A_261201_b`: registered Steel Ingot, Steel Nugget, and Steel Block; added steel block/ingot/nugget packing and unpacking recipes plus alloying steel recipes; added the Steel Block to beacon bases, pickaxe mining, and iron-tool tags; completed four-language names, creative entries, models, loot tables, and documentation; raised the main mod version to `0.0.9c`.
- `0.0.9b_B_261201_a`: added circuit etching recipes for wafer and clear wafer to Computation Circuit Primitive, plus the four-tier Computation Circuit and Energy Center Chip upgrade chains; added the dedicated `CircuitEtchingRecipe` and serializer; completed JEI and documentation updates.
- `0.0.9b_A_261130_e`: implemented the Circuit Etching Machine Primitive and Enhanced; added the `coraconic:circuit_etching` recipe type, JEI category, and catalysts; added blocks, block entities, menus, screens, energy capability, loot tables, creative-tab entries, four-language names, models, and textures; fixed the GUI texture spelling; raised the main mod version to `0.0.9b`.
- `0.0.9a_A_261130_b`: implemented the Primitive versions of the Alloying Machine, Resonance Crystallizing Machine, Smelting-Metallurgy Machine, and Instrument Assembling Machine; changed the Resonance Crystallizing Machine and Instrument Assembling Machine registry IDs to `_enhanced` and added `_primitive` variants; moved the Instrument Assembling Machine to profile-driven parameters; added the corresponding blocks, block entities, menus, screens, creative-tab entries, JEI catalysts, loot tables, four-language names, models, and textures; raised the main mod version to `0.0.9a`.
- `0.0.8c_A_261130_a`: standardized Tier naming to Primitive / Enhanced / Ascendant / Superior (初始 / 强化 / 跃升 / 卓越); renamed the related blocks, items, textures, tags, and language keys; aligned energy storage units and energy center chips with the four tiers; registered wafers, clear wafers, and computation circuits with recipes, tags, and localization; made the Plume of Dusk fire-resistant and completed its four-language entries; raised the main mod version to `0.0.8c`.
- `0.0.8b_B_261120_b`: registered wafer and clear wafer; added the wafer crafting recipe, clear wafer smelting/blasting recipes, and their unlock advancements; added `c:wafer`, `c:wafers`, `c:wafer/basic`, and `c:wafer/clear` tags; fixed the clear wafer recipe ID collision.
- `0.0.8b_A_261120_a`: registered Computation Circuits Primitive/Enhanced/Ascendant/Superior, used the existing textures, and added them to the main creative tab; added the `c:circuits` parent tag and `c:circuits/basic`, `primitive`, `advanced`, `enhanced`, `elite`, `ascendant`, `ultimate`, and `superior` tier tags; raised the main mod version to `0.0.8b`.
- `0.0.8a_A_261119_d`: completed the machine Tier migration and semantic naming; removed MK naming from machines, storage units, language keys, textures, and recipes; standardized Chinese and English names to `<machine> <tier>` with 初始/强化/跃升/卓越 and Primitive/Enhanced/Ascendant/Superior; changed item storage IDs to `item_storage_unit_primitive` / `enhanced` / `ascendant` without connecting them to the Tier system; added NeoForge GameTests for tiers, persistence, capabilities, and production-line layout; raised the main mod version to `0.0.8a`.
- `0.0.7i|C_261119_b`: fixed Instrument Assembling Machine ingredient matching and consumption under item competition with a max-flow assignment; added non-negative energy validation; corrected the `insassemble` recipe path to `instrument_assembling` and cleaned up old resources.
### Quick Start

1. Open the `Coraconic Tech` creative tab to find materials, crystals, ore blocks, both storage-unit families, Alloying Machine Primitive, Alloying Machine Enhanced, Alloying Machine Ascendant, Resonance Crystallizing Machine Primitive, Resonance Crystallizing Machine Enhanced, Smelting-Metallurgy Machine Primitive, Smelting-Metallurgy Machine Enhanced, Instrument Assembling Machine Primitive, Instrument Assembling Machine Enhanced, Circuit Etching Machine Primitive, Circuit Etching Machine Enhanced, Heat Generator Primitive, Solar Generators Primitive–Superior, and Geomagnetic Generators Primitive–Superior.
2. The `Coraconic Tech Tools` tab contains complete five-piece tool sets for all four materials.
3. Item storage units preserve contents like shulker boxes; energy storage units provide a charge slot, a discharge slot, an energy display, and the player inventory.
4. Energy storage unit items can be placed as blocks or charged/discharged in another unit's slots; hover over the item to inspect its charge.

### Implemented Content

#### Materials and Basic Items

- Tin, lead, silver, steel, silicon, wafer, clear wafer, Plume of Dusk, coraconic metal, aviraconic metal, emberaconic metal, rose gold, and amber gold
- Matching ingots and nuggets; raw ore items for tin, lead, and silver
- Common-metal, coraconic, aviraconic, emberaconic, effect amplification, spatial scaling, phase synchronization, mass-energy compensation, and central computation cores
- The five special cores are currently creative-only and do not have crafting recipes yet
- Energy Center Chips Primitive–Superior
- Computation Circuits Primitive–Superior
- Coraconic, aviraconic, and emberaconic elements
- Coraconic, aviraconic, and emberaconic diamond-structured crystals
- Emberaconic items, block items, and the Plume of Dusk are fire-resistant
- `hcv2`, a custom food item

#### Tools

- Five tools for each of the four materials, 20 tools in total:
    - Sword, pickaxe, axe, shovel, hoe
- Recipes, advancements, handheld models, and four-language names for every tool
- A dedicated tool creative tab
- Configurance Handle: Shift + mouse wheel cycles rotate, wrench, and configure modes
    - Rotate mode: right-click rotates clockwise; Shift + right-click rotates counter-clockwise
    - Wrench mode: right-click interacts normally; Shift + right-click dismantles the seven functional machines
    - Configure mode: does not interact with functional machines normally; right-click prints the clicked face's energy mode to chat, and Shift + right-click cycles input → output → input/output → blocked → input
- Tool stats are still in an early balancing stage

#### Blocks and World

- Tin, lead, silver, steel, coraconic metal, aviraconic metal, emberaconic metal, rose gold, and amber gold blocks
- Steel blocks can be used as beacon bases
- Tin ore, lead ore, and silver ore
- Deepslate tin ore, deepslate lead ore, and deepslate silver ore
- Ore blocks, drops, and tags are implemented; natural world generation is not

#### Item Storage Units

All three tiers use a fixed 9 rows; the column count grows with the tier:

| Tier |      Slots | GUI size | Notes               |
| ---- | ---------: | -------- | ------------------- |
| Primitive |   81 (9×9) | 176×276  | Primitive item storage |
| Enhanced   | 162 (9×18) | 338×276  | Enhanced item storage   |
| Ascendant  | 243 (9×27) | 500×276  | Ascendant item storage  |

- Item storage unit display names follow the tier suffix form, but these units are not connected to the machine Tier system
- Hoppers, pipes, and other automation can access the inventory through `Capabilities.ItemHandler.BLOCK`
- Breaking, creative-breaking, or pick-blocking the unit stores its inventory in the `minecraft:container` component; it is restored when placed
- The item tooltip reports whether contents are saved and how many slots are occupied
- Inventory and hotbar slots show occupied-slot usage as a yellow durability-style bar
- A single drag is limited to 120 slots to avoid exceeding the 128-entry `container_click` packet limit
- All three tiers use hand-authored Blockbench block models and tier-specific textures; data generation skips these models

#### Energy Storage Units

| Tier |         Capacity | Transfer rate |
| ---- | ---------------: | ------------: |
| Primitive |    32,000,000 FE |    4,000,000 FE/t |
| Enhanced  |   320,000,000 FE |   16,000,000 FE/t |
| Ascendant | 3,200,000,000 FE |   64,000,000 FE/t |

- Each unit has two machine slots:
    - Charge slot: transfers energy from the unit into an item
    - Discharge slot: transfers energy from an item into the unit
- The GUI shows current energy, capacity, a large energy display, and the player inventory
- Energy is abbreviated with `k FE`, `M FE`, or `G FE` above the corresponding thresholds, with two decimal places; hold Shift to show the full FE values
- Capacities above `Integer.MAX_VALUE`, such as Superior, are split into multiple int-sized banks. Different faces expose different banks, while the GUI and internal item transfer use the full long value
- Each face can independently be set to input, output, input/output, or blocked; all faces default to input/output
- The GUI has a shared face configuration button and popup outside its upper-left edge: left-click cycles forward, right-click cycles backward, the expanded panel does not cover the inventory or main UI, and the Configurance Handle configure mode edits the same settings
- Input faces actively pull from adjacent energy blocks, output faces actively push to them, and blocked faces reject all external input/output
- Energy is exposed to cables and machines through `Capabilities.EnergyStorage.BLOCK` with per-face mode gating

#### Alloying Machine Primitive

- Internal buffer: `160,000 FE`, receiving energy from every side at up to `5,000 FE/t`
- Three input slots, one output slot, and one discharge slot; the output slot only allows extraction
- The discharge slot only accepts energy-extractable items and feeds up to `5,000 FE/t` into the buffer; it never charges the item
- A central processing progress bar is present
- Reuses the existing alloying recipes without adding a new recipe type
- JEI provides a dedicated Alloying Machine category with counted inputs, a progress arrow, output, energy, and time information
- Breaking the block preserves stored energy, all five slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Alloying Machine Enhanced

- Internal buffer: `320,000 FE`, receiving energy from every side at up to `10,000 FE/t`
- Three input slots, one output slot, and one discharge slot; the output slot only allows extraction
- The discharge slot only accepts energy-extractable items and feeds up to `10,000 FE/t` into the buffer; it never charges the item
- A central processing progress bar is present
- Test recipe: 4 gold ingots + 4 netherite scraps → 1 netherite ingot
- The test recipe costs `20,000 FE` and takes `100 ticks`
- JEI provides a dedicated Alloying Machine category with counted inputs, a progress arrow, output, energy, and time information
- Breaking the block preserves stored energy, all five slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Alloying Machine Ascendant

- Internal buffer: `1,040,000 FE`, receiving energy from every side at up to `40,000 FE/t`
- Three independent production lines, each with three input slots and one output slot; all three can work at the same time
- All lines share the energy buffer and one discharge slot
- Processing runs at `1.2x` Enhanced speed by default while preserving each recipe's total energy cost
- Output slots only allow extraction
- The discharge slot only accepts energy-extractable items and feeds up to `40,000 FE/t` into the buffer; it never charges the item
- Each production line has its own processing progress bar
- Reuses the existing alloying recipes without adding a new recipe type
- The JEI Alloying Machine category lists both Enhanced and Ascendant tiers as catalysts
- Breaking the block preserves stored energy, all 13 slot contents, and all three production-line progress values
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Resonance Crystallizing Machine Primitive

- Internal buffer: `320,000 FE`, receiving energy from every side at up to `500 FE/t`
- Two input slots, one output slot, and one energy slot; the output slot only allows extraction
- The energy slot only accepts energy-receiving items and charges them from the buffer at up to `500 FE/t`
- A central processing progress bar is present
- Reuses the existing resonance crystallizing recipes without adding a new recipe type
- JEI provides a dedicated Resonance Crystallizing Machine category with counted inputs, a progress arrow, output, energy, and time information
- Breaking the block preserves stored energy, all four slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Resonance Crystallizing Machine Enhanced

- Internal buffer: `640,000 FE`, receiving energy from every side at up to `1,000 FE/t`
- Two input slots, one output slot, and one energy slot; the output slot only allows extraction
- The energy slot only accepts energy-receiving items and charges them from the buffer at up to `1,000 FE/t`
- A central processing progress bar is present
- Current recipes:
  - 1 diamond + 1 charcoal → 2 diamonds (`100,000 FE`, `150 ticks`)
  - 2 diamonds + 1 coal → 3 diamonds (`100,000 FE`, `150 ticks`)
  - 1 diamond + 1 coraconic element → 1 coraconic diamond structured crystal (`1,000,000 FE`, `600 ticks`)
  - 1 diamond + 1 aviraconic element → 1 aviraconic diamond structured crystal (`1,000,000 FE`, `600 ticks`)
  - 1 quartz + 1 netherrack → 2 quartz (`10,000 FE`, `80 ticks`)
  - 1 emerald + 1 raw copper → 2 emeralds (`100,000 FE`, `50 ticks`)
- JEI provides a dedicated Resonance Crystallizing Machine category with counted inputs, a progress arrow, output, energy, and time information
- Breaking the block preserves stored energy, all four slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Smelting-Metallurgy Machine Primitive

- Internal buffer: `160,000 FE`, receiving energy from every side at up to `5,000 FE/t`
- One input slot, one output slot, and one power slot; the output slot only allows extraction
- The power slot only accepts energy-extractable items and feeds up to `5,000 FE/t` into the buffer; it never charges the item
- Uses all vanilla smelting recipes, consumes no fuel, and produces no experience
- Consumes `2 FE` per processing tick; pauses when energy is insufficient or the output slot is full
- A central processing progress bar is present
- Breaking the block preserves stored energy, all three slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Smelting-Metallurgy Machine Enhanced

- Internal buffer: `320,000 FE`, receiving energy from every side at up to `10,000 FE/t`
- One input slot, one output slot, and one power slot; the output slot only allows extraction
- The power slot only accepts energy-extractable items and feeds up to `10,000 FE/t` into the buffer; it never charges the item
- Uses all vanilla smelting recipes, consumes no fuel, and produces no experience
- Consumes `2 FE` per processing tick; pauses when energy is insufficient or the output slot is full
- A central processing progress bar is present
- Breaking the block preserves stored energy, all three slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Instrument Assembling Machine Primitive

- Internal buffer: `128,000,000 FE`, receiving energy from every side at up to `9,800 FE/t`
- Five input slots, one output slot, and one charging slot; the output slot only allows extraction
- The charging slot only accepts energy-receiving items and charges them from the buffer at up to `9,800 FE/t`
- A central processing progress bar is present
- Reuses the existing instrument assembling recipes without adding a new recipe type
- JEI provides a dedicated Instrument Assembling Machine category with counted inputs, a progress arrow, output, energy, and time information
- Breaking the block preserves stored energy, all seven slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Instrument Assembling Machine Enhanced

- Internal buffer: `256,000,000 FE`, receiving energy from every side at up to `19,600 FE/t`
- Five input slots, one output slot, and one charging slot; the output slot only allows extraction
- The charging slot only accepts energy-receiving items and charges them from the buffer at up to `19,600 FE/t`
- A central processing progress bar is present
- Current recipe:
  - 1 common-metal core + 1 glass pane tag (`c:glass_panes`) → 1 Solar Generator Primitive (`640 FE`, `40 ticks`)
- JEI provides a dedicated Instrument Assembling Machine category with counted inputs, a progress arrow, output, energy, and time information
- Breaking the block preserves stored energy, all seven slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Circuit Etching Machine Primitive

- Internal buffer: `128,000,000 FE`, receiving energy from every side at up to `9,800 FE/t`
- Five input slots, one output slot, and one charging slot; the output slot only allows extraction
- The charging slot only accepts energy-receiving items and charges them from the buffer at up to `9,800 FE/t`
- A central processing progress bar is present
- Uses the `coraconic:circuit_etching` recipe type
- Current recipes:
  - 1 Wafer + 1 Gold Ingot + 1 Redstone → 2 Computation Circuit Primitive (`1,280 FE`, `40 ticks`)
  - 1 Clear Wafer + 1 Gold Ingot + 1 Redstone → 4 Computation Circuit Primitive (`2,560 FE`, `40 ticks`)
  - 4 Computation Circuit Primitive + 1 Coraconic Ingot + 1 Coraconic Element → 4 Computation Circuit Enhanced (`5,120 FE`, `60 ticks`)
  - 4 Computation Circuit Enhanced + 1 Aviraconic Ingot + 1 Aviraconic Element → 4 Computation Circuit Ascendant (`10,240 FE`, `80 ticks`)
  - 4 Computation Circuit Ascendant + 1 Emberaconic Ingot + 1 Emberaconic Element → 4 Computation Circuit Superior (`20,480 FE`, `100 ticks`)
  - 1 Copper Block + 1 Redstone + 1 Tin Ingot + 1 Lead Ingot → 4 Energy Center Chip Primitive (`2,560 FE`, `40 ticks`)
  - 4 Energy Center Chip Primitive + 1 Redstone + 1 Coraconic Ingot + 1 Gold Ingot → 4 Energy Center Chip Enhanced (`5,120 FE`, `60 ticks`)
  - 4 Energy Center Chip Enhanced + 1 Redstone + 1 Aviraconic Ingot + 1 Diamond → 4 Energy Center Chip Ascendant (`10,240 FE`, `80 ticks`)
  - 4 Energy Center Chip Ascendant + 1 Redstone + 1 Emberaconic Ingot + 1 Netherite Scrap → 4 Energy Center Chip Superior (`20,480 FE`, `100 ticks`)
- JEI provides a dedicated Circuit Etching Machine category
- Breaking the block preserves stored energy, all seven slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Circuit Etching Machine Enhanced

- Internal buffer: `256,000,000 FE`, receiving energy from every side at up to `19,600 FE/t`
- Five input slots, one output slot, and one charging slot; the output slot only allows extraction
- The charging slot only accepts energy-receiving items and charges them from the buffer at up to `19,600 FE/t`
- A central processing progress bar is present
- Uses the `coraconic:circuit_etching` recipe type
- Current recipes:
  - 1 Wafer + 1 Gold Ingot + 1 Redstone → 2 Computation Circuit Primitive (`1,280 FE`, `40 ticks`)
  - 1 Clear Wafer + 1 Gold Ingot + 1 Redstone → 4 Computation Circuit Primitive (`2,560 FE`, `40 ticks`)
  - 4 Computation Circuit Primitive + 1 Coraconic Ingot + 1 Coraconic Element → 4 Computation Circuit Enhanced (`5,120 FE`, `60 ticks`)
  - 4 Computation Circuit Enhanced + 1 Aviraconic Ingot + 1 Aviraconic Element → 4 Computation Circuit Ascendant (`10,240 FE`, `80 ticks`)
  - 4 Computation Circuit Ascendant + 1 Emberaconic Ingot + 1 Emberaconic Element → 4 Computation Circuit Superior (`20,480 FE`, `100 ticks`)
  - 1 Copper Block + 1 Redstone + 1 Tin Ingot + 1 Lead Ingot → 4 Energy Center Chip Primitive (`2,560 FE`, `40 ticks`)
  - 4 Energy Center Chip Primitive + 1 Redstone + 1 Coraconic Ingot + 1 Gold Ingot → 4 Energy Center Chip Enhanced (`5,120 FE`, `60 ticks`)
  - 4 Energy Center Chip Enhanced + 1 Redstone + 1 Aviraconic Ingot + 1 Diamond → 4 Energy Center Chip Ascendant (`10,240 FE`, `80 ticks`)
  - 4 Energy Center Chip Ascendant + 1 Redstone + 1 Emberaconic Ingot + 1 Netherite Scrap → 4 Energy Center Chip Superior (`20,480 FE`, `100 ticks`)
- JEI provides a dedicated Circuit Etching Machine category
- Breaking the block preserves stored energy, all seven slot contents, and progress
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Heat Generator Primitive

- Internal buffer: `96,000 FE`, with up to `600 FE/t` input/output per face
- Output-slot charge rate: `600 FE/t`
- One output slot and one fuel slot
- The fuel slot accepts normal furnace fuel or fluid containers holding a burnable fluid
- Fluid containers consume `1000 mB` at a time, using the matching bucket item's furnace burn time
- Container fuels such as lava buckets leave their empty container behind, while other fluid containers keep their updated container
- Fuel burn time converts at `1 tick = 1` heat unit
- Heat buffer capacity: `640,000`
- Stops converting fuel when the full burn time cannot fit
- `Initiactive` mode consumes up to `40` heat per tick and generates `2 FE` per heat unit; when less than `40` heat remains, it uses the remainder and drains heat to `0`
- `Passive` mode triggers when at least one of the six adjacent blocks is lava or flowing lava and no consumable heat remains, generating `10 FE/t` per lava block without consuming heat
- `Mix` mode triggers when both heat and adjacent lava are present, consuming up to `40` heat and generating the `80 FE/t` active rate plus `5 FE/t` per lava block on a full tick
- Heat is consumed first; `Passive` is used only when no heat remains. Mode order is `Mix > Initiactive > Passive > Null`
- Enters `Null` when there is no heat, no adjacent lava, or insufficient energy space; energy space limitations do not consume heat
- The heat buffer has no external input/output capability
- Breaking the block preserves stored energy, heat, and both slot contents
- Currently obtained in creative mode only; the machine itself has no crafting recipe yet

#### Solar Generator Primitive

- Internal buffer: `96,000 FE`
- Generates `30 FE/t` during daytime, outside the Nether, while sky light is greater than 10 and no full opaque block blocks the entire sky column above
- Each face can independently be set to input, output, input/output, or blocked; all faces default to output
- The GUI has the same shared face configuration button and popup outside its upper-left edge: left-click cycles forward, right-click cycles backward, the expanded panel does not cover the inventory or main UI, and the Configurance Handle configure mode remains available
- Output faces actively push up to `600 FE/t` per face, while input faces can also actively pull from adjacent energy blocks; blocked faces reject all external input/output
- The GUI has a black/green CLI panel in the center, the output/charge slot on the right, and the vertical energy bar, energy text, and player inventory on the left
- The CLI shows `>Power Generating System`, `>Generation <tier> - Version <mod_version>`, `>Power: <rule rate> FE/t`, and `>Mode: <mode>`
- Mode priority is `Radiation (Superior) > Nether > Reflection > End/Solar > Thunder > Solar/Lunar`; the End is always in `Solar` mode when unobstructed and remains `Reflection` when obstructed; Primitive/Enhanced use `Null` during daytime with insufficient sky light; generation is bound to the mode, and `Power` does not drop to zero merely because the buffer is full
- The output slot only accepts energy-receiving items; the buffer charges that item first, then exposes the remainder to external sides
- Breaking the block keeps buffered energy and face configuration in the block item; output-slot contents drop separately
- Energy is exposed to cables and machines through `Capabilities.EnergyStorage.BLOCK` with per-face mode gating

#### Geomagnetic Generators Primitive–Superior

| Tier |      Capacity | Per-face output | Item charge | Overworld | Nether | End |
| ---- | ------------: | --------------: | ----------: | --------: | -----: | --: |
| Primitive |    96,000 FE |        600 FE/t |    600 FE/t |   2 FE/t | 3 FE/t | 6 FE/t |
| Enhanced   |   192,000 FE |      1,200 FE/t |  1,200 FE/t |   6 FE/t | 16 FE/t | 32 FE/t |
| Ascendant  |   480,000 FE |      2,400 FE/t |  2,400 FE/t |  32 FE/t | 56 FE/t | 112 FE/t |
| Superior  | 1,920,000 FE |      9,600 FE/t |  9,600 FE/t | 112 FE/t | 320 FE/t | 640 FE/t |

- Each tier reuses the matching solar tier's buffer, per-face output, item charging, output slot, face configuration, GUI, and drop persistence
- The Overworld requires Y &lt; -59
- The Nether, modded dimensions, and the End require Y &lt; 6
- The Overworld: requires bedrock directly below and generates `2 FE/t` in `Overworld` mode
- The Nether and modded dimensions: require bedrock directly below and generate `3 FE/t` in `Nether` mode
- The End: requires empty space directly below and generates `6 FE/t` in `End` mode
- Any other case uses `Null` mode and generates `0 FE/t`
- The GUI reuses the Solar Generator Primitive texture and CLI, with `>Geomagnetic Energy` on the last line
- Currently obtained in creative mode only; no crafting recipes yet

#### Solar Generators Enhanced–Superior

| Tier |      Capacity | Per-face output | Item charge |
| ---- | ------------: | --------------: | ----------: |
| Enhanced  |   192,000 FE |    1,200 FE/t | 1,200 FE/t |
| Ascendant |   480,000 FE |    2,400 FE/t | 2,400 FE/t |
| Superior | 1,920,000 FE |    9,600 FE/t | 9,600 FE/t |

- Solar Generators Enhanced–Superior share the Solar Generator Primitive's output slot, face-mode configuration, GUI, and drop persistence
- Enhanced: outside the Nether, during daytime, with sky light above 10 and no full opaque obstruction above, generates `120 FE/t`; thunderstorms reduce sky light to 10, so generation stops
- Ascendant: outside the Nether with no full opaque obstruction above; thunder `120 FE/t`, daytime `240 FE/t`, night `120 FE/t`
- Superior: always `80 FE/t` in the Nether; outside the Nether with obstruction `80 FE/t`; without obstruction, thunder `360 FE/t`, daytime `960 FE/t`, night `240 FE/t`
- Superior: at `Y >= 315` in the Overworld or `Y >= 250` in the Nether, the End, and other modded dimensions, enters `Radiation` mode ahead of all other modes and generates `1,440 FE/t`; Primitive–Ascendant never use this mode
- Currently obtained in creative mode only; no crafting recipes yet

#### Energy Storage Unit Items

- The item tooltip shows current charge and capacity, for example `Energy: 1.00 G / 3.20 G FE`
- Inventory and hotbar slots show the current charge as a green durability-style bar
- The item registers `Capabilities.EnergyStorage.ITEM` and works as a portable FE container
- It can be placed in another unit's charge or discharge slot for two-way charging
- Breaking, creative-breaking, or pick-blocking the unit preserves its energy, internal slots, and six face modes
- Charging writes back to `minecraft:block_entity_data` while preserving the unit's internal inventory
- Energy unit items have a maximum stack size of 1 so multiple items cannot share one energy component
- The block entity data now includes its type `id`, fixing the previous player-inventory save crash caused by a missing `id`

#### Recipes, Tags, and Loot

- Metal blocks ↔ metal ingots (9:1)
- Metal ingots ↔ metal nuggets (1:9)
- Raw tin and raw lead can be smelted or blasted into the corresponding metal ingots (0.7 XP)
- Tin and lead ores can also be smelted or blasted into the corresponding ingots, including deepslate variants (0.7 XP)
- Recipes for cores, elements, metal ingots, and tools
- Common tags:
    - `c:ingots`, `c:nuggets`, `c:raw_materials`, `c:ores`
    - `c:storage_blocks`, `c:elements`, `c:gems`
    - `c:tools`, `c:foods`
- Tools are also registered under the vanilla `minecraft:swords`, `pickaxes`, `axes`, `shovels`, and `hoes` tags
- Global loot modifiers:
    - `c:ores` blocks have a 10% chance to additionally drop one coraconic element
    - Stone, deepslate, netherrack, and end stone have a 0.2% chance to additionally drop one coraconic element
    - The wither, ender dragon, warden, and elder guardian drop 3-5 aviraconic elements

> Item storage units, energy storage units, and the solar generator are currently obtained primarily in creative mode; survival recipes have not been added yet.

#### Localization

- English: `en_us`
- Simplified Chinese: `zh_cn`
- Traditional Chinese: `zh_hk`, `zh_tw`

#### Data Generation

- Block states and block models, except the hand-authored storage models
- Item models, including handheld tool models
- Block and item tags
- Recipes and unlock advancements
- Block loot tables
- Global loot modifiers
- Data generators split into `recipe`, `tag`, `model`, and `loot` packages

### Progress

| Module           | Status          | Notes                                                                             |
| ---------------- | --------------- | --------------------------------------------------------------------------------- |
| Metal materials  | Complete        | Four metals, ingots, nuggets, and raw materials                                   |
| Metal blocks     | Complete        | Four metal blocks with packing/unpacking recipes                                  |
| Ore blocks       | Partial         | Blocks, drops, and tags done; no world generation                                 |
| Tools            | Complete        | 20 tools with recipes, models, tags, and creative tab; stats pending balance      |
| Crystals         | Complete        | Items, textures, tags, and four-language names                                    |
| Item storage     | Complete        | Three tiers, GUI, component persistence, automation capability, and custom models |
| Energy storage   | Complete        | Three tiers, GUI, multi-bank storage, cable capability, and item charging         |
| Solar generator  | Complete        | Primitive–Superior, tiered buffers/output, and dimension/weather/obstruction rules        |
| Recipes and tags | Mostly complete | Materials and tools done; storage recipes pending                                 |
| Localization     | Complete        | `en_us`, `zh_cn`, `zh_hk`, `zh_tw`                                                |
| Data generation  | Complete        | Models, tags, recipes, advancements, loot tables, and global modifiers            |
| World generation | Not started     | Natural tin and lead ore generation                                               |
| Processing chain | Partial         | Raw tin/lead and ores can be smelted/blasted; automated processing chain pending  |
| Armor            | Not started     |                                                                                   |
| JEI support      | Placeholder     | Empty plugin implementation                                                       |
| Code cleanup     | Complete        | MDK example registrars and demo configuration removed                             |

### Known Issues

- Tin and lead ores do not generate naturally yet; they are only obtainable in creative mode or through debugging.
- Item storage units, energy storage units, and the solar generator do not have survival crafting recipes yet.
- The JEI plugin is still empty and provides no extra recipe information.
- Tool attack damage, attack speed, tier, and durability values are still being balanced.
- This version is not compatible with previous saves.
- Storage units may be nested inside each other by design; there is no anti-nesting restriction.

### Roadmap

- [ ] Implement natural tin and lead ore generation
- [ ] Expand raw ore processing and automated smelting
- [ ] Add survival recipes for both storage-unit families and the solar generator
- [ ] Add armor
- [ ] Expand machines and automated processing chains
- [ ] Complete JEI recipe integration
- [ ] Balance tool and material stats

### Build and Run

```powershell
.\gradlew.bat compileJava
.\gradlew.bat runClient
.\gradlew.bat runData
```

> `runData` currently completes successfully; hand-authored block models and their generated resources are skipped as intended.

### License

This project is licensed under the [MIT License](LICENSE).

Copyright (c) 2026 Aestastel
