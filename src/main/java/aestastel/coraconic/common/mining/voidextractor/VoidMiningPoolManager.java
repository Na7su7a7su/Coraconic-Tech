/*
 * Copyright (c) 2026 Aestastel
 *
 * This file is part of Coraconic Tech and is licensed under the MIT License.
 * See the LICENSE file in the project root for the full license text.
 *
 * SPDX-License-Identifier: MIT
 */

package aestastel.coraconic.common.mining.voidextractor;

import aestastel.coraconic.CoraconicTech;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/**
 * 数据包驱动 + 世界生成动态扫描的虚空提矿维度矿池管理器。
 *
 * <p>优先加载 {@code data/<namespace>/coraconic/void_mining/*.json} 中配置的显式权重、
 * 等级与元素伴生条目，并在服务端维度就绪时自动扫描该维度所有群系的
 * {@link OreConfiguration}，将所有可在此维度生成的 {@code c:ores} 矿物（涵盖原版、
 * 本模组及外置模组）动态合并进对应维度矿池。
 */
public final class VoidMiningPoolManager
  extends SimpleJsonResourceReloadListener
{

  private static final Gson GSON = new GsonBuilder().create();
  public static final String DIRECTORY = "coraconic/void_mining";
  public static final ResourceLocation FALLBACK_DIMENSION =
    ResourceLocation.fromNamespaceAndPath(
      CoraconicTech.MODID,
      "default_fallback"
    );

  private static final Set<String> SKIP_JSON_KEYS = Set.of(
    "target",
    "predicate",
    "can_replace",
    "replace",
    "whitelist",
    "blacklist",
    "replaceable",
    "valid_blocks",
    "discard_chance_on_air_exposure"
  );

  private static final VoidMiningPoolManager INSTANCE =
    new VoidMiningPoolManager();

  private volatile Map<ResourceLocation, VoidMiningPool> jsonPools = Map.of();
  private final Map<ResourceLocation, VoidMiningPool> resolvedPools =
    new ConcurrentHashMap<>();

  private VoidMiningPoolManager() {
    super(GSON, DIRECTORY);
  }

  public static VoidMiningPoolManager getInstance() {
    return INSTANCE;
  }

  @Override
  protected void apply(
    Map<ResourceLocation, JsonElement> objects,
    ResourceManager resourceManager,
    ProfilerFiller profiler
  ) {
    Map<ResourceLocation, List<VoidMiningPool.Entry>> merged =
      new LinkedHashMap<>();

    for (Map.Entry<ResourceLocation, JsonElement> file : objects.entrySet()) {
      VoidMiningPool.CODEC
        .parse(JsonOps.INSTANCE, file.getValue())
        .resultOrPartial(err ->
          CoraconicTech.LOGGER.error(
            "Failed to parse void mining pool {}: {}",
            file.getKey(),
            err
          )
        )
        .ifPresent(pool -> {
          List<VoidMiningPool.Entry> list = merged.computeIfAbsent(
            pool.dimension(),
            k -> new ArrayList<>()
          );
          list.addAll(pool.entries());
        });
    }

    Map<ResourceLocation, VoidMiningPool> built = new LinkedHashMap<>();
    for (Map.Entry<ResourceLocation, List<VoidMiningPool.Entry>> entry : merged.entrySet()) {
      built.put(
        entry.getKey(),
        new VoidMiningPool(
          entry.getKey(),
          Collections.unmodifiableList(entry.getValue())
        )
      );
    }
    this.jsonPools = Collections.unmodifiableMap(built);
    this.resolvedPools.clear();
    CoraconicTech.LOGGER.info(
      "Loaded {} void mining dimension JSON pools",
      built.size()
    );
  }

  /**
   * 服务端启动完成后预热全部已加载维度的世界生成矿池。
   */
  public void warmServerLevels(MinecraftServer server) {
    for (ServerLevel level : server.getAllLevels()) {
      resolvePool(level);
    }
  }

  /**
   * 解析指定服务端维度的完整矿池（JSON 显式配置 + 当前维度世界生成自动发现的 c:ores 矿物）。
   */
  public VoidMiningPool resolvePool(ServerLevel level) {
    ResourceLocation dimId = level.dimension().location();
    return this.resolvedPools.computeIfAbsent(dimId, id ->
      buildMergedPoolForLevel(level, id)
    );
  }

  private VoidMiningPool buildMergedPoolForLevel(
    ServerLevel level,
    ResourceLocation dimId
  ) {
    VoidMiningPool basePool = this.jsonPools.get(dimId);
    List<VoidMiningPool.Entry> combined = new ArrayList<>();
    Set<ResourceLocation> seenOres = new HashSet<>();

    if (basePool != null) {
      for (VoidMiningPool.Entry entry : basePool.entries()) {
        combined.add(entry);
        seenOres.add(entry.oreBlock());
      }
    }
    int baseCount = combined.size();

    // 动态扫描该维度所有群系中的矿石特征（兼容原版 OreConfiguration 与各类模组自定义特征，如 mekanism:ore）
    int biomeCount = level
      .getChunkSource()
      .getGenerator()
      .getBiomeSource()
      .possibleBiomes()
      .size();
    Set<Block> discovered = discoverWorldgenOres(level);
    int autoAdded = 0;
    for (Block oreBlock : discovered) {
      ResourceLocation oreId = BuiltInRegistries.BLOCK.getKey(oreBlock);
      if (seenOres.contains(oreId)) {
        continue;
      }
      if (BuiltInRegistries.ITEM.getOptional(oreId).isEmpty()) {
        continue;
      }
      ResourceLocation normalDrop = resolveNormalDropId(level, oreBlock, oreId);
      VoidMiningPool.Entry autoEntry = createAutoEntry(
        oreId,
        normalDrop
      );
      if (autoEntry.isValidRuntimeEntry()) {
        combined.add(autoEntry);
        seenOres.add(oreId);
        autoAdded++;
      }
    }

    CoraconicTech.LOGGER.info(
      "Resolved void mining pool for {}: {} entries ({} json, {} auto-discovered from {} worldgen ores across {} biomes)",
      dimId,
      combined.size(),
      baseCount,
      autoAdded,
      discovered.size(),
      biomeCount
    );

    if (combined.isEmpty()) {
      VoidMiningPool fallback = this.jsonPools.get(FALLBACK_DIMENSION);
      return fallback != null ? fallback : VoidMiningPool.EMPTY;
    }

    return new VoidMiningPool(dimId, Collections.unmodifiableList(combined));
  }

  /**
   * 扫描指定维度全部可能群系的 PlacedFeature / ConfiguredFeature，
   * 收集所有可在此维度生成的带 c:ores 标签的矿石方块。
   *
   * <p>除了原版 {@link OreConfiguration} 快速路径外，还会对模组自定义特征（如 {@code mekanism:ore}）
   * 通过 {@link ConfiguredFeature#DIRECT_CODEC} 序列化为 JSON 后递归扫描输出方块 ID，
   * 避免硬编码任何外部模组依赖。
   */
  public static Set<Block> discoverWorldgenOres(ServerLevel level) {
    Set<Block> ores = new LinkedHashSet<>();
    Set<ConfiguredFeature<?, ?>> visitedFeatures =
      Collections.newSetFromMap(new IdentityHashMap<>());
    RegistryOps<JsonElement> registryOps = RegistryOps.create(
      JsonOps.INSTANCE,
      level.registryAccess()
    );
    Set<Holder<Biome>> biomes = level
      .getChunkSource()
      .getGenerator()
      .getBiomeSource()
      .possibleBiomes();

    for (Holder<Biome> biomeHolder : biomes) {
      if (!biomeHolder.isBound()) {
        continue;
      }
      for (HolderSet<PlacedFeature> stepFeatures : biomeHolder
        .value()
        .getGenerationSettings()
        .features()) {
        for (Holder<PlacedFeature> placedHolder : stepFeatures) {
          if (!placedHolder.isBound()) {
            continue;
          }
          placedHolder
            .value()
            .getFeatures()
            .forEach(cf ->
              collectOreBlocksFromFeature(
                cf,
                registryOps,
                visitedFeatures,
                ores
              )
            );
        }
      }
    }
    return ores;
  }

  private static void collectOreBlocksFromFeature(
    ConfiguredFeature<?, ?> feature,
    RegistryOps<JsonElement> registryOps,
    Set<ConfiguredFeature<?, ?>> visitedFeatures,
    Set<Block> out
  ) {
    if (!visitedFeatures.add(feature)) {
      return;
    }
    if (feature.config() instanceof OreConfiguration oreConfig) {
      for (OreConfiguration.TargetBlockState target : oreConfig.targetStates) {
        if (target.state.is(Tags.Blocks.ORES)) {
          out.add(target.state.getBlock());
        }
      }
      return;
    }

    // 通用兼容路径：通过 Codec 将自定义特征（例如 mekanism:ore）序列化为 JSON 并提取输出矿石
    ConfiguredFeature.DIRECT_CODEC
      .encodeStart(registryOps, feature)
      .result()
      .ifPresent(json -> collectOresFromJson(json, out));
  }

  /**
   * 递归扫描特征配置 JSON 中的输出方块 ID，跳过替换目标/条件字段，
   * 收集所有带 {@code c:ores} 标签的已注册矿石方块。
   */
  public static void collectOresFromJson(JsonElement element, Set<Block> out) {
    if (element == null || element.isJsonNull()) {
      return;
    }
    if (element.isJsonObject()) {
      JsonObject obj = element.getAsJsonObject();
      for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
        String key = entry.getKey().toLowerCase(Locale.ROOT);
        if (SKIP_JSON_KEYS.contains(key)) {
          continue;
        }
        collectOresFromJson(entry.getValue(), out);
      }
      return;
    }
    if (element.isJsonArray()) {
      JsonArray array = element.getAsJsonArray();
      for (JsonElement child : array) {
        collectOresFromJson(child, out);
      }
      return;
    }
    if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
      String raw = element.getAsString();
      if (raw.isEmpty() || raw.charAt(0) == '#' || raw.indexOf(':') <= 0) {
        return;
      }
      ResourceLocation id = ResourceLocation.tryParse(raw);
      if (id == null) {
        return;
      }
      BuiltInRegistries.BLOCK
        .getOptional(id)
        .filter(block -> block.defaultBlockState().is(Tags.Blocks.ORES))
        .ifPresent(out::add);
    }
  }

  private static ResourceLocation resolveNormalDropId(
    ServerLevel level,
    Block oreBlock,
    ResourceLocation fallbackOreId
  ) {
    try {
      LootParams.Builder params = new LootParams.Builder(level)
        .withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
        .withParameter(
          LootContextParams.TOOL,
          new ItemStack(Items.NETHERITE_PICKAXE)
        );
      List<ItemStack> drops = oreBlock.defaultBlockState().getDrops(params);
      for (ItemStack drop : drops) {
        if (!drop.isEmpty()) {
          return BuiltInRegistries.ITEM.getKey(drop.getItem());
        }
      }
    } catch (Exception ignored) {
      // 某些模组自定义战利品表可能依赖世界实体上下文，回退为原矿自身物品
    }
    return fallbackOreId;
  }

  private static VoidMiningPool.Entry createAutoEntry(
    ResourceLocation oreId,
    ResourceLocation normalDropId
  ) {
    String path = oreId.getPath().toLowerCase(Locale.ROOT);
    if (
      path.contains("ancient_debris") ||
      path.contains("netherite") ||
      path.contains("dusk")
    ) {
      return new VoidMiningPool.Entry(oreId, normalDropId, "ascendant", 20, 1, 1);
    }
    if (
      path.contains("diamond") ||
      path.contains("emerald") ||
      path.contains("uranium") ||
      path.contains("platinum") ||
      path.contains("iridium") ||
      path.contains("mythril") ||
      path.contains("mithril")
    ) {
      return new VoidMiningPool.Entry(oreId, normalDropId, "ascendant", 35, 1, 1);
    }
    if (
      path.contains("deepslate") ||
      path.contains("gold") ||
      path.contains("redstone") ||
      path.contains("lapis") ||
      path.contains("lead") ||
      path.contains("silver") ||
      path.contains("osmium") ||
      path.contains("nickel") ||
      path.contains("certus")
    ) {
      return new VoidMiningPool.Entry(oreId, normalDropId, "enhanced", 65, 1, 2);
    }
    return new VoidMiningPool.Entry(oreId, normalDropId, "primitive", 90, 1, 2);
  }

  public VoidMiningPool getPool(ResourceKey<Level> dimensionKey) {
    return getPool(dimensionKey.location());
  }

  public VoidMiningPool getPool(ResourceLocation dimensionId) {
    VoidMiningPool resolved = this.resolvedPools.get(dimensionId);
    if (resolved != null && !resolved.entries().isEmpty()) {
      return resolved;
    }
    VoidMiningPool exact = this.jsonPools.get(dimensionId);
    if (exact != null && !exact.entries().isEmpty()) {
      return exact;
    }
    VoidMiningPool fallback = this.jsonPools.get(FALLBACK_DIMENSION);
    return fallback != null ? fallback : VoidMiningPool.EMPTY;
  }

  public Map<ResourceLocation, VoidMiningPool> getAllPools() {
    Map<ResourceLocation, VoidMiningPool> merged = new LinkedHashMap<>(
      this.jsonPools
    );
    merged.putAll(this.resolvedPools);
    return Collections.unmodifiableMap(merged);
  }
}
