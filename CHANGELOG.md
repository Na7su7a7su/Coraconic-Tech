# Changelog

This document records the release history of **Coraconic Tech** from its earliest prototypes. Versions follow `a.b.cd` (development version) paired with `a.b.cd_E_yymmdd_f` (Git release tags).

[English Documentation (README.md)](README.md) · [简体中文更新日志 (CHANGELOG.zh-CN.md)](CHANGELOG.zh-CN.md) · [简体中文文档 (README.zh-CN.md)](README.zh-CN.md)

---

## `0.1.x` Series — Utility Machines, Multiblock Mining & System Consolidation

### `0.1.6b` — `0.1.6b_A_270102_a` (2027-01-02)
- **Beyond Computation Circuit & Beyond Energy Center Chip**:
  - Added fire-resistant **Beyond Computation Circuit** (`coraconic:beyond_computation_circuit`, `#c:circuits/beyond` → `#c:circuits`, `32×32` sprite) and **Beyond Energy Center Chip** (`coraconic:energy_center_chip_beyond`, `16×16` sprite), added `"beyond" -> 0xA8F532` in `TierNameColoring`, added Circuit Etching recipes, and updated `astraconic_suite_kit` plus Mk.IV modules to use `#c:circuits/beyond`.
- **Six Astraconic-Tier Mk.IV Suite Modules (Installable in Emberaconic+ Kits)**:
  - Added fire-resistant `damage_boost_module_4` (`+7`/module, max 16), `damage_multiplier_module_4` (exponential `12^(n/4)` up to `12×`, max 4), `fortune_looting_module_4` (max 12, `{1, 3, 5, 6, 8, 11, 15, 18, 21, 25, 30, 32}`), `reach_extension_module_4` (`+2` blocks/module, max 4), `durability_module_4` (exponential wear chance down to `0.01%`, max 8), and `health_boost_module_4` (`+4` max health/module, max 10), complete with Instrument Assembling recipes, armor/weapon tags, and `#A8F532` display coloring.
- **Suite Kit Redesign & Dual-Accent Module Textures**:
  - Redesigned all 4 **Suite Kits** into symmetric industrial modular dock bases (4 / 6 / 8 / 12 slot progressions) with 8-frame interpolated `.png.mcmeta` glow animations.
  - Restored tier secondary accent colors across the 3 lower-tier suite kits, all 36 lower-tier numbered modules, and 3 standalone modules (Coraconic `#FCF044`, Aviraconic `#4EB6DF`, Emberaconic `#EF9047`) aligned with Astraconic's `#A8F532` + `#05E1FF` standard.
- **Create Mod Compatibility**:
  - Added `CreateCompatRecipesProvider` (`mod_loaded: "create"`) and `#c:ingots/zinc` / `#c:ingots/brass` tag constants with tag-based Brass alloying (`1× #c:ingots/copper + 1× #c:ingots/zinc → 2× create:brass_ingot`, `3200 FE / 40t`).
- **Localization**: Synced all 7 language files to **977/977 keys**.

### `0.1.6b` — `0.1.6b_A_261231_a` (2026-12-31)
- **Sweeping Boost Suite Modules (Mk.I / Mk.II / Mk.III)**:
  - Added `sweeping_boost_module_{1,2,3}` (Weapons & Tools, max 8 per slot, conflict group `sweeping_boost`, Mk.III fire-resistant) with exponential curves reaching **`80%` (`8..80%`) / `90%` (`9..90%`) / `100%` (`10..100%`)** via `Attributes.SWEEPING_DAMAGE_RATIO`.
  - Added `PlayerSweepingMixin` granting `ItemAbilities.SWORD_SWEEP` during `Player#attack` to any weapon or tool with an enabled Sweeping Boost module (enabling sweeping attacks on axes, pickaxes, maces, and modded weapons), plus 3 Instrument Assembling recipes.
- **Astraconic Core & Animated Textures for All 5 Metal Cores**:
  - Added fire-resistant **Astraconic Core** (`coraconic:astraconic_core`, `#A8F532` name coloring, 3×3 symmetric crafting recipe `CGO / G#G / OGC` yielding 2 cores from Astraconic Ingots, Astraconic Diamond-Structured Crystals, Neutrino Aerogel, and a Nether Star).
  - Upgraded all 5 metal cores (`commonmetal_core`, `coraconic_core`, `aviraconic_core`, `emberaconic_core`, `astraconic_core`) to 8-frame (`16×128`) interpolated animated glow/wave textures with `.png.mcmeta`.
- **Astraconic Upgrade Suite Kit (12 Slots, 4× Numeric Module Amplification)**:
  - Added `SuiteMaterialTier.ASTRACONIC` (`12` slots, `640,000 FE / 200t` install, `#A8F532` title) and fire-resistant **Astraconic Suite Kit** (`coraconic:astraconic_suite_kit`, Instrument Assembling recipe).
  - Amplifies 7 numeric suite modules (**Damage Boost**, **Damage Multiplier**, **Attack Speed Boost**, **Mining Speed**, **Reach Extension**, **Damage Reflection**, and **Health Boost**) to **`4×`** in both actual gameplay effects and live tooltip / `SuiteConfigScreen` readouts (capped/boolean modules and Fortune & Looting remain unchanged).
- **Astraconic Armor Trim Material**:
  - Added **Astraconic Metal Material** (`coraconic:astraconic`) using `astraconic_metal_ingot` (`#minecraft:trim_materials`), an `8×1` `#05E1FF → #A8F532 → #164224` color palette, and `armor_trims` / `blocks` atlas permutations.
- **Localization & Version**: Synced all 7 language files to **968/968 keys** and bumped version to `0.1.6b`.

### `0.1.6a` — `0.1.6a_C_261230_b` (2026-12-30)
- **Singularity Fusion Reactor VFX Polish**:
  - Upgraded all 4 outer containment rings from fixed-plane spins to continuous multi-axis 3D gyroscopic rotation.
  - Enlarged the central singularity sphere across all states (`0.85` idle, `1.22` igniting, `1.38–2.00` running, `1.78` unstable, `2.05` meltdown) and proportionally scaled the 4 rotating rings, pulsing phase beams, pedestal radial cone, and emergency shield dome (`4.15` radius).
  - Extended outward-radiating micro-lightning reach (`≥4.60` running, `≥5.80` unstable, `≥7.20` emergency shield) with 8-segment jagged arcs and expanded render bounding box (`inflate(11.0D)`).
- **Enhanced Meltdown Detonation & Neutrino Residue**:
  - Expanded meltdown shockwave radius (`48 → 64` blocks) and peak damage (`200 → 400`), added a `15`-block spherical core vaporization pass (preserving unbreakable blocks) ahead of a 9-point concentric `36F / 22F / 18F` explosion cluster, and scattered random **Neutrino** fluid source blocks across the blasted crater floor.
- **Localization**: Updated the emergency shield GUI status string (`gui.coraconic.singularity_reactor.state.meltdown_evacuation`) across all 7 languages (`EMERGENCY SHIELD ACTIVE` / `紧急护盾已启用`).

### `0.1.6a` — `0.1.6a_B_261230_a` (2026-12-30)
- **Long-Energy Infrastructure & Server Config**:
  - Added `ILongEnergyStorage` (`coraconic:long_energy` block capability) and **Multiblock High-Flux Energy Port** (`coraconic:multiblock_high_flux_energy_port`, bidirectional, supporting both `long` direct transfer and clamped standard `IEnergyStorage` compatibility).
  - Added `coraconic-server.toml` (`CoraconicServerConfig`) with `coraconic.allowFusionMeltdown` (default `true`) and `coraconic.fusionOutputMultiplier` (default `1.0`).
- **`11×11×11` High-Energy Neutrino Singularity Fusion Reactor**:
  - Added `singularity_reactor_controller` (Superior tier name color `0xE05C4F`), `magnetic_containment_ring`, `superconducting_fusion_coil`, `fusion_phase_injector`, and `singularity_focal_pedestal` forming an 82-block 3-axis octagonal containment cage where all 52 ring positions across the equatorial and both vertical arches accept ports, with Installation Rod hologram preview and one-click placement.
  - Implemented `100 GFE` internal buffer, `10 GFE` ignition pulse, `R ∈ [0.25, 4.00]` resonance tuning, `64B` fuel (`#c:high_energy_neutrino_fuel`) & `64B` coolant tanks, optional catalyst slot (`high_energy_neutrino_cluster` boosting base power `200M → 600M FE/t`), mandatory active coolant thermal regulation (`Water < Dragon's Breath < Dusk < Mekanism Heavy Water`), energy-maintained magnetic shield stability, 3 right-side vertical telemetry bars (Temperature / Shield Stability / Energy Buffer), and irreversible 2-minute emergency shield meltdown evacuation (or 60s safe quench when `allowFusionMeltdown = false`).
  - Added textured UV-scrolling 3D renderer (`entityTranslucentEmissive`) featuring straight pulsing phase injector beams, dual-layer radial conical pedestal beam + rising rings, central boiling plasma singularity rendered cleanly above all beams, 4 counter-rotating gyroscopic containment rings, hexagonal force field / crimson emergency shield dome, and slow outward-radiating micro-lightning arcs (high-frequency during emergency shield).
- **Complete Fusion & Functional Core Recipe Tree**:
  - Added Instrument Assembling recipes for all 5 high-tier functional cores (`effect_amplification_core`, `spatial_scaling_core`, `phase_synchronization_core`, `mass_energy_compensation_core`, `central_computation_core`) and all 6 fusion reactor blocks.
- **Fourth-Tier Astraconic Material Suite**:
  - Added fire-resistant **Astraconic Element**, **Astraconic Ingot**, **Astraconic Diamond-Structured Crystal**, **Astraconic Metal Block**, and **Astraconic Nugget** with lime (`#A8F532`) tier name coloring, lime + cyan-blue (`#05E1FF`) textures, full `c:*` item/block/beacon/pickaxe tags, and complete recipes (Element Transmutation for Element, Resonance Crystallizing for Crystal, Alloying for Ingot, and 9↔1 crafting for Block/Ingot/Nugget).
- **Endgame Plan & Localization**:
  - Realigned `plan/endgame-system.md` (Draft v2.0) to the `0.1.6a` fuel chain, coolant order, meltdown default, and Astraconic `#A8F532` / `#05E1FF` palette; synced all 7 language files to **958/958 keys**.

### `0.1.6a` — `0.1.6a_A_261229_d` (2026-12-29)
- **Four-Tier Solid Liquefier**:
  - Added `solid_liquefier_{primitive,enhanced,ascendant,superior}` (`1 / 3 / 5 / 7` parallel lines, `100B / 200B / 400B / 800B` per-line fluid tanks, 1 item input + 1 fluid output container slot per line, `320k / 640k / 2.08M / 8M FE` energy buffer & `5k / 10k / 40k / 160k FE/t` max input) with `SolidLiquefyingRecipe`, active output-only fluid face pushing, vertical multi-line GUI, JEI category, full crafting & Instrument Assembling upgrade chain, Machine Installer Kit in-place upgrades, and symmetric family-matched front textures.
  - Added liquefaction recipes: Ice `→ 1B` Water (`10k FE / 60t`), Packed Ice `→ 9B` Water (`40k FE / 100t`), Blue Ice `→ 81B` Water (`160k FE / 160t`), Obsidian `→ 1B` Lava (`40k FE / 100t`), Dragon's Breath Crystal `→ 250 mB` Dragon's Breath (`20k FE / 80t`), Plume of Dusk `→ 250 mB` Dusk (`20k FE / 80t`), Neutrino Aerogel `→ 250 mB` Neutrino (`40k FE / 100t`), and High-Energy Neutrino Cluster `→ 200 mB` High-Energy Neutrino Fuel (`80k FE / 100t`).
- **Dusk Fluid, Dusk Bottle & 4-Level Fluid Cauldrons**:
  - Registered twilight-azure **Dusk** fluid (`coraconic:dusk`, `#c:dusk`, `dusk_bucket`, light level 7, 8-block spread, 2× water speed): applies Glowing to living entities inside, deals `1` magic damage/second to Undead without regeneration, and grants continuous Regeneration I to non-undead; added bidirectional `1× Plume of Dusk ↔ 250 mB Dusk` recipes and upgraded **Plume of Dusk** to `Rarity.RARE`.
  - Added drinkable **Dusk Bottle** (`coraconic:dusk_bottle`, `250 mB` item fluid capability, vanilla dragon-breath bottle silhouette in twilight azure; Regeneration V 30s, Glowing 60s, Night Vision 3m, Resistance II 30s; directly crystallizable into Plume of Dusk).
  - Added 4-level translucent **Dusk Cauldron** & **Dragon's Breath Cauldron** (`250 mB` per level, lossless `1 bucket ↔ 4 bottles` right-click interactions, comparator output `1..4`, contact fluid effects).
- **Neutrino Capturer & Endgame Neutrino Fuel Chain**:
  - Registered pale-green **Neutrino** fluid (`coraconic:neutrino`, `#c:neutrino`, `neutrino_bucket`, light level 7) and single-tier **Neutrino Capturer** (`coraconic:neutrino_capturer`, Superior-tier name color `0xE05C4F`, `8,000,000 FE` buffer, `160,000 FE/t` max input, `64B` tank, fluid container output & energy discharge slots, active fluid face output): scans the 5 non-bottom adjacent faces for `Radiation`-mode Superior Solar Generators, consuming a fixed **`8,000 FE/t`** while scaling output linearly by radiation source count (`N × 2 mB/t`, `2–10 mB/t`, `×N` efficiency).
  - Added **High-Energy Matter Cluster** (`coraconic:high_energy_matter_cluster`, Rare, fire-resistant, 3-element dwell-cycling animated orb) produced in Alloying Furnace from `2× Depleted Fuel Rod + 1× Catalyst + 3× Element` (`1×` Coraconic / `3×` Aviraconic / `9×` Emberaconic).
  - Added **Neutrino Aerogel** (`coraconic:neutrino_aerogel`, Epic, fire-resistant, translucent pale-green breathing animated orb; bidirectional `250 mB Neutrino ↔ 1× Aerogel` at `40k FE / 100t`).
  - Added **High-Energy Neutrino Cluster** (`coraconic:high_energy_neutrino_cluster`, Epic, fire-resistant, bright Minecraft lime multi-core animated cluster; Element Transmutation `2× High-Energy Matter Cluster + 4× Neutrino Aerogel → 5× Cluster`, `2,560,000 FE / 140t`) and bright lime **High-Energy Neutrino Fuel** (`coraconic:high_energy_neutrino_fuel`, `#c:high_energy_neutrino_fuel`, bucket, light level 12; bidirectional `1× Cluster ↔ 200 mB Fuel` at `80k FE / 100t`).
- **Single-Entity Multiblock Culling & Polish**:
  - Reorganized Active Miner & Chunk Destroyer textures under `textures/block/multiblock/{active_miner,chunk_destroyer}/`.
  - Eliminated internal contact-face rendering and Z-fighting across all 36 Active Miner / Chunk Destroyer models via global 2D boolean face subtraction, outer `cullface` tagging, and exact per-part `VoxelShape` occlusion.
  - Removed the obsolete metal-dust recovery tooltip from depleted resonance fuel rods.
- **Localization**: Synced all 7 language files to **914/914 keys**.

### `0.1.5c` — `0.1.5c_C_261229_c` (2026-12-29)
- **Repository Cleanup**: Removed the unused NeoForge MDK `TEMPLATE_LICENSE.txt` file.

### `0.1.5c` — `0.1.5c_B_261229_b` (2026-12-29)
- **English-Default Documentation Layout**: Switched root `README.md`, `CHANGELOG.md`, and `VALUE_LIST.md` to English by default, extracted Simplified Chinese docs into `README.zh-CN.md`, `CHANGELOG.zh-CN.md`, and `VALUE_LIST.zh-CN.md`, removed legacy `*_EN.md` files, and updated all bidirectional cross-links.

### `0.1.5c` — `0.1.5c_A_261229_a` (2026-12-29)
- **Four-Tier Extraction Separator & Recipe System**:
  - Added `extraction_separator_{primitive,enhanced,ascendant,superior}` (`1 / 3 / 5 / 7` parallel threads, 1 input + 1 output per thread, shared `160k / 320k / 1.04M / 4M FE` energy buffer & discharge slot) with `ExtractionSeparationRecipe`, JEI category, full crafting & Instrument Assembling upgrade tree, Machine Installer Kit in-place upgrade support, and strictly symmetric family-matched front textures preserving the signature light-blue center band.
- **Quartz Dust & Silicon Smelting Rework**:
  - Added **Quartz Dust** (`coraconic:quartz_dust`) tagged with `c:dusts/quartz` and `c:dusts`; Crushing Machine processes `1× c:gems/quartz → 1× Quartz Dust` and `1× Quartz Block variants → 4× Quartz Dust`; Silicon smelting/blasting now accepts `c:dusts/quartz` exclusively (removing direct raw quartz smelting).
- **Enriched Ore Multiplication & Conditional Mekanism Compat**:
  - Added **Enriched Gold / Iron / Copper / Tin / Lead / Silver Ores** (`coraconic:enriched_*_ore`, 5-cluster varied-size textures recolored from raw ores / gold ingot) tagged under `c:enriched_ores/*` & `c:enriched_ores`, with Extraction Separator (`1× Ore → 3× Enriched`, `1× Raw → 2× Enriched`) and Crushing (`1× Enriched → 1× Metal Dust`) chains.
  - Added **Mekanism soft-compat**: conditionally registers **Enriched Osmium Ore** (`enriched_osmium_ore`) and **Enriched Uranium Ore** (`enriched_uranium_ore`) via a dedicated `MEKANISM_ITEMS` DeferredRegister only when `mekanism` is loaded, paired with optional tags, always-generated item models, and `mod_loaded` extraction/crushing recipes.
  - Added 12 mineral/crystal extraction recipes: Redstone Ore `→ 12× Redstone`, Diamond Ore `→ 3× Diamond`, Emerald Ore `→ 3× Emerald`, Lapis Ore `→ 12× Lapis`, Nether Quartz Ore `→ 12× Quartz`, Quartz Blocks `→ 4× Quartz`, Glowstone `→ 4× Glowstone Dust`, Prismarine `→ 4× Prismarine Shard`, Coal Ore `→ 12× Coal`, Amethyst Block `→ 4× Amethyst Shard`, Nether Gold Ore `→ 16× Gold Nugget` (with `DifferenceIngredient` excluding Nether Gold Ore from Enriched Gold Ore), and Dusk Ore `→ 2× Plume of Dusk`.
- **Vertical Multi-Line GUIs & Dynamic Square Icon Side Buttons**:
  - Introduced shared `VerticalMultiLineLayout` and `VanillaGuiWidgets.drawDownProgressArrow`, converting all multi-line processing machines (`MultiLineProcessingMachine`, `AlloyingMachineAscendant`, and `FluidCrystallizingMachine` `3/5/7`-line tiers with vertical fluid tanks) to **vertical thread columns** that auto-widen 7-line GUIs to `200px` with centered player inventories and compact `196–246px` heights.
  - Refactored `EnergyConfigurableScreen`, `EnergyFaceConfigPanel`, and `MachineUpgradePanel` side buttons to track main GUI bounds dynamically (flipping/clamping automatically, zero gaps) and upgraded them to `18×18` **square pixel-art icon buttons** (3×3 cube-net I/O icon, gold-pin upgrade chip icon, 1-to-3 dashed auto-balance icon).
- **Localization**: Synced all 7 language files to **886/886 keys**.

### `0.1.5b` — `0.1.5b_A_261228_b` (2026-12-28)
- **Enhanced / Ascendant / Superior Machine Installer Kits (In-Place Machine Upgrades)**:
  - Added `enhanced_machine_installer_kit`, `ascendant_machine_installer_kit`, and `superior_machine_installer_kit` (`MachineInstallerKitItem`, placed in the Tools creative tab).
  - `Shift + Right-Click` any of the **7 four-tier processing machines** (Alloying, Resonance Crystallizing, Smelting Metallurgy, Instrument Assembling, Fluid Crystallizing, Circuit Etching, Crushing) to upgrade it in-place while preserving facing, energy, fluid tanks, installed upgrades, auto-balance, and relative face I/O configs, automatically remapping multi-line output/discharge slots and single-line recipe progress without dropping items.
  - Added 3 Instrument Assembling recipes (`#minecraft:planks ×1` placeholder in slot 1), `12×14` pale-ivory hardware PCB cartridge sprites (keyed chamfer, side notches, bottom gold edge fingers, orthogonal symmetric `1px` traces), and synced all 7 localizations to 870/870 keys.
- **Processing Machine Upgrade Tree & Depleted Fuel Crushing Update**:
  - Added all **20 missing** Instrument Assembling upgrade recipes across the 7 processing machine families (Enhanced `Steel Casing ×1`, Ascendant `Diamond ×4`, Superior `Netherite Ingot ×2`, all with data inheritance).
  - Updated depleted resonance fuel rod crushing outputs to **Redstone ×8** (Coraconic), **Dragon's Breath Crystal ×8** (Aviraconic), and **Plume of Dusk ×8** (Emberaconic).
- **Block & Tool Texture Overhauls**:
  - Redrew **Coraconic / Aviraconic / Emberaconic Metal Blocks** (cold-forged brushed plate with centrally symmetric, edge-connecting corner star bridges in dual-tone metal palettes).
  - Redrew **Lead / Tin / Silver Ores & Deepslate Variants** (6 textures on vanilla 1.21.1 stone/deepslate with identical per-metal masks, distinct organic mineral silhouettes, and refined 3-step top-edge rock crevices).
  - Redrew **Configurance Handle** (`configurance_handle.png`) as a strict 45°-symmetric open-jaw industrial precision wrench aligned with Installation Rod and Transfer Linker.

### `0.1.5a` — `0.1.5a_A_261227-28_a` (2026-12-28)
- **Resonance Thermonuclear Reactors (Standard `5×5×5` + Advanced `5~13³` Dynamic Cavity)**:
  - Added the Standard **Resonance Reactor Controller** (`5×5×5` outer / `3×3×3` interior, up to `9` fuel columns, `64,000,000 FE` buffer, `10,000,000 FE/t` output, `64,000 mB` coolant) and the **Advanced Resonance Reactor Controller** (`5~13 × 5~13 × 5~13` arbitrary interior / `7~15` outer shell, off-center front-wall controller allowed, up to `169` fuel columns, `2,000,000,000 FE` buffer, `2,000,000,000 FE/t` output, `512,000 mB` coolant).
  - Advanced reactors scale power by fuel column height (`innerH / 3`), heat sublinearly (`(innerH / 3)^0.85`), cavity resonance volume (`1.00×–1.50×`), and +5% burn duration per height block above 3 while scaling thermal capacity and active cooling throughput; using the **Installation Rod** on an Advanced controller displays full build/interface requirements in chat and enables the 3D hologram preview without auto-placing blocks.
  - Implemented event-driven structure validation, granular control-rod insertion (`0%–100%`), 4-neighbor fuel adjacency (`+25%` power / `+35%` heat), interior metal/fluid moderators, `600–1200 K` optimal thermal efficiency, `1800 K` auto-SCRAM safety shutdown (`<800 K` reset), and active cooling with Water, Dragon's Breath, or Mekanism Heavy Water (`+35%` power, `2.7/mB` cooling).
- **3-Tier Resonance Fuel Rods & Multiblock Fluid Output Port**:
  - Added **Coraconic** (`12,000 FE/t` / `24,000t` / heat `12.0`), **Aviraconic** (`35,000 FE/t` / `36,000t` / heat `20.0`), and **Emberaconic** (`80,000 FE/t` / `48,000t` / heat `32.0`) Resonance Fuel Rods alongside per-column depleted rod recovery and crushing recipes, with auxiliary-color dual-ring sprites for Aviraconic and Emberaconic rods.
  - Added **Multiblock Fluid Output Port** (`coraconic:multiblock_fluid_output_port`, orange slot border) with bidirectional conversion recipes from Fluid Input Port and multiblock host forwarding.
- **Revival Mint Food & Chunk Destroyer Bottom Backfill Rework**:
  - Added **Revival Mint** (`coraconic:revival_mint`) crafted via Element Transmutation (Plume of Dusk + Golden Apple): `0.8s` fast eat speed (matching Dried Kelp), always edible, `5s` cooldown, granting **Instant Health XII**, **20s Regeneration V**, and **120s Absorption X / Fire Resistance / Resistance III**.
  - Reworked Chunk Destroyer **Backfill Upgrade**: in non-End dimensions, excavated targets and air across `[minBuildHeight, minBuildHeight + 4]` are backfilled with Smooth Stone while disabling generic ore backfill.
- **Industrial Texture Standardization**:
  - Codified flat `1px` `#29303B` border, horizontal steel shading, and orthogonal louver rules in `AGENTS.md` (§5) plus nearest-neighbor large preview rules (§6), and redrew reactor shell/glass/control-rod blocks, all 6 multiblock ports, steel casing, and 4 void extractor frames.

### `0.1.4b` — `0.1.4b_B_261226_e` (2026-12-26)
- **Traditional Chinese (Hong Kong) Parity**: Backfilled 125 missing wireless transfer network keys in `zh_hk.json`, bringing all 7 built-in language files (`en_us`, `en_gb`, `zh_cn`, `zh_tw`, `zh_hk`, `ja_jp`, `lzh`) to exact 805/805 key, order, and placeholder parity.

### `0.1.4b` — `0.1.4b_A_261226_d` (2026-12-26)
- **Expanded Built-in Localizations (7 Languages Total)**:
  - Added **Japanese (`ja_jp`)**: Full 805-key localization using modern shinjitai kanji (`核竜テック`, `核竜金属 / 騰竜金属 / 燼竜金属`, `初期 / 強化 / 躍昇 / 卓越`) aligned with Minecraft 1.21.1 official `ja_jp` terminology and GUI button widths.
  - Added **British English (`en_gb`)**: Adapted 25 entries to standard UK spelling (`Armour`, `colour`, `Centre`, `Crystallising`, `Crystalliser`, `Stabiliser`, `Synchronisation`, `randomised`) and fixed the `Common-Metal Core` typo in both `en_us.json` and `en_gb.json`.
  - Added **Classical Chinese (`lzh`)**: Traditional Chinese Song-dynasty technical prose aligned with official Minecraft `lzh` vocabulary (`鍫`, `冑`, `鎧`, `行囊`, `烽火臺`, `湧靈核`, `創世`, `戲者`, `〇〇質`, etc.).
- **Localized Max-Level Rainbow Tooltip Support**: Updated `SuiteTooltipEvents.applyMaxLevelRainbow` to recognize `%d級` (e.g., `16級` / `8級`) and single-slot `單槽` tokens alongside `Lv.%d` and `Single` so Classical Chinese suite tooltips display animated rainbow colors on maxed modules.

### `0.1.4a` — `0.1.4a_A_261226_c` (2026-12-26)
- **Cabinet Item Storage Units (4 Tiers + Creative) & Exclusive Capacity Upgrade**:
  - Added single-item deep-storage cabinets (`4,096 / 16,384 / 65,536 / 262,144` base capacity) with full 6-directional placement (front faces player, including `UP`/`DOWN`), full-bleed `10×10` front screen rendering item/count/lock status, drawer-style front interactions, central `48×48` showcase GUI (blue input slot, gold output slot, Lock & Void Overflow toggles, 6-face relative item I/O with active push/pull), drop preservation, and data-preserving Instrument Assembling upgrades.
  - Added the cabinet-exclusive **Capacity Upgrade Plugin** (`coraconic:capacity_upgrade_plugin`, max 8, multipliers `×2 / ×3 / ×4 / ×5 / ×8 / ×10 / ×12 / ×16`, up to `4,194,304` on Superior) with safe anti-loss removal checks.
  - Added the **Creative Cabinet Item Storage Unit** (infinite capacity; voids all incoming items when empty without opening GUI; placing an item in the GUI input slot marks it for infinite supply, with instant client-synced Clear Mark).
- **5 Vanilla Armor Trim Materials**: Added **Coraconic Metal** (`#ECAA4D`), **Aviraconic Metal** (`#54D2CA`), **Emberaconic Metal** (`#E05C4F`), **Dragon's Breath Crystal** (`#D44CF0`), and **Plume of Dusk** (`#0094FF`) smithing trim materials with zero-conflict held/inventory overlay rendering.
- **Transfer Relay 48m Unconditional Linking**: All Transfer Relays can now link to any same-type transfer node within `48` blocks regardless of the peer node's range cap (e.g., 16m Terminals or 32m Emitters).
- **Official Mod Logo, Dragon's Breath & QoL**: Installed the official square orange deconstructivist dragon logo (`logo.png`); redrew Dragon's Breath Bucket to match vanilla bucket style and dragon breath palette; players (non-creative/spectator) entering Dragon's Breath fluid take `6` magic damage every `10 ticks`; moved Installation Rod to the Tools creative tab.

### `0.1.3a` — `0.1.3a_C_261226_c` (2026-12-26)
- **English Changelog & Bilingual Value List Update**: Added `CHANGELOG_EN.md` and `VALUE_LIST_EN.md`, and updated `VALUE_LIST.md` from `0.0.20c` to live `0.1.3a` constants (1/3/5/7 lines, all 8 processing machines, 3 utility devices, all 4 Heat Generator tiers, 48 transfer nodes, multiblock miners, all 14 suite augment curves, Curse of Decay, and `ModToolTiers`); linked all CN/EN docs bidirectionally.

### `0.1.3a` — `0.1.3a_B_261226_b` (2026-12-26)
- **Documentation Overhaul**: Split the single bilingual README into dedicated Chinese (`README.md`) and English (`README_EN.md`) docs with cross-links, extracted release history into standalone changelogs (`CHANGELOG.md` / `CHANGELOG_EN.md`), and added a Mermaid progression chart, structured system tables, mod compatibility matrices, and a developer Gradle/GameTest guide.

### `0.1.3a` — `0.1.3a_A_261225-26_a` (2026-12-26)
- **New Utility Machines**:
  - **Fluid Extraction Pump**: `12×12×16` symmetrical industrial model with automatic horizontal neighbor struts; pumps fluids from the `16×16×16` volume below (non-destructive on water), `96B` internal buffer with steady interval collection, blue-pipe GUI, top fluid output, and 4-side energy input.
  - **Mekanism Compatibility**: Fluid Extraction Pump accepts `mekanism:upgrade_filter` directly and outputs `mekanism:heavy_water` when pumping water sources.
  - **Time Converter**: `1,000,000 FE` base buffer, forward `0–24000` time shift, 5 presets (Day/Noon/Evening/Night/Midnight), Skip Day button, sky-gradient timeline slider, edge-triggered redstone control, and Energy Storage/Consumption upgrades.
  - **Weather Converter**: `1,000,000 FE` base buffer, Clear/Rain/Thunder switching with vanilla natural durations, edge-triggered redstone control, and Energy Storage/Consumption upgrades.
- **Wireless Transfer Overhaul**:
  - Enabled up to **6 independent Transfer Terminals** of mixed types and tiers inside a single block (dynamic baked model composition, per-face capability isolation, exact hit-tested interaction, and independent wireless links).
  - Replaced item terminal pulsing with smooth 1-tick token-bucket scheduling, fixed deep-slot / 16-stack / unstackable transfer truncation, and doubled item terminal throughput across all tiers to `16 / 64 / 144 / 512 items/s`.
- **GUI Standardization & Bug Fixes**:
  - Standardized 6 functional slot border colors and the Alloying Furnace `18×58` rounded energy capsule across all GUIs, redrew non-conforming GUI textures, and enabled **Shift+left-click** direct upgrade plugin installation when the plugin panel is open.
  - Fixed Superior Item Storage Unit and Transfer Terminal page-2 top rows failing to render due to client packet arrival ordering.
- **Recipes & Testing**:
  - Added 12 recipes covering 11 newly added items/blocks (Anti-Adaptation and Uniform Mining modules, Chunk Destroyer, upgrade plugins, Installation Rod, and quartz-to-silicon smelting/blasting).
  - Expanded automated GameTest coverage to **90 passing tests**.

### `0.1.2a` — `0.1.2a_A_261225_b` (2026-12-25)
- Added the **Curse of Decay (`Decayed`)** enchantment: max level 3, `20% / 30% / 50%` chance for `+1× / +1× / +2×` extra durability loss, `#minecraft:curse` tag, mutually exclusive with Unbreaking and Mending, obtainable via loot chests, villager trades, and fishing; max-level enchanted book added to vanilla Tools/Combat and Coraconic Tech creative tabs.
- Added **Boundary Upgrade** (pale-green striped fence-model Range Boundary block with instant break, no drops, and obsidian blast resistance; seals fluids 1m outside bounds while draining waterlogged blocks with data preserved; breakable by Chunk Destroyer inside its range) and **Dewatering Upgrade** (silently clears water while suppressing infinite-water refill via `CreateFluidSourceEvent`, harvests kelp/seagrass, preserves waterlogged block data, and overrides Solidification on water) for Active Miner and Chunk Destroyer.
- Added active chunk force-loading, empty-section fast scanning, and 1-tick / on-demand auto-ejection; raised Chunk Destroyer base speed to `32 blocks/t` with a `768 blocks/t` single-tick cap.

### `0.1.1a` — `0.1.1a_A_261225_a` (2026-12-25)
- Added **Chunk Destroyer** (`3×2×3` single-entity multiblock in dark-steel & hazard-orange industrial styling): adjusts `-X / +X / -Z / +Z` full-height chunk bounds centered on the machine, supports all Active Miner upgrades, strictly skips BlockEntities, and includes a Void Output toggle and 3D chunk-grid wireframe preview.
- Aligned reach attribute tooltip lines with a leading space; removed discharge-slot lightning characters and replaced close/help button text glyphs with pixel-art texture sprites.

### `0.1.0b` — `0.1.0b_A_261224_c` (2026-12-24)
- Added **Draconic Evolution** compatibility: when `draconicevolution` is loaded, Wyvern, Draconic, and Chaotic Chestpieces accept all four armor-slot module categories with unified armor slot-group resolution.

### `0.1.0a` — `0.1.0a_A_261224_b` (2026-12-24)
- Migrated NeoForge development environment to `21.1.268`.
- Added **Uniform Mining Module** (`#BA76F9`, max 8/slot; overrides Mining Speed when enabled and exponentially unifies break time of all mineable-tagged blocks to `1.2s–0.3s`).
- Fixed Anti-Adaptation floor backfill against entities overriding `hurt()` or inside invulnerability frames.
- Added **custom item name colors** (solid, unified cycling rainbow, wave rainbow) to equipped suite gear, simplified module list rows to display module names only, and changed the default configuration keybinding to `N`.

---

## `0.0.20` – `0.0.21` — Equipment Suite, Advanced Processing & Laser Beams

### `0.0.21a` — `0.0.21a_A_261224_a` (2026-12-24)
- Added **Steel Casing** (X-cross frame), **Geological Scanner Array**, **Resonance Drill Head**, and multiblock/machine recipes.
- Added an **Auto-Balance** toggle button (default off) to multi-line processing machines to distribute input materials evenly down vertical columns.
- Upgraded wireless transfer visuals to glowing thin laser cylinders with shorter pulse sleeves, and fixed terminal/emitter top-face symmetry.
- Added **Anti-Adaptation Module** (`#BA76F9`, post-damage floor backfill with `DATA_HEALTH_ID` fallback and player-attributed bypass kill), labeled single-slot modules `Single`, and added unified cycling rainbow styling to maxed `Lv.%d` and `Single` tooltips.

### `0.0.20d` — `0.0.20d_A_261222_a` (2026-12-22)
- Added **Element Transmutation Machine**, **Fluid Crystallizing Machine**, **Dragon's Breath Fluid**, and **Dragon's Breath Crystal** (translucent single-crystal texture), plus JEI categories and Mekanism lithium/brine fluid crystallizing recipes.

### `0.0.20c` — `0.0.20c_A_261221_b` (2026-12-21)
- Added **Reach Extension** (Mk.I–III), **Knockback Resistance** (Mk.I–III, leggings only, exponential up to `-60% / -80% / -100%`), and **Silk Touch** (`#00AE29`, coexists with Fortune & Looting and takes priority when both are enabled) modules.
- Introduced the **Upgrade Suite Configuration** screen (initially bound to `L`) with per-module and global on/off toggles.

### `0.0.20b` — `0.0.20b_A_261221_A` (2026-12-21)
- Added Mining Speed, Attack Speed, Fortune & Looting, Damage Reflection (compatible with hit-canceling armor like MekaSuit), Effect Filter, Energy Efficiency (including electric item savings), and Health Boost modules; expanded suite core slots to `4 / 8 / 12`, split armor-slot tags and the Upgrade Suite creative tab, and added speed/storage/consumption plugin support to System Installer.

### `0.0.20a` — `0.0.20a_A_261220_c` / `0.0.20a_B_261220_d` (2026-12-20)
- Launched the **Equipment Suite System**, **System Installer** (followed by GUI texture refresh), and Damage Boost / Damage Multiplier modules (Mk.I–III) with dynamic-attribute weapon compatibility.

---

## `0.0.17` – `0.0.19` — Multiblock Mining, Wireless Transfer & 1/3/5/7 Lines

### `0.0.19b` — `0.0.19b_A_261220_b` (2026-12-20)
- Refined the Void Ore Extractor upper arch and core/frame textures, fixed modded ore scanning (e.g. Mekanism), extracted shared multiblock ports, and added blank port fillers.

### `0.0.19a` — `0.0.19a_A_261220_a` (2026-12-20)
- Implemented **Void Ore Extractor** and **Installation Rod**, and completed Active Miner GUI, Backfill/Solidification upgrades, and multiblock item rendering.

### `0.0.18a` — `0.0.18a_A_261219_a` (2026-12-19)
- Implemented the **Active Miner** multiblock structure and core filtered mining engine.

### `0.0.17e` — `0.0.17e_A_261217_a` (2026-12-17)
- Migrated all four-tier processing machines to `1 / 3 / 5 / 7` parallel lines with complete Superior GUIs.

### `0.0.17d` — `0.0.17d_A_261216_a` (2026-12-16)
- Rebalanced Coraconic and Aviraconic basic tool tier stats.

### `0.0.17a` – `0.0.17c` — `0.0.17a_A_261215_a` to `0.0.17c_A_261215_c` (2026-12-15)
- Launched the **Wireless Transfer Network** (48 energy/fluid/item nodes), adding terminal GUIs, in-world link rendering, floating node mounting struts, and storage limit fixes.

---

## `0.0.12` – `0.0.16` — Tier Expansion, Storage Units & Upgrade Framework

- **`0.0.16a` – `0.0.16b` (2026-12-14)**: Standardized furnace naming, added Batch Upgrade plugins, tier-specific textures, and relative-face fluid I/O.
- **`0.0.15a` – `0.0.15b` (2026-12-08 – 12-13)**: Introduced the generic machine upgrade plugin framework, relative-face item I/O, and Superior-tier processing machines.
- **`0.0.14a` – `0.0.14e` (2026-12-07 – 12-08)**: Completed 4-tier energy/fluid/item storage units and creative energy/fluid variants, added bronze and raw ore blocks, refactored face config popups, and added generator/storage recipes.
- **`0.0.13a` (`0.0.13a_A_261205-261206_a-a`, 2026-12-06)**: Added full metal dust variants and the authenticated `runClientAuth` launch target.
- **`0.0.12a` (2026-12-05)**: Added full Heat Generator tiers and Dusk Flower.

---

## `0.0.1` – `0.0.11` — Foundations & Early Prototypes

- **`0.0.11a` (2026-12-02)**: Added overworld tin ore generation and glowing Dusk Ores across Overworld, Nether, and End.
- **`0.0.10a` – `0.0.10b` (2026-12-01 – 12-02)**: Added Crushing Machine, horizontal facing, relative-face I/O, and primitive machine crafting recipes.
- **`0.0.9a` – `0.0.9e` (2026-11-30 – 12-01)**: Added Circuit Etching Machine, primitive variants, steel series, and dependency-free AE2 / Mekanism compatibility recipe datagen; organized client packages.
- **`0.0.8a` – `0.0.8c` (2026-11-19 – 11-30)**: Completed 4-tier naming migration (`Primitive / Enhanced / Ascendant / Superior`) and added wafers and computation circuits.
- **`0.0.1` – `0.0.7` (2026-10-14 – 11-19)**: Project initialization and early prototypes covering Alloying Furnace, Resonance Crystallizer, Smelting Metallurgy Furnace, Instrument Assembling Machine, Heat/Solar/Geomagnetic generators, Energy Center Chips, JEI integration, Coraconic/Aviraconic/Emberaconic base materials, and the datagen pipeline.
