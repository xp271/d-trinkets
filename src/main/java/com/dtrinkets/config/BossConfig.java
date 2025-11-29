package com.dtrinkets.config;

import com.dtrinkets.DTrinkets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Boss 配置文件管理
 * 配置文件位置：config/d-trinkets-bosses.json
 */
public class BossConfig {
	
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String CONFIG_FILE_NAME = "d-trinkets-bosses.json";
	
	// Boss 列表
	public static List<String> bossList = new ArrayList<>();
	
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
			
			// 解析 boss 列表
			if (json.has("bosses") && json.get("bosses").isJsonArray()) {
				bossList.clear();
				JsonArray bossesArray = json.getAsJsonArray("bosses");
				for (JsonElement element : bossesArray) {
					if (element.isJsonPrimitive()) {
						bossList.add(element.getAsString());
					}
				}
			}
			
			DTrinkets.LOGGER.info("已加载 Boss 配置文件：{}，共 {} 个 Boss", configPath, bossList.size());
		} catch (Exception e) {
			DTrinkets.LOGGER.error("加载 Boss 配置文件失败，使用默认配置", e);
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
			JsonArray bossesArray = new JsonArray();
			for (String boss : bossList) {
				bossesArray.add(boss);
			}
			json.add("bosses", bossesArray);
			
			// 写入文件
			try (FileWriter writer = new FileWriter(configFile)) {
				GSON.toJson(json, writer);
			}
			
			DTrinkets.LOGGER.info("已保存 Boss 配置文件：{}", configPath);
		} catch (IOException e) {
			DTrinkets.LOGGER.error("保存 Boss 配置文件失败", e);
		}
	}
	
	/**
	 * 创建默认配置文件
	 */
	private static void createDefaultConfig(File configFile) {
		// 默认 Boss 列表（原版 Minecraft 的 Boss）
		bossList.clear();
		bossList.add("minecraft:ender_dragon");
		bossList.add("minecraft:wither");
		bossList.add("minecraft:warden");
		
		save();
	}
	
	/**
	 * 检查实体 ID 是否是 Boss
	 */
	public static boolean isBoss(String entityId) {
		return bossList.contains(entityId);
	}
	
	/**
	 * 获取配置文件路径
	 */
	private static Path getConfigPath() {
		String configDir = System.getProperty("user.dir");
		if (configDir == null) {
			configDir = ".";
		}
		return Path.of(configDir, "config", CONFIG_FILE_NAME);
	}
}

