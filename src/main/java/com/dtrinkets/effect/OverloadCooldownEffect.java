package com.dtrinkets.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * 超载引擎冷却期的状态效果
 */
public class OverloadCooldownEffect extends StatusEffect {
	public OverloadCooldownEffect() {
		super(StatusEffectCategory.NEUTRAL, 0xFF4500); // 橙红色
	}
}

