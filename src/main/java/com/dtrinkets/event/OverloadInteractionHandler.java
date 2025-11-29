package com.dtrinkets.event;

import com.dtrinkets.registry.ModStatusEffects;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

/**
 * 阻止超载/冷却期间的右键交互
 */
public class OverloadInteractionHandler {

	public static void register() {
		// 阻止使用物品（右键使用物品）
		UseItemCallback.EVENT.register((player, world, hand) -> {
			if (hand == Hand.MAIN_HAND &&
					(player.hasStatusEffect(ModStatusEffects.OVERLOAD) ||
							player.hasStatusEffect(ModStatusEffects.OVERLOAD_COOLDOWN))) {
				// 阻止右键使用物品
				return TypedActionResult.fail(player.getStackInHand(hand));
			}
			return TypedActionResult.pass(player.getStackInHand(hand));
		});

		// 阻止与方块交互（右键点击方块）
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			if (hand == Hand.MAIN_HAND &&
					(player.hasStatusEffect(ModStatusEffects.OVERLOAD) ||
							player.hasStatusEffect(ModStatusEffects.OVERLOAD_COOLDOWN))) {
				// 阻止右键交互方块
				return ActionResult.FAIL;
			}
			return ActionResult.PASS;
		});
	}
}

