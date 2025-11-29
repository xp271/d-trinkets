package com.dtrinkets.mixins;

import com.dtrinkets.registry.ModStatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin用于阻止超载/冷却期间的右键交互
 */
@Mixin(PlayerEntity.class)
public class PlayerInteractMixin {

	/**
	 * 检查是否应该阻止交互
	 */
	private boolean shouldPreventInteraction(PlayerEntity player, Hand hand) {
		return hand == Hand.MAIN_HAND &&
				(player.hasStatusEffect(ModStatusEffects.OVERLOAD) ||
						player.hasStatusEffect(ModStatusEffects.OVERLOAD_COOLDOWN));
	}

	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void preventInteractEntity(net.minecraft.entity.Entity entity, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
		PlayerEntity self = (PlayerEntity) (Object) this;
		if (shouldPreventInteraction(self, hand)) {
			// 阻止右键交互实体
			cir.setReturnValue(ActionResult.PASS);
		}
	}

}

