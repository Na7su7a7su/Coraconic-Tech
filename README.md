<p align="center">
  <img src="src/main/resources/logo.png" width="160" alt="Coraconic Tech Logo" />
</p>

<h1 align="center">Coraconic Tech / 核龙科技</h1>

<p align="center">
  <strong>A modern multi-tier tech mod for Minecraft 1.21.1 (NeoForge)</strong><br />
  Multi-Line Processing · Cross-Dimension Wireless Transfer · Multiblock Mining · Modular Equipment Suites · Zero-Dependency Mod Compat
</p>

<p align="center">
  <a href="https://www.minecraft.net/"><img src="https://img.shields.io/badge/Minecraft-1.21.1-52A535?style=flat-square" alt="Minecraft 1.21.1" /></a>
  <a href="https://neoforged.net/"><img src="https://img.shields.io/badge/NeoForge-21.1.268%2B-E06C2F?style=flat-square" alt="NeoForge 21.1.268+" /></a>
  <img src="https://img.shields.io/badge/Java-21-007396?style=flat-square" alt="Java 21" />
  <img src="https://img.shields.io/badge/Version-0.1.6b-2E7FA6?style=flat-square" alt="Version 0.1.6b" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-4C8BF5?style=flat-square" alt="MIT License" /></a>
</p>

<p align="center">
  <strong>English</strong> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="CHANGELOG.md">Changelog</a> ·
  <a href="VALUE_LIST.md">Stats Reference</a>
</p>

---

> [!WARNING]
> **Early Development Notice**: Coraconic Tech is under active development (version `0.1.6b`, latest tag `0.1.6b_A_270102_a`). Registry IDs, recipes, and balance numbers may still change, and **backwards compatibility with older saves is not guaranteed**.

## Table of Contents

- [Latest Highlights](#latest-highlights)
- [Progression & Architecture Overview](#progression--architecture-overview)
- [Core Systems](#core-systems)
  - [1. Materials & Utility Tools](#1-materials--utility-tools)
  - [2. Four-Tier Scaling & Upgrade Plugins](#2-four-tier-scaling--upgrade-plugins)
  - [3. Processing Machines, Utility Devices & Generators](#3-processing-machines-utility-devices--generators)
  - [4. Storage Units](#4-storage-units)
  - [5. Wireless Transfer Network](#5-wireless-transfer-network)
  - [6. Multiblock Mining](#6-multiblock-mining)
  - [7. Equipment Upgrade Suite & Enchantment](#7-equipment-upgrade-suite--enchantment)
- [Mod Compatibility & Localizations](#mod-compatibility--localizations)
- [Controls & Quick Reference](#controls--quick-reference)
- [Development, Building & Testing](#development-building--testing)
- [Repository Layout & Docs](#repository-layout--docs)
- [License](#license)

---

## Latest Highlights

**`0.1.6b`** (latest commit `0.1.6b_A_270102_a`, 2027-01-02):

- **Beyond Computation Circuit, Beyond Energy Center Chip & 6 Astraconic Mk.IV Suite Modules**:
  - Added fire-resistant 5th-tier **Beyond Computation Circuit** (`coraconic:beyond_computation_circuit`, `#c:circuits/beyond` → `#c:circuits`, `32×32` sprite) and **Beyond Energy Center Chip** (`coraconic:energy_center_chip_beyond`, `16×16` sprite) with Astraconic lime (`#A8F532`) tier coloring and Circuit Etching recipes; upgraded Astraconic Suite Kit and Mk.IV modules to use `#c:circuits/beyond`.
  - Added 6 fire-resistant Astraconic-tier **Mk.IV Suite Modules** (all installable in **Emberaconic and Astraconic Suite Kits**): **Damage Boost Mk.IV** (`+7`/module, max 16), **Damage Multiplier Mk.IV** (exponential up to `12×`, max 4), **Fortune & Looting Mk.IV** (max 12, levels `1, 3, 5, 6, 8, 11, 15, 18, 21, 25, 30, 32`), **Reach Extension Mk.IV** (`+2` blocks/module, max 4), **Energy Efficiency / Durability Mk.IV** (exponential wear reduction down to `0.01%`, max 8), and **Health Boost Mk.IV** (`+4` max health/module, max 10); synced all 7 languages to **977 keys**.
- **Suite Kit Redesign, Animated Glow & Unified Dual-Accent Module Palette**:
  - Redesigned all 4 **Upgrade Suite Kits** as symmetric industrial modular dock bases progressing across 4 / 6 / 8 / 12 slot arrays with 8-frame interpolated `.png.mcmeta` glow animations.
  - Restored tier secondary accent colors across all lower-tier suite kits, 36 numbered modules, and 3 standalone modules (Coraconic gold-yellow `#FCF044`, Aviraconic sky-blue `#4EB6DF`, Emberaconic flame-orange `#EF9047`) matching Astraconic's lime + cyan-blue dual-tone standard.
- **Create Mod Compatibility**:
  - Added `CreateCompatRecipesProvider` (`mod_loaded: create`) with tag-based Brass alloying (`1× #c:ingots/copper + 1× #c:ingots/zinc → 2× create:brass_ingot`, `3200 FE / 40t`) and common `#c:ingots/zinc` / `#c:ingots/brass` tag constants.

**`0.1.6b`** (`0.1.6b_A_261231_a`, 2026-12-31):

- **Astraconic Upgrade Suite, Astraconic Core & Armor Trim**:
  - Added the 4th-tier **Astraconic Suite Kit** (`coraconic:astraconic_suite_kit`, 12 slots, `640k FE / 200t` install, Instrument Assembling recipe): amplifies **7 numeric suite modules** (Damage Boost, Damage Multiplier, Attack Speed Boost, Mining Speed, Reach Extension, Damage Reflection, and Health Boost) to **`4×`** with live amplified readouts in tooltips and the configuration screen.
  - Added fire-resistant **Astraconic Core** (`coraconic:astraconic_core`, 3×3 symmetric crafting recipe yielding 2 cores) and upgraded all **5 metal cores** (`Common-Metal`, `Coraconic`, `Aviraconic`, `Emberaconic`, `Astraconic`) to 8-frame interpolated animated glow/wave textures.
  - Added **Astraconic Metal Material** (`coraconic:astraconic`) as the 6th custom vanilla Smithing Armor Trim material (`astraconic_metal_ingot`, `#05E1FF → #A8F532` 8×1 palette, full armor & item icon atlas support).
- **Sweeping Boost Suite Modules (Mk.I–III)**:
  - Added 3-tier **Sweeping Boost Modules** (`sweeping_boost_module_{1,2,3}`, Weapons & Tools, max 8 per slot, exponential curves scaling to **`80% / 90% / 100%`** sweeping damage ratio) that also grant `ItemAbilities.SWORD_SWEEP` to non-sweeping weapons and tools (axes, pickaxes, maces, modded weapons) when enabled; aligned all 7 languages to **968 keys**.

**`0.1.6a`** (`0.1.6a_C_261230_b`, 2026-12-30):

- **Singularity Fusion Reactor VFX & Meltdown Overhaul**:
  - Upgraded all 4 outer containment rings to continuous multi-axis 3D gyroscopic rotation, enlarged the central singularity sphere (`1.38–2.00` running radius) with proportionally scaled rings, pulsing phase beams, pedestal cone, and emergency dome, and extended outward-radiating micro-lightning reach (`4.6–7.2+` blocks) with expanded render culling bounds.
  - Increased meltdown detonation power (`64`-block shockwave, `15`-block core vaporization sphere, 9-point concentric `36F / 22F / 18F` blast cluster) with random post-blast **Neutrino** fluid pools left across the crater floor, and updated the emergency shield GUI state text across all 7 languages (`EMERGENCY SHIELD ACTIVE` / `紧急护盾已启用`).

**`0.1.6a`** (`0.1.6a_B_261230_a`, 2026-12-30):

- **`11×11×11` High-Energy Neutrino Singularity Fusion Reactor & `ILongEnergyStorage`**:
  - Added the 82-block 3-axis octagonal **Neutrino Singularity Fusion Reactor** (`singularity_reactor_controller`, `magnetic_containment_ring`, `superconducting_fusion_coil`, `fusion_phase_injector`, `singularity_focal_pedestal`) and **Multiblock High-Flux Energy Port** (`multiblock_high_flux_energy_port`) backed by the new `ILongEnergyStorage` capability (`coraconic:long_energy`) to break the 32-bit `Integer.MAX_VALUE` transfer ceiling; all 52 ring positions across the equatorial and both vertical arches accept ports, with Installation Rod hologram preview & one-click assembly.
  - Features `100 GFE` internal buffer, `10 GFE` ignition pulse, `R ∈ [0.25, 4.00]` resonance tuning, mandatory active coolant thermal regulation (`Water < Dragon's Breath < Dusk < Mekanism Heavy Water`), energy-maintained magnetic shield stability, 3 right-side telemetry vertical bars (Temperature / Shield Stability / Energy Buffer), and server config `coraconic.allowFusionMeltdown` (default `true`: irreversible 2-minute emergency shield evacuation leading to a 48-block shockwave; `false`: 60s safe emergency quench).
  - Features a textured UV-scrolling 3D renderer with straight pulsing phase injector beams, dual-layer radial pedestal cone, central boiling plasma singularity rendered cleanly above all beams, 4 nested counter-rotating containment rings, hexagonal force field / crimson emergency dome, and slow outward-radiating micro-lightning arcs (high-frequency during emergency shield).
- **Fourth-Tier Astraconic Material Set & Complete Recipe Tree**:
  - Added fire-resistant **Astraconic Element**, **Astraconic Ingot**, **Astraconic Diamond-Structured Crystal**, **Astraconic Metal Block**, and **Astraconic Nugget** with lime (`#A8F532`) tier name coloring, lime + cyan-blue (`#05E1FF`) pixel textures, full `c:*` tags, and Element Transmutation / Resonance Crystallizing / Alloying / 9↔1 crafting recipes.
  - Completed Instrument Assembling recipes for all 5 high-tier functional cores (`effect_amplification_core`, `spatial_scaling_core`, `phase_synchronization_core`, `mass_energy_compensation_core`, `central_computation_core`) and all 6 fusion reactor blocks; synced all 7 languages to **958 keys**.

**`0.1.6a`** (`0.1.6a_A_261229_d`, 2026-12-29):

- **Four-Tier Solid Liquefier**: Added `solid_liquefier_{primitive,enhanced,ascendant,superior}` (`1 / 3 / 5 / 7` parallel threads, `100B / 200B / 400B / 800B` per-line fluid tanks, item input + fluid container output per line, active fluid face output, JEI category, vertical multi-line GUI, full upgrade tree & Machine Installer Kit support) with recipes for Ice/Packed Ice/Blue Ice `→` Water, Obsidian `→` Lava, Dragon's Breath Crystal `→` Dragon's Breath, Plume of Dusk `→` Dusk, Neutrino Aerogel `→` Neutrino, and High-Energy Neutrino Cluster `→` High-Energy Neutrino Fuel.
- **Dusk Fluid, Dusk Bottle & 4-Level Fluid Cauldrons**: Added twilight-azure **Dusk** fluid (`#c:dusk`, 8-block spread, 2× water speed, Glowing to all living entities, `1` magic damage/s to Undead, Regeneration I to non-undead) with bidirectional `1× Plume of Dusk ↔ 250 mB Dusk` recipes (upgraded Plume of Dusk to Rare), drinkable **Dusk Bottle** (`250 mB` fluid item), and 4-level translucent **Dusk / Dragon's Breath Cauldrons** (`250 mB`/level, lossless bucket ↔ 4 bottles).
- **Neutrino Capturer & Endgame Neutrino Fuel Chain**:
  - Added **Neutrino Capturer** (`coraconic:neutrino_capturer`, Superior-tier name color `0xE05C4F`, `8M FE` buffer / `160k FE/t` input / `64B` tank): detects adjacent `Radiation`-mode Superior Solar Generators across the 5 non-bottom faces, consuming a fixed **`8,000 FE/t`** while scaling pale-green **Neutrino** output linearly by source count (`N × 2 mB/t`, `2–10 mB/t`, `×N` efficiency).
  - Added animated **High-Energy Matter Cluster** (3-tier Alloying from depleted fuel rods + catalysts + elements), translucent breathing **Neutrino Aerogel** (`250 mB Neutrino ↔ 1× Aerogel`), bright Minecraft lime **High-Energy Neutrino Cluster** (Element Transmutation: `2× Matter Cluster + 4× Aerogel → 5× Cluster`), and bright lime **High-Energy Neutrino Fuel** (`1× Cluster ↔ 200 mB Fuel`, light level 12).
- **Multiblock Culling & Polish**: Moved Active Miner / Chunk Destroyer textures into `textures/block/multiblock/`, eliminated all internal contact-face overlaps and Z-fighting via 2D boolean face culling + outer `cullface` + exact per-part `VoxelShape`s, removed the obsolete depleted fuel rod metal-dust tooltip, and aligned all 7 languages to **914 keys**.

**`0.1.5c`** (`0.1.5c_C_261229_c`, 2026-12-29):

- **Four-Tier Extraction Separator, Quartz Dust & Enriched Ore Multiplication Chain**:
  - Added the 4-tier **Extraction Separator** (`1 / 3 / 5 / 7` parallel threads, 1 input + 1 output per thread, shared energy buffer & discharge slot, JEI recipe category, full crafting & Instrument Assembling upgrade tree, Machine Installer Kit support, and strictly symmetric family-matched front textures with the signature light-blue band).
  - Added **Quartz Dust** (`coraconic:quartz_dust`, `c:dusts/quartz` / `c:dusts`) crushed from Nether Quartz / Quartz Block variants, and updated Silicon smelting/blasting to process `c:dusts/quartz` instead of raw quartz.
  - Added **Enriched Gold / Iron / Copper / Tin / Lead / Silver Ores** (`c:enriched_ores/*` & `c:enriched_ores`, 5-cluster varied-size raw-ore/gold-ingot palettes) plus **Mekanism soft-compat Enriched Osmium & Uranium Ores** (conditionally registered only when `mekanism` is loaded, backed by optional tags and `mod_loaded` recipes): `1× Ore → 3× Enriched Ore` and `1× Raw Ore → 2× Enriched Ore` in Extraction Separator, crushing `1:1` into metal dust; also added 12 mineral/crystal extraction recipes (Redstone ×12, Diamond ×3, Emerald ×3, Lapis ×12, Nether Quartz ×12, Quartz Block ×4, Glowstone ×4, Prismarine ×4, Coal ×12, Amethyst Block ×4, Nether Gold Ore → Gold Nuggets ×16 with conflict-free `DifferenceIngredient` guard, Dusk Ore → Plume of Dusk ×2).
- **Vertical Multi-Line Machine GUIs & Dynamic Square Icon Side Buttons**:
  - Refactored all multi-line processing GUIs (generic 6 families + Alloying + Fluid Crystallizer `3/5/7`-line tiers) into **vertical thread columns** (inputs `[+vertical fluid tank]` → downward progress arrow → output), auto-widening 7-line screens to `200px` with centered player inventory and compact `196–246px` heights.
  - Replaced hardcoded side-button offsets with **dynamic boundary-aware stacking** (tracks main GUI `leftPos`/`topPos`/`imageWidth` and flips/clamps automatically) and crisp `18×18` **square pixel-art icon buttons** (3×3 cube-net I/O icon, gold-pin upgrade chip icon, 1-to-3 dashed auto-balance icon); aligned all 7 languages to **886 keys**.

**`0.1.5b`** (`0.1.5b_A_261228_b`, 2026-12-28):

- **Enhanced / Ascendant / Superior Machine Installer Kits (In-Place Upgrade)**: Added three tier installer kits (`12×14` pale-ivory industrial PCB cartridge sprites with gold edge-connector fingers and orthogonal fine traces, in the Tools creative tab). `Shift + Right-Click` any of the **7 four-tier processing machines** to upgrade it in-place to the next tier while preserving facing, energy, remapped multi-line output/discharge slots, active recipe progress, fluid tanks, upgrades, auto-balance, and relative face I/O configs with zero item drops.
- **Complete Processing Machine Upgrade Tree & Depleted Fuel Crushing Rebalance**: Filled all **20 missing** Instrument Assembling upgrade recipes across the 7 processing machine families (Enhanced `Steel Casing ×1`, Ascendant `Diamond ×4`, Superior `Netherite Ingot ×2`) plus the 3 installer kit recipes (slot-1 `#minecraft:planks` placeholder); updated depleted fuel rod crushing outputs to **Redstone ×8** (Coraconic), **Dragon's Breath Crystal ×8** (Aviraconic), and **Plume of Dusk ×8** (Emberaconic).
- **Texture Overhauls & Full Localization Parity**: Redrew **Coraconic / Aviraconic / Emberaconic Metal Blocks** (cold-forged brushed plate + centrally symmetric edge-connecting star bridges), **Lead / Tin / Silver Ores & Deepslate Variants** (6 textures on vanilla 1.21.1 stone/deepslate with soft top-lip rock crevices and distinct mineral silhouettes), and **Configurance Handle** (strict 45° symmetric open-jaw industrial wrench matching Installation Rod & Transfer Linker); synced all 7 languages to **870 keys**.

**`0.1.5a`** (`0.1.5a_A_261227-28_a`, 2026-12-28):

- **Resonance Thermonuclear Reactors (Standard `5×5×5` + Advanced `5~13³` Interior) & 3-Tier Fuel Rods**:
  - Added Standard `5×5×5` (`3×3×3` interior, up to `9` fuel columns, `64M FE` buffer / `10M FE/t` output / `64B` coolant) and Advanced dynamic-cavity (`5~13 × 5~13 × 5~13` interior / `7~15` outer shell, off-center front-wall controller allowed, up to `169` fuel columns, `2 GFE` buffer / `2 GFE/t` output / `512B` coolant) Resonance Thermonuclear Reactors. Advanced reactors scale power by column height (`innerH / 3`) and cavity resonance volume (`1.00×–1.50×`), while using the Installation Rod on an Advanced controller shows full build/interface requirements and enables the hologram preview without auto-placing blocks.
  - Added **Coraconic** (`12,000 FE/t`, `24,000t`), **Aviraconic** (`35,000 FE/t`, `36,000t`), and **Emberaconic** (`80,000 FE/t`, `48,000t`) Resonance Fuel Rods with per-column depleted rods and crushing recycling recipes, 4-neighbor rod adjacency bonuses, metal/fluid interior moderators, `600–1200 K` optimal thermal efficiency, `1800 K` auto-SCRAM safety shutdown, and active coolant support (Water, Dragon's Breath, and Mekanism Heavy Water `+35%` power).
- **Multiblock Fluid Output Port & Chunk Destroyer Bottom Backfill**: Added the orange **Multiblock Fluid Output Port** (with mutual conversion recipes); Chunk Destroyer with a Backfill Upgrade (non-End dimensions) now fills excavated blocks and air across `[minBuildHeight, minBuildHeight + 4]` with Smooth Stone.
- **Revival Mint & Industrial Texture Standardization**: Added **Revival Mint** crystal food (Element Transmutation, 0.8s eat speed, 5s cooldown, Instant Health XII + 20s Regeneration V + 120s Absorption X / Fire Resistance / Resistance III); standardized flat `1px` `#29303B` borders and mixed steel shading across reactor, port, steel casing, and void frame textures.

**`0.1.4b`** (`0.1.4b_B_261226_e`, 2026-12-26):

- **Expanded Built-in Localizations (4 → 7 Languages, 100% Parity)**: Added full 805-key localizations for **Japanese** (`ja_jp`, using modern shinjitai kanji `核竜テック` & vanilla MC `ja_jp` terminology), **British English** (`en_gb`, standard UK `-our` / `-re` / `-ise` spelling plus typo fix for `Common-Metal Core` in both `en_us` and `en_gb`), and **Classical Chinese** (`lzh`, Song-dynasty technical prose aligned with vanilla MC `lzh` conventions), and backfilled 125 missing wireless transfer keys in `zh_hk` so all 7 languages share exact 805-key parity.
- **Localized Max-Level Rainbow Tooltip Support**: Extended `SuiteTooltipEvents.applyMaxLevelRainbow` so max-level (`16級`, `8級`, etc.) and single-slot (`單槽`) augment labels in Classical Chinese tooltips render with the same animated rainbow color cycling as `Lv.16` and `Single`.

**`0.1.4a`** (`0.1.4a_A_261226_c`, 2026-12-26):

- **Cabinet Item Storage Units (4 Tiers + Creative) & Capacity Upgrade Plugin**: Added single-item deep-storage cabinets (`4,096 / 16,384 / 65,536 / 262,144` base capacity + Creative `∞`) with 6-directional placement (front faces player, including UP/DOWN), full `10×10` front screen item/count rendering, drawer-style front interactions, 6-face item I/O config, and upgrade-preserving assembly chains; added the exclusive **Capacity Upgrade Plugin** (max 8, multipliers `×2 / ×3 / ×4 / ×5 / ×8 / ×10 / ×12 / ×16` with safe anti-loss removal guard). Creative cabinets void all external items when empty and infinitely dispense any item marked via the GUI input slot.
- **5 Vanilla Armor Trim Materials**: Added **Coraconic Metal**, **Aviraconic Metal**, **Emberaconic Metal**, **Dragon's Breath Crystal**, and **Plume of Dusk** as smithing table armor trim materials with 8×1 palettes and zero-conflict item/held overlay rendering.
- **Transfer Relay 48m Unconditional Linking**: All Transfer Relays can now connect to any matching transfer node within 48 blocks regardless of the peer node's range limit (e.g., linking to 16m Terminals or 32m Emitters up to 48m away).
- **Official Mod Logo, Dragon's Breath Polish & QoL**: Installed the official square orange deconstructivist dragon logo; redrew the Dragon's Breath Bucket to match vanilla bucket geometry and dragon breath palette; players (non-creative/spectator) entering Dragon's Breath fluid take `6` magic damage every `10 ticks`; moved Installation Rod to the Tools creative tab.

See [CHANGELOG.md](CHANGELOG.md) for the complete release history.

---

## Progression & Architecture Overview

```mermaid
flowchart LR
    A["World Exploration & Ores<br/>Tin / Lead / Silver / Dusk Ores / Dusk Flower"] --> B["Early Industrial Processing<br/>Steel / Bronze / Silicon / Alloying / Crushing / Metallurgy"]
    B --> C["Power & World Utilities<br/>Heat · Solar · Geomagnetic Generators<br/>Fluid Pump · Time & Weather Converters"]
    B --> D["Circuits & Parallel Lines<br/>Wafers · 4-Tier Circuits · Etching · Assembling<br/>1 / 3 / 5 / 7 Parallel Lines + Auto-Balance"]
    D --> E["Dragon-Tier Materials<br/>Fluid Crystallizer · Dragon's Breath Crystal · Transmutation<br/>Coraconic → Aviraconic → Emberaconic"]
    E --> F["Wireless Transfer Network<br/>48 Nodes · 6-Face Shared Terminals · Cross-Dimension"]
    E --> G["Multiblock Mining<br/>Active Miner · Chunk Destroyer · Void Ore Extractor"]
    E --> H["Equipment Upgrade Suite<br/>System Installer · 4/8/12-Slot Cores · 14 Module Families"]
```

---

## Core Systems

### 1. Materials & Utility Tools

- **Base Metals & Alloys**: Tin, lead, silver, steel, bronze, rose gold, and amber gold across ores, raw metals/blocks, dusts, ingots, and storage blocks. Smelting or blasting quartz produces **Silicon**, feeding wafers and four tiers of Computation Circuits (Primitive / Advanced / Elite / Ultimate).
- **Dragon-Tier Progression**:
  - **Coraconic**: Mid-tier flagship alloy/crystal material produced through transmutation, alloying, and crystallization.
  - **Aviraconic**: High-tier material refined using **Dragon's Breath Crystals** from the Fluid Crystallizer.
  - **Emberaconic**: Endgame fire-resistant tier crafted with **Dusk Ores** and **Plumes of Dusk**.
- **Utility Tools**: Coraconic/Aviraconic basic tools, **Configurance Handle**, **Installation Rod** (one-click multiblock assembly), and **Transfer Linker** (wireless network pairing).
- **Creative Mode Tabs**: Five dedicated tabs — *Coraconic Tech*, *Machines*, *Storage Units*, *Tools*, and *Upgrade Suite*.

---

### 2. Four-Tier Scaling & Upgrade Plugins

Most processing machines, generators, storage units, and transfer nodes scale across four tiers:

| Tier | Parallel Lines | Role |
| :--- | :---: | :--- |
| **Primitive** | 1 | Entry-level industrial machinery |
| **Enhanced** | 3 | Mid-early expansion with higher buffer and concurrency |
| **Ascendant** | 5 | Dragon-tier high-speed industrial backbone |
| **Superior** | 7 | Endgame high-throughput processing and storage |

**Shared Machine Mechanics:**
- **Relative-Face I/O Config**: Six-side independent Input / Output / Disabled settings relative to machine facing for items, energy, and fluids.
- **Auto-Balance Toggle**: Multi-line machines include an optional Auto-Balance toggle (off by default) that distributes input items evenly down each vertical column.
- **Unified GUI & Quick Install**: Consistent 6-type color-coded functional slots and rounded energy capsules across GUIs; **Shift+left-click** installs compatible plugins directly from your inventory while the upgrade panel is open.

**Upgrade Plugins (10 Types):**

| Plugin | Max / Machine | Supported Targets | Effect |
| :--- | :---: | :--- | :--- |
| **Speed Upgrade** | 8 | Processing machines, System Installer, miners, pump | Reduces recipe duration or boosts cycle rate |
| **Energy Storage Upgrade** | 8 | Processing machines, System Installer, converters, miners | Expands internal FE buffer capacity |
| **Energy Consumption Upgrade** | 8 | Processing machines, System Installer, converters, miners | Lowers FE consumed per operation |
| **Batch Upgrade** | 8 | Multi-line processing machines | Processes multiple recipe batches per line simultaneously |
| **Backfill Upgrade** | 1 | Active Miner, Chunk Destroyer | Active Miner replaces mined ores with host stone; Chunk Destroyer backfills `[minBuildHeight, minBuildHeight + 4]` (incl. air, non-End) with Smooth Stone |
| **Solidification Upgrade** | 1 | Active Miner, Chunk Destroyer | Turns source water/lava into packed ice/obsidian and clears flowing fluids |
| **Boundary Upgrade** | 1 | Active Miner, Chunk Destroyer | Places instabreak, blast-resistant Range Boundary blocks on fluids 1m outside bounds; drains waterlogged blocks preserving data |
| **Dewatering Upgrade** | 1 | Active Miner, Chunk Destroyer | Silently clears water with anti-refill suppression, harvests kelp/seagrass, preserves waterlogged block data (overrides Solidification on water) |
| **Filter Upgrade (Mekanism Compat)** | 1 | Fluid Extraction Pump | Accepts `mekanism:upgrade_filter` directly to pump `mekanism:heavy_water` from water sources |
| **Capacity Upgrade** | 8 | Cabinet Item Storage Units | Cabinet-exclusive upgrade multiplying capacity `×2/×3/×4/×5/×8/×10/×12/×16` (safe anti-loss removal guard) |

---

### 3. Processing Machines, Utility Devices & Generators

#### Processing Machines (10 Families)

| Machine | Tiers | Purpose |
| :--- | :--- | :--- |
| **Alloying Furnace** | Primitive – Superior | Multi-input alloy smelting (steel, bronze, rose/amber gold, dragon metals, High-Energy Matter Clusters, Mekanism alloys) |
| **Resonance Crystallizing Machine** | Primitive – Superior | Crystal synthesis and multiplication (dragon crystals, AE2 Certus Quartz) |
| **Smelting Metallurgy Furnace** | Primitive – Superior | Electric parallel execution of all vanilla smelting recipes (no fuel required) |
| **Instrument Assembling Machine** | Primitive – Superior | High-energy 5-slot precision assembler for machines, plugins, multiblocks, and suite modules |
| **Circuit Etching Machine** | Primitive – Superior | Wafer and circuit etching (with AE2 processor and Mekanism circuit recipes) |
| **Crushing Machine** | Primitive – Superior | Ore, enriched ore, depleted fuel rod, and quartz pulverization |
| **Extraction Separator** | Primitive – Superior | Ore/raw-ore enrichment (`×3` / `×2`) and mineral/crystal extraction |
| **Fluid Crystallizing Machine** | Primitive – Superior | Solidifies fluids into items (water → ice, lava → obsidian, dragon's breath → crystal, dusk → plume, neutrino → aerogel, high-energy neutrino fuel → cluster, lithium → dust, brine → salt) |
| **Solid Liquefier** | Primitive – Superior | Liquefies solids into fluids (`100B–800B` tanks/line: ice/obsidian/dragon's breath crystal/plume of dusk/neutrino aerogel/high-energy neutrino cluster) |
| **Element Transmutation Machine** | Single High-Tier | Converts common matter and high FE into Coraconic/Aviraconic/Emberaconic elements, Plumes of Dusk, High-Energy Neutrino Clusters, Revival Mint, and rare vanilla items |

#### Utility Devices (4 Machines)

| Machine | Specifications & Behavior |
| :--- | :--- |
| **Fluid Extraction Pump** | `12×12×16` symmetrical model with automatic horizontal neighbor struts; extracts fluids from the `16×16×16` volume below (non-destructive on water), `96B` internal buffer with steady interval collection, top fluid output, 4-side energy input, and Mekanism Filter Upgrade compat for Heavy Water |
| **Neutrino Capturer** | Superior-tier single-block collector (`8M FE` buffer / `160k FE/t` input / `64B` tank); scans 5 non-bottom faces for `Radiation`-mode Superior Solar Generators, consuming a fixed `8,000 FE/t` to produce `N × 2 mB/t` (`2–10 mB/t`, `×N` efficiency) pale-green Neutrino fluid |
| **Time Converter** | `1,000,000 FE` base buffer (up to `10M FE` with storage upgrades); forward shifts time anywhere across `0–24000`, includes 5 presets (Day / Noon / Evening / Night / Midnight), Skip Day, sky-gradient timeline slider, edge-triggered redstone control, and Energy Storage/Consumption upgrades |
| **Weather Converter** | `1,000,000 FE` base buffer; switches Clear / Rain / Thunder using vanilla natural durations, with edge-triggered redstone control and Energy Storage/Consumption upgrades |

#### Generators (4 Families)

| Generator | Tiers | Generation Mode |
| :--- | :--- | :--- |
| **Heat Generator** | Primitive – Superior | Burns solid fuels and flammable fluid containers while also harvesting heat from adjacent lava (`Mix > Active > Passive > Idle`) |
| **Solar Generator** | Primitive – Superior | Generates FE from sunlight and sky visibility, with radiation-boosted output at higher tiers |
| **Geomagnetic Generator** | Primitive – Superior | Steady geomagnetic power generation |
| **Resonance Thermonuclear Reactor** | Standard (`5×5×5`) · Advanced (`5~13³` Cavity) | Multiblock fission-resonance reactor featuring 3 tiers of Dragon fuel rods, 4-way adjacency & interior moderator multipliers, active fluid cooling, `1800 K` auto-SCRAM protection, and dynamic height/volume scaling |

> For detailed per-tier buffers, transfer caps, and curve tables, refer to [VALUE_LIST.md](VALUE_LIST.md).

---

### 4. Storage Units

Four full storage families — **Item Storage Units**, **Cabinet Item Storage Units** (single-item deep storage with 6-way placement, full `10×10` front screen, drawer interactions, 6-face item I/O, exclusive Capacity Upgrades, and a Creative void/infinite-supply variant), **Energy Storage Units**, and **Fluid Storage Units** — across `Primitive → Enhanced → Ascendant → Superior`, plus Creative Energy, Fluid, and Cabinet units for creative builds and testing.

---

### 5. Wireless Transfer Network

A cable-free logistics and energy network spanning **3 types (Energy / Fluid / Item) × 4 roles (Terminal / Relay / Wireless Emitter / Remote Forwarder) × 4 tiers = 48 nodes**:

- **Up to 6 Terminals in One Block**: Mix any types and tiers on up to 6 faces of a single block space — each face maintains isolated capabilities, buffer, mode, GUI, wireless links, and independent hit-tested interaction, pick-block, and breaking.
- **Glowing Laser Beams & Cross-Dimension Forwarding**: Pair nodes with the **Transfer Linker**; directional additive laser cylinders visualize live links, and Remote Forwarders bridge dimensions seamlessly.

| Tier | Max Links | Energy Rate / Terminal Buffer | Fluid Rate / Terminal Buffer | Item Rate / Terminal Slots |
| :--- | :---: | :---: | :---: | :---: |
| **Primitive** | 4 | `32,000 FE/t` / `128k FE` | `500 mB/t` / `4 B` | `16 items/s` / `8 slots` |
| **Enhanced** | 8 | `128,000 FE/t` / `720k FE` | `4,000 mB/t` / `16 B` | `64 items/s` / `48 slots` |
| **Ascendant** | 16 | `2,048,000 FE/t` / `16M FE` | `16,000 mB/t` / `64 B` | `144 items/s` / `96 slots` |
| **Superior** | 32 | `16,384,000 FE/t` / `96M FE` | `80,000 mB/t` / `256 B` | `512 items/s` / `128 slots` |

---

### 6. Multiblock Mining

Supported by shared multiblock input/output ports, blank port fillers, in-world **hologram blueprints**, and one-click **Installation Rod** assembly:

| Multiblock | Focus | Highlights |
| :--- | :--- | :--- |
| **Active Miner** | Filtered Quarry | Configurable 3D bounds and block filters; supports Backfill, Solidification, Boundary, Dewatering, and generic plugins; force-loads active chunks and skips empty chunk sections |
| **Chunk Destroyer** | Full-Chunk Clearing | `3×2×3` single-entity multiblock adjusting `-X / +X / -Z / +Z` full-height chunk bounds around itself; `32 blocks/t` base speed (`768 blocks/t` cap), strictly skips BlockEntities, includes Void Output toggle, 3D chunk-grid wireframe preview, and full miner upgrade compatibility (incl. bottom Smooth Stone backfill) |
| **Void Ore Extractor** | Void Mining | Minimalist arch structure generating vanilla and modded ores (including Mekanism ores) by dimension-weighted pools viewable in JEI |

---

### 7. Equipment Upgrade Suite & Enchantment

#### Suite Cores & Installer
- **System Installer**: Installs suite cores and modules onto weapons, tools, and all four armor slots; supports Speed, Energy Storage, and Energy Consumption plugins.
- **Three Core Tiers**: **Coraconic (4 slots)**, **Aviraconic (8 slots)**, and **Emberaconic (12 slots)** — upgrading preserves installed modules.
- **Upgrade Suite Configuration Screen (default `N`)**: Toggle individual modules or all modules on equipped suite gear on the fly, and customize item display name colors (solid color, unified cycling rainbow, or per-character wave rainbow).

#### 14 Equipment Module Families

| Module Family | Variants | Max / Slot | Target Gear | Core Effect |
| :--- | :---: | :---: | :--- | :--- |
| **Damage Boost** | Mk.I–III | Multi-stack | Weapons / Tools | Flat attack damage increase (compatible with dynamic-attribute modded weapons) |
| **Damage Multiplier** | Mk.I–III | Multi-stack | Weapons / Tools | Multiplicative attack damage scaling |
| **Attack Speed Boost** | Mk.I–III | Multi-stack | Weapons / Tools | Increases attack speed and shortens swing cooldown |
| **Mining Speed** | Mk.I–III | Multi-stack | Tools / Weapons | Boosts block breaking speed |
| **Uniform Mining** | Single (`#BA76F9`) | 8 | Tools / Weapons | Overrides Mining Speed when enabled; exponentially unifies break time of all mineable-tagged blocks to `1.2s–0.3s` |
| **Fortune & Looting** | Mk.I–III | Multi-stack | Weapons / Tools | Grants both Fortune and Looting bonuses |
| **Silk Touch** | Single (`#00AE29`) | 1 (`Single`) | Weapons / Tools | Native Silk Touch without enchantment conflict; coexists with Fortune & Looting and takes priority when both are on |
| **Anti-Adaptation** | Single (`#BA76F9`) | 1 (`Single`) | Weapons / Tools | Counters modded per-hit damage caps and mob adaptation via post-hit floor backfill while respecting true invulnerability and normal player kill drops |
| **Reach Extension** | Mk.I–III | 4 | Weapons / Tools | Extends both block and entity interaction range |
| **Knockback Resistance** | Mk.I–III | 8 | Leggings only | Exponential knockback resistance up to `-60% / -80% / -100%` |
| **Damage Reflection** | Mk.I–III | Multi-stack | Armor | Reflects incoming damage (works even with hit-canceling armor like MekaSuit) |
| **Effect Filter** | Mk.I–III | 1 (`Single`) | Armor | Automatically purges harmful status effects |
| **Energy Efficiency (Durability)** | Mk.I–III | 8 | All gear | Reduces durability wear and electric item energy drain |
| **Health Boost** | Mk.I–III | 10 | Armor | Increases wearer's maximum health |

#### Enchantment
- **Curse of Decay (`coraconic:decayed`)**: Max **Level 3**, tagged `#minecraft:curse`, mutually exclusive with Unbreaking and Mending. Each durability use has a `20% / 30% / 50%` chance to inflict `+1× / +1× / +2×` extra durability damage. Obtainable via loot chests, villager trades, and fishing; max-level enchanted books appear in vanilla Tools/Combat and Coraconic Tech creative tabs.

---

## Mod Compatibility & Localizations

All optional integrations use runtime `mod_loaded` conditions and registry lookups — **no hard mod dependencies required**:

| Mod | Integration |
| :--- | :--- |
| **JEI** | 9 custom categories: Alloying, Resonance Crystallizing, Instrument Assembling, Element Transmutation, Fluid Crystallizing, Circuit Etching, Crushing, Smelting Metallurgy, and Void Mining Pools |
| **Mekanism** | Infused/Reinforced/Atomic alloys in Alloying Furnace; 4-tier Control Circuits in Circuit Etching Machine; `100mB Lithium → Lithium Dust` and `15mB Brine → Salt` in Fluid Crystallizer; `mekanism:upgrade_filter` inside Fluid Extraction Pump outputs `mekanism:heavy_water`; modded ore detection in Void Ore Extractor |
| **Applied Energistics 2** | Direct Logic/Calculation/Engineering Processor etching in Circuit Etching Machine; Certus Quartz crystal & block multiplication in Resonance Crystallizer |
| **Draconic Evolution** | Marks Wyvern, Draconic, and Chaotic Chestpieces as accepting all four armor-slot module categories when `draconicevolution` is loaded |

**Included Languages (7):** `en_us` (English - US), `en_gb` (English - UK), `zh_cn` (Simplified Chinese), `zh_tw` (Traditional Chinese - TW), `zh_hk` (Traditional Chinese - HK), `lzh` (Classical Chinese - Song style), `ja_jp` (Japanese).

---

## Controls & Quick Reference

| Action / Key | Behavior |
| :--- | :--- |
| `N` (rebindable) | Open the **Upgrade Suite Configuration** screen for equipped gear |
| `Shift + Left-Click` (upgrade panel open) | Directly install compatible upgrade plugins from inventory into the machine |
| `Shift + Right-Click` processing machine with **Machine Installer Kit** | Upgrade any of the 7 processing machines in-place to the next tier preserving all internal data & configs |
| Right-click multiblock core with **Installation Rod** | Auto-assemble multiblock structure from inventory materials (Advanced Reactor controller shows build/interface requirements & hologram only) |
| Right-click nodes with **Transfer Linker** | Pair or unpair wireless transfer links |
| Aim at a multi-face Transfer Terminal face | Open GUI, link, middle-click pick, or break that specific face independently |

---

## Development, Building & Testing

### Requirements

- **JDK**: Java 21 (LTS recommended)
- **Minecraft / NeoForge**: `1.21.1` / `21.1.268+` (ModDevGradle `2.0.148`)
- **Build System**: Included Gradle Wrapper (`./gradlew` / `.\gradlew.bat`)

### Common Gradle Tasks

| Command | Purpose |
| :--- | :--- |
| `.\gradlew.bat compileJava` | Compile sources for fast syntax/type checks |
| `.\gradlew.bat runClient` | Launch dev client (includes JEI via `localRuntime`) |
| `.\gradlew.bat runClientAuth` | Launch authenticated dev client via Microsoft OAuth |
| `.\gradlew.bat runClientDebug` | Launch dev client with JDWP open on port `5005` |
| `.\gradlew.bat runServer` | Launch headless dev server |
| `.\gradlew.bat runData --no-daemon` | Regenerate all data-driven assets under `src/generated/resources` |
| `.\gradlew.bat runGameTestServer --no-daemon` | Run the full automated GameTest suite (**102** tests) |
| `.\gradlew.bat build` | Assemble release JAR into `build/libs/` |

> [!TIP]
> After modifying data providers, run `runData` and `runGameTestServer` in **separate invocations** so `:processResources` always packages the freshly generated files.

---

## Repository Layout & Docs

```text
coraconic-mc1.21.1-nf/
├── src/main/java/aestastel/coraconic/
│   ├── client/          # Renderers, screens, GUI widgets, JEI plugin, keybindings
│   ├── common/          # Blocks, items, BEs, menus, networking, recipes, machines, transfer, mining, suite, enchantments, compat, datagen
│   └── gametest/        # Automated GameTest regression suite (102 tests)
├── src/main/resources/  # Hand-authored textures, models, 7 language files, metadata
├── src/generated/       # Datagen outputs (recipes, tags, loot tables, blockstates, models)
├── plan/                # Subsystem design documents
├── CHANGELOG.md         # Full release history (EN)
├── CHANGELOG.zh-CN.md   # Full release history (简体中文)
├── VALUE_LIST.md        # Detailed numerical reference (EN)
├── VALUE_LIST.zh-CN.md  # Detailed numerical reference (简体中文)
├── README.md            # English Documentation (this file)
└── README.zh-CN.md      # 简体中文文档
```

---

## License

Released under the [MIT License](LICENSE) · Copyright (c) 2026 Aestastel
