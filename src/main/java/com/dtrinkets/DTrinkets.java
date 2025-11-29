package com.dtrinkets;

import com.dtrinkets.config.ModConfig;
import com.dtrinkets.integration.DCoreIntegration;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DTrinkets implements ModInitializer {
	public static final String MOD_ID = "d-trinkets";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("D-Trinkets 模组正在初始化...");

		// 加载配置文件
		com.dtrinkets.config.ModConfig.load();
		com.dtrinkets.config.BossConfig.load();

		// 注册自定义属性
		com.dtrinkets.registry.ModAttributes.register();

		// 注册状态效果
		com.dtrinkets.registry.ModStatusEffects.register();

		// 注册饰品槽位
		com.dtrinkets.registry.ModTrinketSlots.registerSlots();

		// 注册饰品物品
		com.dtrinkets.registry.ModItems.registerItems();

		// 注册事件处理器
		com.dtrinkets.event.DamageEventHandler.register();
		com.dtrinkets.event.BossKillerEventHandler.register();
		com.dtrinkets.event.OverloadEventHandler.register();
		com.dtrinkets.event.OverloadInteractionHandler.register();
		com.dtrinkets.event.OverloadItemTracker.register();
		com.dtrinkets.event.CocktailEventHandler.register();

		// 若 d-core 存在，使用反射注册媒质消耗修正器
		DCoreIntegration.registerMediaCostModifier();

		LOGGER.info("D-Trinkets 模组初始化完成！");
	}
}

