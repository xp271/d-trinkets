package com.dtrinkets.event;

import com.dtrinkets.DTrinkets;
import com.dtrinkets.registry.ModAttributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;

/**
 * 吸血属性通用处理逻辑：
 * - 按照攻击者当前的 LIFE_STEAL 属性值（0.01 = 1%）决定吸血或自伤；
 *   > 0 表示按比例吸血，< 0 表示按比例自伤。
 * - 血量相关的逻辑（例如低血量放大、满血反伤）应该在提供属性的饰品或效果中实现，
 *   在此只根据属性本身做线性计算。
 */
public class LifeStealHandler {

	// 防止在自伤时递归触发伤害事件导致无限循环
	private static final ThreadLocal<Boolean> SELF_DAMAGE_GUARD = ThreadLocal.withInitial(() -> false);

	/**
	 * 根据 LIFE_STEAL 属性对攻击者进行吸血或对称自伤。
	 *
	 * @param attacker     造成伤害的实体
	 * @param damaged      受到伤害的实体（目前仅用于日志）
	 * @param damageAmount 目标本次实际受到的伤害（所有加成后）
	 */
	public static void apply(LivingEntity attacker, LivingEntity damaged, float damageAmount) {
		// 自伤递归保护
		if (SELF_DAMAGE_GUARD.get()) {
			return;
		}

		EntityAttributeInstance lifeStealInstance = attacker.getAttributeInstance(ModAttributes.LIFE_STEAL);
		if (lifeStealInstance == null || lifeStealInstance.getValue() == 0.0) {
			return;
		}

		double baseLifeSteal = lifeStealInstance.getValue(); // 0.01 = 1%

		if (baseLifeSteal > 0.0) {
			// 纯吸血：按目标实际受到的伤害百分比回血
			float healAmount = (float) (damageAmount * baseLifeSteal);
			DTrinkets.LOGGER.debug(
					"[LifeSteal] 吸血: attacker={}, lifeSteal={}, damage={}, heal={}",
					attacker.getName().getString(), baseLifeSteal, damageAmount, healAmount
			);
			attacker.heal(healAmount);
		} else if (baseLifeSteal < 0.0) {
			// 纯自伤：按目标实际受到的伤害百分比自伤（对称吸血）
			double selfFactor = -baseLifeSteal;
			float selfDamage = (float) (damageAmount * selfFactor);
			DTrinkets.LOGGER.debug(
					"[LifeSteal] 自伤: attacker={}, lifeSteal={}, damage={}, selfDamage={}",
					attacker.getName().getString(), baseLifeSteal, damageAmount, selfDamage
			);
			try {
				SELF_DAMAGE_GUARD.set(true);
				attacker.damage(attacker.getDamageSources().magic(), selfDamage);
			} finally {
				SELF_DAMAGE_GUARD.set(false);
			}
		}
	}
}


