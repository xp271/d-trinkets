package com.dtrinkets.mixins;

import com.dtrinkets.component.OverloadTrackerComponent;
import com.dtrinkets.registry.ModComponents;
import com.dtrinkets.registry.ModStatusEffects;
import com.dtrinkets.util.EnchantmentNbtHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Mixin用于阻止超载/冷却期间丢弃追踪的物品
 */
@Mixin(PlayerEntity.class)
public class PlayerDropItemMixin {

	private static final String ITEM_UUID_KEY = "d-trinkets:item_uuid";

	/**
	 * 获取物品UUID（如果存在）
	 */
	private static UUID getItemUuid(ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}

		var nbt = stack.getNbt();
		if (nbt != null && nbt.containsUuid(ITEM_UUID_KEY)) {
			return nbt.getUuid(ITEM_UUID_KEY);
		}

		return null;
	}

	/**
	 * 检查物品是否为追踪的物品
	 */
	private static boolean isTrackedItem(PlayerEntity player, ItemStack stack) {
		OverloadTrackerComponent component = ModComponents.OVERLOAD_TRACKER.get(player);
		if (!component.hasTrackedItem()) {
			return false;
		}

		UUID trackedUuid = component.getTrackedItemUuid();
		UUID stackUuid = getItemUuid(stack);
		return stackUuid != null && stackUuid.equals(trackedUuid);
	}

	@Inject(method = "dropItem(Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;", at = @At("HEAD"), cancellable = true)
	private void preventDropTrackedItem(ItemStack stack, boolean throwRandomly, boolean retainOwnership, CallbackInfoReturnable<net.minecraft.entity.ItemEntity> cir) {
		PlayerEntity self = (PlayerEntity) (Object) this;

		// 只检查有超载或冷却buff的玩家
		if (!self.hasStatusEffect(ModStatusEffects.OVERLOAD) &&
				!self.hasStatusEffect(ModStatusEffects.OVERLOAD_COOLDOWN)) {
			return;
		}

		if (isTrackedItem(self, stack)) {
			// 阻止丢弃：尝试放回背包
			if (!self.getInventory().insertStack(stack)) {
				// 如果背包满了，直接取消丢弃（物品会保留在原位置）
				cir.setReturnValue(null);
			} else {
				// 成功放回背包，取消丢弃
				cir.setReturnValue(null);
			}
		}
	}
}

