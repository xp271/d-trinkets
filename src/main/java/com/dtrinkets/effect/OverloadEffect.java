package com.dtrinkets.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * 超载引擎的状态效果
 * 用于标记玩家处于超载或冷却状态
 */
public class OverloadEffect extends StatusEffect {
	public OverloadEffect() {
		super(StatusEffectCategory.NEUTRAL, 0x8B00FF); // 紫色
	}
}

