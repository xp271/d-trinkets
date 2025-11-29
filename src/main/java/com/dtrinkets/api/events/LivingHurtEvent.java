package com.dtrinkets.api.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.LivingEntity;

/**
 * 伤害事件接口
 * 参考 ZenithAttributes 的实现
 */
public interface LivingHurtEvent {
	Event<LivingHurtEvent> EVENT = EventFactory.createArrayBacked(LivingHurtEvent.class, callbacks -> (source, damaged, amount) -> {
		for (LivingHurtEvent callback : callbacks) {
			float newAmount = callback.onLivingHurt(source, damaged, amount);
			if (newAmount != amount) return newAmount;
		}
		return amount;
	});

	float onLivingHurt(DamageSource source, LivingEntity damaged, float amount);
}

