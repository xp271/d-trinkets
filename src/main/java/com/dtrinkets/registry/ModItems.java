package com.dtrinkets.registry;

import com.dtrinkets.DTrinkets;
import com.dtrinkets.item.AchievementPowerItem;
import com.dtrinkets.item.ArtifactSlotExpanderItem;
import com.dtrinkets.item.BloodOathTrinketItem;
import com.dtrinkets.item.BossKillerItem;
import com.dtrinkets.item.CocktailItem;
import com.dtrinkets.item.ConstantPowerItem;
import com.dtrinkets.item.ExampleArtifactItem;
import com.dtrinkets.item.OverloadEngineItem;
import com.dtrinkets.item.RingSlotExpanderItem;
import com.dtrinkets.item.VacuumZeroPointCollectorItem;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
	// 示例神器饰品
	public static final Item EXAMPLE_ARTIFACT = registerItem("example_artifact",
			new ExampleArtifactItem(new Item.Settings()));
	
	// 戒指槽位扩展器
	public static final Item RING_SLOT_EXPANDER = registerItem("ring_slot_expander",
			new RingSlotExpanderItem(new Item.Settings()));
	
	// 神器槽位扩展器
	public static final Item ARTIFACT_SLOT_EXPANDER = registerItem("artifact_slot_expander",
			new ArtifactSlotExpanderItem(new Item.Settings()));
	
	// 成就之力饰品
	public static final Item ACHIEVEMENT_POWER = registerItem("achievement_power",
			new AchievementPowerItem(new Item.Settings()));
	
	// Boss 杀手饰品
	public static final Item BOSS_KILLER = registerItem("boss_killer",
			new BossKillerItem(new Item.Settings()));

	// 固定全伤害加成饰品
	public static final Item CONSTANT_POWER = registerItem("constant_power",
			new ConstantPowerItem(new Item.Settings()));

	// 绝境血契（神器）- 低血量时提升伤害与吸血，高血量时反向自伤
	public static final Item BLOOD_OATH = registerItem("blood_oath",
			new BloodOathTrinketItem(new Item.Settings()));

	// 超载引擎（神器）- 攻击时几率超载提升伤害，冷却期间降低伤害
	public static final Item OVERLOAD_ENGINE = registerItem("overload_engine",
			new OverloadEngineItem(new Item.Settings()));

	// 鸡尾酒（神器）- 将玩家的所有伤害随机转换为其他伤害类型
	public static final Item COCKTAIL = registerItem("cocktail",
			new CocktailItem(new Item.Settings()));

	// 真空零点能收集器（神器）- 减少 d-core 媒质消耗
	// 物品本身总是存在，但只有在检测到 d-core 时才注册到游戏中
	public static final Item VACUUM_ZERO_POINT_COLLECTOR =
			new VacuumZeroPointCollectorItem(new Item.Settings());
	
	public static void registerItems() {
		DTrinkets.LOGGER.info("注册饰品物品...");

		// 仅当 d-core 存在时才注册真空零点能收集器
		if (FabricLoader.getInstance().isModLoaded("d-core")) {
			registerItem("vacuum_zero_point_collector", VACUUM_ZERO_POINT_COLLECTOR);
			DTrinkets.LOGGER.info("检测到 d-core，已注册真空零点能收集器饰品");
		} else {
			DTrinkets.LOGGER.info("未检测到 d-core，不注册真空零点能收集器饰品");
		}

		DTrinkets.LOGGER.info("饰品物品注册完成");
	}
	
	private static Item registerItem(String name, Item item) {
		return Registry.register(Registries.ITEM, Identifier.of(DTrinkets.MOD_ID, name), item);
	}
}

