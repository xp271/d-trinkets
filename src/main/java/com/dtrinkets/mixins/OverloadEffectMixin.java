package com.dtrinkets.mixins;

import com.dtrinkets.event.OverloadEventHandler;
import com.dtrinkets.registry.ModStatusEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin用于监听超载buff的添加和移除
 */
@Mixin(LivingEntity.class)
public class OverloadEffectMixin {

	@Inject(method = "onStatusEffectRemoved", at = @At("HEAD"))
	private void onStatusEffectRemoved(StatusEffectInstance effect, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!(self instanceof net.minecraft.entity.player.PlayerEntity)) {
			return;
		}

		if (effect.getEffectType() == ModStatusEffects.OVERLOAD) {
			OverloadEventHandler.onOverloadRemoved((net.minecraft.entity.player.PlayerEntity) self);
		} else if (effect.getEffectType() == ModStatusEffects.OVERLOAD_COOLDOWN) {
			OverloadEventHandler.onCooldownRemoved((net.minecraft.entity.player.PlayerEntity) self);
		}
	}
}

