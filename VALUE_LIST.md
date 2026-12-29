# Coraconic Tech Numerical Reference

- **Version**: `0.1.6a`
- **Last Updated**: 2026-12-29

[English Documentation (README.md)](README.md) · [简体中文数值表 (VALUE_LIST.zh-CN.md)](VALUE_LIST.zh-CN.md) · [Changelog (CHANGELOG.md)](CHANGELOG.md)

> Compiled directly from live `0.1.6a` source constants and lookup tables.  
> `FE/t` denotes Forge Energy per tick; energy buffers use `FE`; fluids use `mB` (`1 B = 1,000 mB`).

---

## 1. Tier Baselines & Machine Upgrade Curves

### Tier Profiles (`TierProfile`)

| Tier | ID | Index | Parallel Lines | Base Speed Mult | Reference Capacity Mult | Reference Transfer Mult |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| Primitive | `primitive` | `0` | `1` | `1.0x` | `1.0x` | `1.0x` |
| Enhanced | `enhanced` | `1` | `3` | `1.0x` | `2.0x` | `2.0x` |
| Ascendant | `ascendant` | `2` | `5` | `1.2x` | `4.0x` | `4.0x` |
| Superior | `superior` | `3` | `7` | `1.5x` | `8.0x` | `8.0x` |

- Exact per-machine buffers and transfer rates are governed by `MachineProfiles` and listed in the sections below.

### Generic Upgrade Plugin Curves (`MachineUpgradeTable`, 0–8 Installed)

| Installed Count | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Speed Multiplier** (`24^(n/8)`) | `1.00x` | `1.49x` | `2.21x` | `3.29x` | `4.90x` | `7.29x` | `10.84x` | `16.13x` | `24.00x` |
| **Energy Storage Mult** (`10^(n/8)`) | `1.00x` | `1.33x` | `1.78x` | `2.37x` | `3.16x` | `4.22x` | `5.62x` | `7.50x` | `10.00x` |
| **Energy Consumption Mult** (`10^(-n/8)`) | `1.00x` | `0.75x` | `0.56x` | `0.42x` | `0.32x` | `0.24x` | `0.18x` | `0.13x` | `0.10x` |
| **Batch Size** (per line) | `1` | `2` | `4` | `8` | `12` | `16` | `24` | `32` | `64` |
| **Capacity Upgrade Mult** (cabinet-only) | `×1` | `×2` | `×3` | `×4` | `×5` | `×8` | `×10` | `×12` | `×16` |

- Effective time = `max(1, round(baseTime / speedMult))`; effective energy = `max(1, round(baseEnergy × consumptionMult))`.
- Specialized single-install upgrades (max `1` each): **Backfill**, **Solidification**, **Boundary**, **Dewatering**, and **Filter Upgrade (Mekanism compat)**.

---

## 2. Processing Machines (10 Families)

All multi-line processing machines share 1 energy-item discharge slot, support the 4 generic upgrades (Speed / Storage / Consumption / Batch), support relative-face item & energy I/O config, and provide an Auto-Balance toggle (off by default) on 3/5/7-line tiers.

### 1. Alloying Furnace (3 Inputs + 1 Output per Line)

| Tier | Energy Buffer | Max Input / Discharge | Lines | Speed Mult |
| :--- | ---: | ---: | :---: | :---: |
| Primitive | `160,000 FE` | `5,000 FE/t` | `1` | `1.0x` |
| Enhanced | `320,000 FE` | `10,000 FE/t` | `3` | `1.0x` |
| Ascendant | `1,040,000 FE` | `40,000 FE/t` | `5` | `1.2x` |
| Superior | `4,000,000 FE` | `160,000 FE/t` | `7` | `1.5x` |

### 2. Resonance Crystallizing Machine (2 Inputs + 1 Output per Line)

| Tier | Energy Buffer | Max Input / Discharge | Lines | Speed Mult |
| :--- | ---: | ---: | :---: | :---: |
| Primitive | `320,000 FE` | `500 FE/t` | `1` | `1.0x` |
| Enhanced | `640,000 FE` | `1,000 FE/t` | `3` | `1.0x` |
| Ascendant | `2,080,000 FE` | `4,000 FE/t` | `5` | `1.2x` |
| Superior | `8,000,000 FE` | `16,000 FE/t` | `7` | `1.5x` |

### 3. Fluid Crystallizing Machine (1 Fluid Tank + 1 Container Drain + 1 Output per Line)

| Tier | Energy Buffer | Max Input / Discharge | Tank Capacity / Line | Lines | Speed Mult |
| :--- | ---: | ---: | ---: | :---: | :---: |
| Primitive | `320,000 FE` | `5,000 FE/t` | `8,000 mB` | `1` | `1.0x` |
| Enhanced | `640,000 FE` | `10,000 FE/t` | `16,000 mB` | `3` | `1.0x` |
| Ascendant | `2,080,000 FE` | `40,000 FE/t` | `32,000 mB` | `5` | `1.2x` |
| Superior | `8,000,000 FE` | `160,000 FE/t` | `64,000 mB` | `7` | `1.5x` |

- Also supports relative-face fluid input configuration.

### 4. Smelting Metallurgy Furnace (1 Input + 1 Output per Line)

| Tier | Energy Buffer | Max Input / Discharge | Base Smelt Power | Lines | Speed Mult |
| :--- | ---: | ---: | :---: | :---: | :---: |
| Primitive | `160,000 FE` | `5,000 FE/t` | `2 FE/t` | `1` | `1.0x` |
| Enhanced | `320,000 FE` | `10,000 FE/t` | `2 FE/t` | `3` | `1.0x` |
| Ascendant | `1,040,000 FE` | `40,000 FE/t` | `2 FE/t` | `5` | `1.2x` |
| Superior | `4,000,000 FE` | `160,000 FE/t` | `2 FE/t` | `7` | `1.5x` |

- Runs all vanilla smelting recipes using FE only (no fuel, no XP). Base total energy = `2 × cookTime`.

### 5. Instrument Assembling Machine & 6. Circuit Etching Machine (5 Inputs + 1 Output per Line)

Both machine families share the same electrical profile:

| Tier | Energy Buffer | Max Input / Discharge | Lines | Speed Mult |
| :--- | ---: | ---: | :---: | :---: |
| Primitive | `128,000,000 FE` | `9,800 FE/t` | `1` | `1.0x` |
| Enhanced | `256,000,000 FE` | `19,600 FE/t` | `3` | `1.0x` |
| Ascendant | `832,000,000 FE` | `78,400 FE/t` | `5` | `1.2x` |
| Superior | `3,200,000,000 FE` | `313,600 FE/t` | `7` | `1.5x` |

### 7. Crushing Machine (1 Input + 1 Output per Line)

| Tier | Energy Buffer | Max Input / Discharge | Lines | Speed Mult |
| :--- | ---: | ---: | :---: | :---: |
| Primitive | `160,000 FE` | `5,000 FE/t` | `1` | `1.0x` |
| Enhanced | `320,000 FE` | `10,000 FE/t` | `3` | `1.0x` |
| Ascendant | `1,040,000 FE` | `40,000 FE/t` | `5` | `1.2x` |
| Superior | `4,000,000 FE` | `160,000 FE/t` | `7` | `1.5x` |

### 8. Extraction Separator (1 Input + 1 Output per Line)

| Tier | Energy Buffer | Max Input / Discharge | Lines | Speed Mult |
| :--- | ---: | ---: | :---: | :---: |
| Primitive | `160,000 FE` | `5,000 FE/t` | `1` | `1.0x` |
| Enhanced | `320,000 FE` | `10,000 FE/t` | `3` | `1.0x` |
| Ascendant | `1,040,000 FE` | `40,000 FE/t` | `5` | `1.2x` |
| Superior | `4,000,000 FE` | `160,000 FE/t` | `7` | `1.5x` |

### 9. Solid Liquefier (1 Item Input + 1 Fluid Tank + 1 Container Fill per Line)

| Tier | Energy Buffer | Max Input / Discharge | Tank Capacity / Line | Lines | Speed Mult |
| :--- | ---: | ---: | ---: | :---: | :---: |
| Primitive | `320,000 FE` | `5,000 FE/t` | `100,000 mB` | `1` | `1.0x` |
| Enhanced | `640,000 FE` | `10,000 FE/t` | `200,000 mB` | `3` | `1.0x` |
| Ascendant | `2,080,000 FE` | `40,000 FE/t` | `400,000 mB` | `5` | `1.2x` |
| Superior | `8,000,000 FE` | `160,000 FE/t` | `800,000 mB` | `7` | `1.5x` |

- Supports output-only relative-face fluid configuration with active pushing.

### 10. Element Transmutation Machine (Single High-Tier)

| Property | Value |
| :--- | ---: |
| Energy Buffer | `3,200,000,000 FE` |
| Max Input / Discharge | `313,600 FE/t` |
| Lines / Speed Mult | `1` line / `1.0x` |
| Slots | 5 unordered inputs + 1 output + 1 discharge |
| Supported Upgrades | Speed, Energy Storage, Energy Consumption, Batch (max 8 each) |

---

## 3. Utility Machines (4 Devices)

### 1. Fluid Extraction Pump

| Property | Value |
| :--- | ---: |
| Model Dimensions | `12×12×16` pixels (auto-extending horizontal neighbor struts) |
| Pumping Volume | `16×16×16` connected fluid pool directly below (`X/Z: -8..+7`, `Y: -1..-16`) |
| Fluid Buffer / Auto-Output | `96,000 mB` (`96 B`) / `4,000 mB/t` |
| Base Energy Buffer / Max Input | `640,000 FE` / `10,000 FE/t` |
| Base Collection / Base Power | `50 mB/t` / `50 FE/t` |
| Source Consumption | Non-destructive on water; consumes non-water sources farthest/deepest first (`1,000 mB` per source) |
| Face Config | Top fluid output (Output/Disabled); 4 horizontal sides energy input (Input/Disabled) |
| Supported Upgrades | Speed, Energy Storage, Energy Consumption (max 8); when Mekanism is loaded, accepts `mekanism:upgrade_filter` (max 1) to output `mekanism:heavy_water` from water |

### 2. Time Converter

| Property | Value |
| :--- | ---: |
| Base Energy Buffer / Max Input | `1,000,000 FE` (up to `10,000,000 FE` with storage upgrades) / `20,000 FE/t` |
| Shift Behavior | Forward-only shift to any `0–24000` time-of-day without rewinding world days |
| Base Cost | `10 FE / tick` shifted (Skip Day `+24,000 ticks` = `240,000 FE` base) |
| Presets | Day `1000` · Noon `6000` · Evening `12000` · Night `13000` · Midnight `18000` + Skip Day |
| Redstone & Upgrades | Edge-triggered redstone (Ignore / High / Low × Target Time or Skip Day); Energy Storage & Consumption upgrades (max 8 each) |

### 3. Weather Converter

| Property | Value |
| :--- | ---: |
| Base Energy Buffer / Max Input | `1,000,000 FE` (up to `10,000,000 FE` with storage upgrades) / `20,000 FE/t` |
| Base Cost per Switch | Uniform `100,000 FE` (`10,000 FE` with 8 consumption upgrades) |
| Weather Targets | Clear / Rain / Thunder using vanilla randomized natural durations |
| Redstone & Upgrades | Edge-triggered redstone (Ignore / High / Low); Energy Storage & Consumption upgrades (max 8 each) |

### 4. Neutrino Capturer (Superior Single-Tier)

| Property | Value |
| :--- | ---: |
| Energy Buffer / Max Input | `8,000,000 FE` / `160,000 FE/t` |
| Fluid Buffer | `64,000 mB` (`64 B`, output-only face config + active push) |
| Detection Faces | `5` faces (`UP`, `NORTH`, `SOUTH`, `EAST`, `WEST`; excludes `DOWN`) for `Radiation`-mode Superior Solar Generators |
| Fixed Power Cost | `8,000 FE/t` whenever active (`N >= 1`) |
| Neutrino Output | `N × 2 mB/t` (`2 / 4 / 6 / 8 / 10 mB/t` for `1–5` sources; `×N` energy efficiency) |
| Slots | 1 fluid output container slot + 1 energy discharge slot |

---

## 4. Generators (4 Families)

### 1. Heat Generator

| Tier | Energy Buffer | Max Face Transfer / Charge | Heat Buffer | Active Heat/t | FE / Heat | Active Full Output | Passive / Lava | Mix Bonus / Lava | Extended Heat Sources |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | :---: |
| Primitive | `96,000 FE` | `600 FE/t` | `640,000` | `40` | `2 FE` | `80 FE/t` | `10 FE/t` | `+5 FE/t` | No |
| Enhanced | `192,000 FE` | `1,200 FE/t` | `1,280,000` | `80` | `3 FE` | `240 FE/t` | `25 FE/t` | `+15 FE/t` | No |
| Ascendant | `480,000 FE` | `2,400 FE/t` | `2,560,000` | `160` | `4 FE` | `640 FE/t` | `60 FE/t` | `+40 FE/t` | Yes |
| Superior | `1,920,000 FE` | `9,600 FE/t` | `5,120,000` | `320` | `6 FE` | `1,920 FE/t` | `160 FE/t` | `+120 FE/t` | Yes |

- Accepts solid furnace fuels and flammable fluid containers (`1,000 mB` per draw, returning empty containers); `1 tick` burn time = `1` heat.
- Mode priority: `Mix > Active > Passive > Idle`.

### 2. Solar Generator

| Tier | Energy Buffer | Max Transfer / Charge | Solar | Lunar | Reflection | Nether | Thunder | Radiation |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Primitive | `96,000 FE` | `600 FE/t` | `30 FE/t` | `0` | `0` | `0` | `0` | `0` |
| Enhanced | `192,000 FE` | `1,200 FE/t` | `120 FE/t` | `0` | `0` | `0` | `0` | `0` |
| Ascendant | `480,000 FE` | `2,400 FE/t` | `240 FE/t` | `120 FE/t` | `0` | `0` | `120 FE/t` | `0` |
| Superior | `1,920,000 FE` | `9,600 FE/t` | `960 FE/t` | `240 FE/t` | `80 FE/t` | `80 FE/t` | `360 FE/t` | `1,440 FE/t` |

- `Radiation` is Superior-only: triggers automatically at `Y >= 315` in Overworld or `Y >= 250` in other dimensions.

### 3. Geomagnetic Generator

| Tier | Energy Buffer | Max Transfer / Charge | Overworld | Nether | End |
| :--- | ---: | ---: | ---: | ---: | ---: |
| Primitive | `96,000 FE` | `600 FE/t` | `2 FE/t` | `3 FE/t` | `6 FE/t` |
| Enhanced | `192,000 FE` | `1,200 FE/t` | `6 FE/t` | `16 FE/t` | `32 FE/t` |
| Ascendant | `480,000 FE` | `2,400 FE/t` | `32 FE/t` | `56 FE/t` | `112 FE/t` |
| Superior | `1,920,000 FE` | `9,600 FE/t` | `112 FE/t` | `320 FE/t` | `640 FE/t` |

- Placement requirements: Overworld `Y < -59` directly above bedrock; Nether/other dimensions `Y < 6` directly above bedrock; End `Y < 6` directly above void/air.

### 4. Resonance Thermonuclear Reactor (Standard `5×5×5` & Advanced `5~13³` Cavity)

| Tier | Interior Cavity | Outer Shell | Max Fuel Columns | Energy Buffer / Max Port Output | Coolant Cap |
| :--- | :---: | :---: | :---: | ---: | ---: |
| **Standard** | `3×3×3` | `5×5×5` | `9` cols | `64,000,000 FE` / `10,000,000 FE/t` | `64,000 mB` |
| **Advanced** | `5~13 × 5~13 × 5~13` | `7~15 × 7~15 × 7~15` | `169` cols | `2,000,000,000 FE` / `2,000,000,000 FE/t` | `512,000 mB` |

- **3-Tier Resonance Fuel Rods** (per-rod baseline): **Coraconic** `12,000 FE/t` (`24,000t`, heat `12.0`) · **Aviraconic** `35,000 FE/t` (`36,000t`, heat `20.0`) · **Emberaconic** `80,000 FE/t` (`48,000t`, heat `32.0`).
- **Structure & Thermodynamics**: 4-neighbor adjacency grants `+25%` power / `+35%` heat per adjacent column; interior moderators boost power (Coraconic/Aviraconic/Emberaconic blocks `1.6× / 2.1× / 2.8×`, Water/Dragon's Breath `1.35×`, Heavy Water `1.75×`); Advanced reactors also apply height power scaling `innerH / 3`, volume resonance `1.00×–1.50×`, burn duration `+5%` per height block above 3, and sublinear heat scaling `(innerH / 3)^0.85`; optimal window `600–1200 K` (`1.0×` efficiency) with `1800 K` auto-SCRAM (`<800 K` reset).
- **Active Coolants**: Water `1.00×` power / `1.8` heat per `mB`; Dragon's Breath `1.15×` power / `2.4` heat per `mB`; Mekanism Heavy Water `1.35×` power / `2.7` heat per `mB`.

---

## 5. Storage Units

### 1. Energy Storage Units

| Tier | Energy Buffer | Face Input / Output | Item Charge / Discharge |
| :--- | ---: | ---: | ---: |
| Primitive | `32,000,000 FE` | `4,000,000 FE/t` | `4,000,000 FE/t` |
| Enhanced | `320,000,000 FE` | `16,000,000 FE/t` | `16,000,000 FE/t` |
| Ascendant | `3,200,000,000 FE` | `64,000,000 FE/t` | `64,000,000 FE/t` |
| Superior | `32,000,000,000 FE` | `256,000,000 FE/t` | `256,000,000 FE/t` |
| Creative (Empty) | `0 FE` (cap `2,147,483,647`) | Infinite sink / `0` | Default all `Input` |
| Creative (Full) | `2,147,483,647 FE` | `0` / Infinite source | Default all `Output` |

### 2. Fluid Storage Units

| Tier | Fluid Capacity | Face Transfer Cap | Container Fill / Drain Cap |
| :--- | ---: | ---: | ---: |
| Primitive | `25,600 mB` | `512 mB/t` | `512 mB/t` |
| Enhanced | `512,000 mB` | `1,024 mB/t` | `1,024 mB/t` |
| Ascendant | `1,024,000 mB` | `20,480 mB/t` | `20,480 mB/t` |
| Superior | `20,480,000 mB` | `40,960 mB/t` | `40,960 mB/t` |
| Creative (Empty / Full) | `0` or `2,147,483,647 mB` | Infinite void / Infinite supply | Level never mutates |

### 3. Item Storage Units

| Tier | Capacity | UI Layout |
| :--- | ---: | :--- |
| Primitive | `81` slots | 9 rows × 9 cols |
| Enhanced | `162` slots | 9 rows × 18 cols |
| Ascendant | `243` slots | 9 rows × 27 cols |
| Superior | `486` slots | 2 pages × 9 rows × 27 cols (paginated) |

### 4. Cabinet Item Storage Units (Single-Item Deep Storage)

| Tier | Base Capacity | Max w/ 8 Capacity Upgrades (×16) | Notes |
| :--- | ---: | ---: | :--- |
| Primitive | `4,096` | `65,536` | 6-way facing, full `10×10` front screen, drawer interactions, 6-face item I/O |
| Enhanced | `16,384` | `262,144` | Preserves contents, upgrades, and face config on Instrument Assembling upgrade |
| Ascendant | `65,536` | `1,048,576` | Same as above |
| Superior | `262,144` | `4,194,304` | Same as above |
| Creative | `∞` (`Integer.MAX_VALUE`) | No upgrades | Voids all external/front input when empty; GUI input slot marks item for infinite supply |

- All storage units retain contents, slots, and relative-face configurations when broken or middle-click picked.

---

## 6. Wireless Transfer Network (48 Nodes)

Covers **3 types (Energy / Fluid / Item) × 4 roles (Terminal / Relay / Wireless Emitter / Remote Forwarder) × 4 tiers**:

| Tier | Max Links | Energy Rate / Terminal Buffer | Fluid Rate / Terminal Buffer | Item Rate (Token Bucket) / Slots |
| :--- | :---: | ---: | ---: | ---: |
| Primitive | `4` | `32,000 FE/t` / `128,000 FE` | `500 mB/t` / `4,000 mB` | `16 items/s` / `8 slots` |
| Enhanced | `8` | `128,000 FE/t` / `720,000 FE` | `4,000 mB/t` / `16,000 mB` | `64 items/s` / `48 slots` |
| Ascendant | `16` | `2,048,000 FE/t` / `16,000,000 FE` | `16,000 mB/t` / `64,000 mB` | `144 items/s` / `96 slots` |
| Superior | `32` | `16,384,000 FE/t` / `96,000,000 FE` | `80,000 mB/t` / `256,000 mB` | `512 items/s` / `128 slots` |

- Only **Terminals** carry internal buffers/slots; up to **6 independent Terminals** of any type/tier can occupy the same block space with isolated per-face capabilities and wireless links.
- Wireless link ranges: Terminal `16m`, Emitter target faces `32m`, Relay/Forwarder `48m`; **any Relay links to any same-type transfer node within `48m`** regardless of the peer node's range cap.
- Item terminals run smooth 1-tick token-bucket scheduling (`4 / 16 / 36 / 128` items per 5-tick base budget).

---

## 7. Multiblock Mining

### 1. Active Miner vs. Chunk Destroyer

| Property | Active Miner | Chunk Destroyer |
| :--- | ---: | ---: |
| Structure | Multiblock assembly | `3×2×3` single-entity multiblock |
| Base Energy Buffer / Max Input | `2,000,000 FE` / `50,000 FE/t` | `16,000,000 FE` / `500,000 FE/t` |
| Base Mining Speed | `20 ticks / block` | `32 blocks / tick` (cap `768 blocks/t`) |
| Base Energy per Block | `1,000 FE / block` | `2,000 FE / block` |
| Silk Touch Energy Mult | `×4` | `×4` |
| Replace / Solidify Extra Energy | `+200 FE / block` | `+200 FE / block` |
| Scanner Throughput | `512` checks/t (queue `4,096`) | `2,048` checks/t (queue `8,192`) |
| Bounds | Radius `1–32` (default `16`), custom Y (`-64..64`) | Full-height chunks `-X/+X/-Z/+Z` around core chunk |
| Filtering / Voiding | Whitelist/Blacklist (max 32 rules) | No filtering; skips BlockEntities; optional Void Output |
| Inventory Slots | 27 output + 3 replace + 1 discharge | 27 output + 3 replace + 1 discharge |
| Supported Upgrades | Backfill, Solidification, Boundary, Dewatering + 4 generic | Solidification, Boundary, Dewatering (plus Backfill slot) + 4 generic |

### 2. Void Ore Extractor (4 Core Tiers)

| Tier | Structure Size (W×H×D) | Module Slots | Port Slots | Base Buffer | Max Input | Base Power | Base → Min Period |
| :--- | :---: | :---: | :---: | ---: | ---: | ---: | :---: |
| Primitive | `3×4×3` | `4` | `2` | `1,600,000 FE` | `32,000 FE/t` | `4,000 FE/t` | `100t → 20t` |
| Enhanced | `5×5×5` | `8` | `4` | `8,000,000 FE` | `128,000 FE/t` | `20,000 FE/t` | `60t → 10t` |
| Ascendant | `7×6×7` | `16` | `6` | `64,000,000 FE` | `1,024,000 FE/t` | `120,000 FE/t` | `30t → 5t` |
| Superior | `9×7×9` | `24` | `8` | `512,000,000 FE` | `8,192,000 FE/t` | `640,000 FE/t` | `15t → 2t` |

- Output buffer: base `27` slots + `9` per buffer module (max `24` modules = `243` slots); auto-eject every `10 ticks`.
- Filtered-out rolls refund **`30%`** of cycle energy.

---

## 8. Equipment Upgrade Suite & Enchantment

### 1. System Installer & Core Kits

- **System Installer**: `640,000 FE` base buffer, `10,000 FE/t` max input; supports Speed, Energy Storage, and Energy Consumption plugins (max 8 each).

| Core Tier | Module Slots | Install Duration | Total Install Energy | Install Rate |
| :--- | :---: | ---: | ---: | ---: |
| **Coraconic Suite** (`coraconic`) | `4` | `60 ticks` | `12,000 FE` | `200 FE/t` |
| **Aviraconic Suite** (`aviraconic`) | `8` | `100 ticks` | `50,000 FE` | `500 FE/t` |
| **Emberaconic Suite** (`emberaconic`) | `12` | `160 ticks` | `160,000 FE` | `1,000 FE/t` |

### 2. All 14 Augment Module Families

| Module Family | Target Gear | Max / Slot | Min Core (Mk.I / II / III) | Exact Scaling / Behavior |
| :--- | :--- | :---: | :---: | :--- |
| **Damage Boost** | Weapons / Tools | `16` | Coraconic / Aviraconic / Emberaconic | `+2 / +3 / +5` attack damage each (max `+32 / +48 / +80`) |
| **Damage Multiplier** | Weapons / Tools | `4` | Coraconic / Aviraconic / Emberaconic | Mk.I `1.19–2.0x`; Mk.II `1.41–4.0x`; Mk.III `1.68–8.0x` |
| **Attack Speed Boost** | Weapons / Tools | `16` | Coraconic / Aviraconic / Emberaconic | `+2 / +3 / +5` attack speed boost per module |
| **Mining Speed** | Weapons / Tools | `8` | Coraconic / Aviraconic / Emberaconic | Mk.I `1.09–2.0x`; Mk.II `1.19–4.0x`; Mk.III `1.30–8.0x` |
| **Uniform Mining** | Weapons / Tools | `8` | Emberaconic (Single `#BA76F9`) | 1–8 modules: `1.20 / 0.98 / 0.81 / 0.66 / 0.54 / 0.45 / 0.37 / 0.30s` (overrides Mining Speed) |
| **Fortune & Looting** | Weapons / Tools | `3 / 7 / 8` | Coraconic / Aviraconic / Emberaconic | Mk.I `1–3`; Mk.II `1,2,3,4,5,7,9`; Mk.III `1,2,3,4,6,9,13,18` |
| **Silk Touch** | Weapons / Tools | `1` (`Single`) | Coraconic (Single `#00AE29`) | Native Silk Touch; coexists with Fortune & Looting and takes priority when both are active |
| **Anti-Adaptation** | Weapons / Tools | `1` (`Single`) | Emberaconic (Single `#BA76F9`) | `100%` intended damage floor backfill (respects true invulnerability, with `DATA_HEALTH_ID` fallback & player-attributed kill) |
| **Reach Extension** | Weapons / Tools | `4` | Coraconic / Aviraconic / Emberaconic | `+0.5 / +0.75 / +1.5` block & entity reach each (max `+2 / +3 / +6`) |
| **Knockback Resistance** | Leggings only | `8` | Coraconic / Aviraconic / Emberaconic | Exponential: Mk.I `6%–60%`; Mk.II `8%–80%`; Mk.III `10%–100%` |
| **Damage Reflection** | Armor | `8` | Coraconic / Aviraconic / Emberaconic | Exponential: Mk.I `4%–40%`; Mk.II `6%–60%`; Mk.III `10%–100%` |
| **Effect Filter** | Armor | `1` (`Single`) | Coraconic / Aviraconic / Emberaconic | Mk.I clears all effects; Mk.II clears non-ambient effects; Mk.III clears harmful effects only |
| **Energy Efficiency (Durability)** | All gear | `8` | Coraconic / Aviraconic / Emberaconic | Remaining wear chance: Mk.I `81.8%→20%`; Mk.II `61.3%→2%`; Mk.III `46.0%→0.2%` (also reduces electric drain) |
| **Health Boost** | Armor | `10` | Coraconic / Aviraconic / Emberaconic | `+0.5 / +1.0 / +2.0 HP` each (max `+5 / +10 / +20 HP`) |

### 3. Curse of Decay (`coraconic:decayed`)

| Level | Trigger Chance | Extra Durability Loss | Tags & Sources |
| :---: | :---: | :---: | :--- |
| I | `20%` | `+1×` | `#minecraft:curse`; incompatible with Unbreaking & Mending |
| II | `30%` | `+1×` | Obtainable from loot chests, villager trades, and fishing |
| III | `50%` | `+2×` | Max-level book listed in vanilla Tools/Combat & Coraconic Tech tabs |

---

## 9. Tools & Configurance Handle

### Tool Material Tiers (`ModToolTiers`)

| Material | Durability | Mining Speed | Attack Damage Bonus | Enchantability | Repair Ingredient |
| :--- | ---: | ---: | ---: | ---: | :--- |
| Tin | `132` | `2.4` | `+0.5` | `32` | `#c:ingots/tin` |
| Lead | `320` | `2.4` | `+1.5` | `7` | `#c:ingots/lead` |
| Coraconic Basic | `48` | `1.8` | `-0.5` | `24` | `#c:elements/coraconic` |
| Aviraconic Basic | `96` | `3.0` | `+0.5` | `256` | `#c:elements/aviraconic` |

- Each tier includes Sword, Pickaxe, Axe, Shovel, and Hoe.

### Configurance Handle

| Property | Value / Behavior |
| :--- | :--- |
| Max Stack / Durability | `1` / Unbreakable |
| Modes | Rotate, Wrench, Configure (`Shift + Scroll` to cycle) |
| Rotate Mode | Right-click clockwise; `Shift + Right-click` counter-clockwise |
| Wrench Mode | Right-click normal interaction; `Shift + Right-click` dismantles machine blocks |
| Configure Mode | Right-click inspects face I/O; `Shift + Right-click` cycles face mode |

---

## 10. Relative-Face I/O Configuration

All face settings are relative to the block's horizontal facing (**Up, Down, Left, Right, Front, Back**, with Left/Right from the viewer facing the machine's front):

| Mode | Behavior |
| :--- | :--- |
| **Input** | Accepts incoming transfer (or actively pulls) |
| **Output** | Allows outgoing transfer (or actively pushes) |
| **Input/Output** | Bidirectional transfer |
| **Disabled** | Blocks all external transfer |

- **Defaults**: Energy/Fluid Storage Units default to all `Input/Output`; Generators default to all `Output`; Processing Machines & Converters default to energy `Input` (`Input ↔ Disabled`); Fluid Extraction Pump restricts top face to fluid output and four horizontal sides to energy input.
- Internal processing consumption and internal item charging/discharging do not count against external per-face transfer limits.
