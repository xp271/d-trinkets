package com.dtrinkets.mixins;

import com.dtrinkets.api.events.LivingHurtEvent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Mixin 用于触发伤害事件
 * 使用 @ModifyVariable 在 damage 方法中修改伤害值
 */
@Mixin(LivingEntity.class)
public class LivingEntityHurtMixin {
	
	@ModifyVariable(method = "damage", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private float onHurtEvent(float amount, DamageSource source) {
		LivingEntity target = (LivingEntity) (Object) this;
		return LivingHurtEvent.EVENT.invoker().onLivingHurt(source, target, amount);
	}
}

