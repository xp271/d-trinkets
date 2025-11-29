package com.dtrinkets.config;

import com.dtrinkets.DTrinkets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 模组配置文件管理
 * 配置文件位置：config/d-trinkets.json
 */
public class ModConfig {
	
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String CONFIG_FILE_NAME = "d-trinkets.json";
	
	// 配置值
	public static ConfigData config = new ConfigData();
	
	/**
	 * 配置数据结构
	 */
	public static class ConfigData {
		public ExampleArtifactConfig exampleArtifact = new ExampleArtifactConfig();
		public RingSlotExpanderConfig ringSlotExpander = new RingSlotExpanderConfig();
		public ArtifactSlotExpanderConfig artifactSlotExpander = new ArtifactSlotExpanderConfig();
		public AchievementPowerConfig achievementPower = new AchievementPowerConfig();
		public BossKillerConfig bossKiller = new BossKillerConfig();
		public ConstantPowerConfig constantPower = new ConstantPowerConfig();
		public VacuumCollectorConfig vacuumCollector = new VacuumCollectorConfig();
		public BloodOathConfig bloodOath = new BloodOathConfig();
		public OverloadEngineConfig overloadEngine = new OverloadEngineConfig();
		public CocktailConfig cocktail = new CocktailConfig();
		
		public static class ExampleArtifactConfig {
			/**
			 * 每秒恢复的生命值
			 */
			public float healthPerSecond = 1.0f;
			
			/**
			 * 恢复生命值的间隔（tick），20 tick = 1 秒
			 */
			public int healInterval = 20;
		}
		
		public static class RingSlotExpanderConfig {
			/**
			 * 增加的戒指槽位数量
			 */
			public int additionalSlots = 2;
		}
		
		public static class ArtifactSlotExpanderConfig {
			/**
			 * 增加的神器槽位数量
			 */
			public int additionalSlots = 4;
		}
		
		public static class AchievementPowerConfig {
			/**
			 * 每个成就增加的伤害百分比（0.002 = 0.2%）
			 */
			public double damagePerAchievement = 0.002;
		}
		
		public static class BossKillerConfig {
			/**
			 * 每个 Boss 增加的生命值
			 */
			public double healthPerBoss = 2.0;
		}

		public static class ConstantPowerConfig {
			/**
			 * 固定增加的所有伤害数值（点数）
			 */
			public double flatDamageBonus = 20.0;
		}

		public static class VacuumCollectorConfig {
			/**
			 * 媒质消耗减少的百分比（0-100），例如 20.0 表示消耗减少 20%，只消耗原来的 80%。
			 */
			public double costReductionPercent = 20.0;
		}

		public static class BloodOathConfig {
			/**
			 * 血量极低（约 1%）时额外增加的伤害倍数（0.5 表示 +50% 伤害）。
			 * 随血量从 50% 线性缩放到该值，高于 50% 不加伤害。
			 */
			public double maxDamageBonusAtLowHp = 0.5;

			/**
			 * 血量极低（约 1%）时的最大吸血/自伤属性值（0.05 表示 5%）。
			 * LIFE_STEAL 的实际值由饰品根据血量缩放在 [-max, +max] 之间。
			 */
			public double maxLifeStealAtLowHp = 0.05;
		}

		public static class OverloadEngineConfig {
			/**
			 * 触发超载的几率（0-1），例如 0.25 表示 25% 几率。
			 */
			public double triggerChance = 0.25;

			/**
			 * 视为"附魔等级 +X"时对应的伤害提升系数（每级），用于近似所有附魔等级提升带来的伤害收益。
			 * 实际伤害加成为：damageBonusPerLevel * enchantIncreaseLevels。
			 */
			public double damageBonusPerLevel = 0.25; // 每"+1 等级"约 +25% 伤害

			/**
			 * 超载成功时，视为主手武器所有附魔等级提升的"等级数"（仅用于计算伤害加成）。
			 */
			public int enchantIncreaseLevels = 2;

			/**
			 * 冷却期间视为主手武器所有附魔等级降低的"等级数"（仅用于计算伤害惩罚）。
			 */
			public int enchantPenaltyLevels = 1;

			/**
			 * 超载持续时间（tick），20 tick = 1 秒。
			 */
			public int buffDurationTicks = 100; // 5 秒

			/**
			 * 冷却时间（tick），从超载开始算起，持续 buff + 冷却 总时长。
			 */
			public int cooldownTicks = 200; // 10 秒
		}

		public static class CocktailConfig {
			/**
			 * 伤害类型黑名单
			 * 这些伤害类型不会从随机抽取池中被选择
			 * 格式：["minecraft:player", "minecraft:magic", ...]
			 * 
			 * 默认黑名单包含一些不适合作为攻击伤害的类型：
			 * - minecraft:out_of_world: 虚空伤害（会导致玩家被踢出世界）
			 * - minecraft:generic_kill: 通用击杀（可能导致问题）
			 */
			public java.util.List<String> damageTypeBlacklist = new java.util.ArrayList<>(
					java.util.Arrays.asList(
							"minecraft:out_of_world",
							"minecraft:generic_kill"
					)
			);
		}
	}
	
	/**
	 * 加载配置文件
	 */
	public static void load() {
		Path configPath = getConfigPath();
		File configFile = configPath.toFile();
		
		// 如果配置文件不存在，创建默认配置
		if (!configFile.exists()) {
			createDefaultConfig(configFile);
			return;
		}
		
		// 读取配置文件
		try (FileReader reader = new FileReader(configFile)) {
			JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
			
			// 解析各个配置项
			if (json.has("exampleArtifact")) {
				config.exampleArtifact = GSON.fromJson(json.get("exampleArtifact"), ConfigData.ExampleArtifactConfig.class);
			}
			if (json.has("ringSlotExpander")) {
				config.ringSlotExpander = GSON.fromJson(json.get("ringSlotExpander"), ConfigData.RingSlotExpanderConfig.class);
			}
			if (json.has("artifactSlotExpander")) {
				config.artifactSlotExpander = GSON.fromJson(json.get("artifactSlotExpander"), ConfigData.ArtifactSlotExpanderConfig.class);
			}
			if (json.has("achievementPower")) {
				config.achievementPower = GSON.fromJson(json.get("achievementPower"), ConfigData.AchievementPowerConfig.class);
			}
			if (json.has("bossKiller")) {
				config.bossKiller = GSON.fromJson(json.get("bossKiller"), ConfigData.BossKillerConfig.class);
			}
			if (json.has("constantPower")) {
				config.constantPower = GSON.fromJson(json.get("constantPower"), ConfigData.ConstantPowerConfig.class);
			}
			if (json.has("vacuumCollector")) {
				config.vacuumCollector = GSON.fromJson(json.get("vacuumCollector"), ConfigData.VacuumCollectorConfig.class);
			}
			if (json.has("bloodOath")) {
				config.bloodOath = GSON.fromJson(json.get("bloodOath"), ConfigData.BloodOathConfig.class);
			}
			if (json.has("overloadEngine")) {
				config.overloadEngine = GSON.fromJson(json.get("overloadEngine"), ConfigData.OverloadEngineConfig.class);
			}
			if (json.has("cocktail")) {
				config.cocktail = GSON.fromJson(json.get("cocktail"), ConfigData.CocktailConfig.class);
			}
			
			DTrinkets.LOGGER.info("已加载配置文件：{}", configPath);
		} catch (Exception e) {
			DTrinkets.LOGGER.error("加载配置文件失败，使用默认配置", e);
			createDefaultConfig(configFile);
		}
	}
	
	/**
	 * 保存配置文件
	 */
	public static void save() {
		Path configPath = getConfigPath();
		File configFile = configPath.toFile();
		
		try {
			// 确保目录存在
			Files.createDirectories(configPath.getParent());
			
			// 创建 JSON 对象
			JsonObject json = new JsonObject();
			json.add("exampleArtifact", GSON.toJsonTree(config.exampleArtifact));
			json.add("ringSlotExpander", GSON.toJsonTree(config.ringSlotExpander));
			json.add("artifactSlotExpander", GSON.toJsonTree(config.artifactSlotExpander));
			json.add("achievementPower", GSON.toJsonTree(config.achievementPower));
			json.add("bossKiller", GSON.toJsonTree(config.bossKiller));
			json.add("constantPower", GSON.toJsonTree(config.constantPower));
			json.add("vacuumCollector", GSON.toJsonTree(config.vacuumCollector));
			json.add("bloodOath", GSON.toJsonTree(config.bloodOath));
			json.add("overloadEngine", GSON.toJsonTree(config.overloadEngine));
			json.add("cocktail", GSON.toJsonTree(config.cocktail));
			
			// 写入文件
			try (FileWriter writer = new FileWriter(configFile)) {
				GSON.toJson(json, writer);
			}
			
			DTrinkets.LOGGER.info("已保存配置文件：{}", configPath);
		} catch (IOException e) {
			DTrinkets.LOGGER.error("保存配置文件失败", e);
		}
	}
	
	/**
	 * 创建默认配置文件
	 */
	private static void createDefaultConfig(File configFile) {
		config = new ConfigData(); // 使用默认值
		save();
	}
	
	/**
	 * 获取配置文件路径
	 */
	private static Path getConfigPath() {
		// 使用当前工作目录下的 config 文件夹
		// 在游戏中，这通常是 .minecraft/config
		// 在开发环境中，这可能是项目根目录下的 config
		String configDir = System.getProperty("user.dir");
		if (configDir == null) {
			configDir = ".";
		}
		return Path.of(configDir, "config", CONFIG_FILE_NAME);
	}
}

