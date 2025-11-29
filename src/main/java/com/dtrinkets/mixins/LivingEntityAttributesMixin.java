package com.dtrinkets.mixins;

import com.dtrinkets.registry.ModAttributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin 用于将自定义属性注册到 LivingEntity 的默认属性中
 * 参考 ZenithAttributes 的实现方式
 */
@Mixin(LivingEntity.class)
public class LivingEntityAttributesMixin {
	
	@Inject(method = "createLivingAttributes", at = @At("RETURN"))
	private static void addCustomAttributes(CallbackInfoReturnable<DefaultAttributeContainer.Builder> cir) {
		// 将自定义的所有伤害加成属性添加到所有 LivingEntity
		cir.getReturnValue()
				.add(ModAttributes.ALL_DAMAGE_BONUS)
				.add(ModAttributes.FIXED_ALL_DAMAGE_BONUS)
				.add(ModAttributes.LIFE_STEAL);
	}
}

