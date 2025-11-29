package com.dtrinkets.registry;

import com.dtrinkets.DTrinkets;
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * 模组属性注册
 * 参考 ZenithAttributes 的实现方式
 * 注意：ZenithAttributes 使用 PortingLib 的 RangedAttribute，但 Fabric 1.20.1 使用 ClampedEntityAttribute
 */
public class ModAttributes {
	
	/**
	 * 所有伤害加成属性（百分比）
	 * 值为 0.0 表示无加成，0.1 表示增加 10% 伤害（即 1.1 倍）
	 */
	public static final EntityAttribute ALL_DAMAGE_BONUS = new ClampedEntityAttribute(
			"attribute.name.d-trinkets.all_damage_bonus",
			0.0,  // 默认值
			0.0,  // 最小值
			999.0  // 最大值（99900% 伤害加成）
	).setTracked(true);
	
	/**
	 * 固定所有伤害加成属性（最终伤害平铺加值）
	 * 值为 0.0 表示不增加，10.0 表示每次伤害额外 +10 点
	 */
	public static final EntityAttribute FIXED_ALL_DAMAGE_BONUS = new ClampedEntityAttribute(
			"attribute.name.d-trinkets.fixed_all_damage_bonus",
			0.0,  // 默认值
			0.0,  // 最小值
			999999.0  // 最大值（每次伤害最多额外 +999999）
	).setTracked(true);

	/**
	 * 吸血属性
	 * 值为 0.01 表示 1% 吸血（按目标实际受到的伤害百分比回血或自损）
	 */
	public static final EntityAttribute LIFE_STEAL = new ClampedEntityAttribute(
			"attribute.name.d-trinkets.life_steal",
			0.0,   // 默认值
			-1.0,  // 最小值：-100%（完全对称自损）
			1.0    // 最大值：+100% 吸血
	).setTracked(true);
	
	public static void register() {
		Registry.register(Registries.ATTRIBUTE,
				Identifier.of(DTrinkets.MOD_ID, "all_damage_bonus"),
				ALL_DAMAGE_BONUS);
		Registry.register(Registries.ATTRIBUTE,
				Identifier.of(DTrinkets.MOD_ID, "fixed_all_damage_bonus"),
				FIXED_ALL_DAMAGE_BONUS);
		Registry.register(Registries.ATTRIBUTE,
				Identifier.of(DTrinkets.MOD_ID, "life_steal"),
				LIFE_STEAL);
	}
}

