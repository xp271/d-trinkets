package com.dtrinkets.event;

import com.dtrinkets.DTrinkets;
import com.dtrinkets.api.events.LivingHurtEvent;
import com.dtrinkets.registry.ModAttributes;
import com.dtrinkets.item.OverloadEngineItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;

/**
 * 伤害事件处理器
 * 用于在伤害计算时应用所有伤害加成属性
 * 参考 ZenithAttributes 的实现方式
 */
public class DamageEventHandler {

	public static void register() {
		// 使用自定义的 LivingHurtEvent 来应用伤害加成
		// 参考 ZenithAttributes 的 apothCriticalStrike 实现
		LivingHurtEvent.EVENT.register((source, damaged, amount) -> {
			// 只处理玩家造成的伤害
			LivingEntity attacker = source.getAttacker() instanceof LivingEntity le ? le : null;
			if (attacker == null) return amount;

			DTrinkets.LOGGER.debug("[DamageEvent] 原始伤害: {}, 攻击者: {}, 受击者: {}",
					amount,
					attacker.getName().getString(),
					damaged.getName().getString());

			float newAmount = amount;

			// 百分比所有伤害加成
			EntityAttributeInstance attributeInstance = attacker.getAttributeInstance(ModAttributes.ALL_DAMAGE_BONUS);
			if (attributeInstance != null && attributeInstance.getValue() > 0) {
				// 获取伤害加成倍数（例如 0.1 表示增加 10%，即 1.1 倍）
				double bonusMultiplier = attributeInstance.getValue();
				DTrinkets.LOGGER.debug("[DamageEvent] ALL_DAMAGE_BONUS 属性值: {}", bonusMultiplier);
				// 应用伤害加成：新伤害 = 原伤害 * (1 + 加成倍数)
				float beforePercent = newAmount;
				newAmount = (float) (newAmount * (1.0 + bonusMultiplier));
				DTrinkets.LOGGER.debug("[DamageEvent] 百分比加成后伤害: {} -> {}", beforePercent, newAmount);
			}

			// 固定所有伤害加成（例如村好剑）
			EntityAttributeInstance fixedAttributeInstance = attacker.getAttributeInstance(ModAttributes.FIXED_ALL_DAMAGE_BONUS);
			if (fixedAttributeInstance != null && fixedAttributeInstance.getValue() > 0) {
				double flat = fixedAttributeInstance.getValue();
				float beforeFlat = newAmount;
				newAmount += (float) flat;
				DTrinkets.LOGGER.debug("[DamageEvent] FIXED_ALL_DAMAGE_BONUS 属性值: {}，固定加成后伤害: {} -> {}", flat, beforeFlat, newAmount);
			}

			// 超载引擎：在最终伤害计算完后尝试触发超载状态
			OverloadEngineItem.onAttack(attacker);

			// 吸血 / 自伤基于 LIFE_STEAL 属性的通用逻辑
			LifeStealHandler.apply(attacker, damaged, newAmount);

			DTrinkets.LOGGER.debug("[DamageEvent] 最终伤害: {}", newAmount);
			return newAmount;
		});
	}
}
