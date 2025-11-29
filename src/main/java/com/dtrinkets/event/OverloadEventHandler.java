package com.dtrinkets.event;

import com.dtrinkets.component.OverloadTrackerComponent;
import com.dtrinkets.config.ModConfig;
import com.dtrinkets.registry.ModComponents;
import com.dtrinkets.registry.ModStatusEffects;
import com.dtrinkets.util.EnchantmentNbtHelper;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.UUID;

/**
 * 超载引擎事件处理器
 * 处理buff添加/移除时的附魔NBT修改
 */
public class OverloadEventHandler {

	public static void register() {
		// 监听状态效果添加
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			// 玩家重生时清理可能的残留状态
			if (newPlayer.hasStatusEffect(ModStatusEffects.OVERLOAD) ||
					newPlayer.hasStatusEffect(ModStatusEffects.OVERLOAD_COOLDOWN)) {
				ItemStack mainHand = newPlayer.getMainHandStack();
				if (!mainHand.isEmpty()) {
					EnchantmentNbtHelper.restoreEnchantments(mainHand);
				}
			}
		});

		// 使用tick事件来检查buff状态变化
		// 由于Fabric没有直接的"状态效果移除"事件，我们在每个tick检查
		// 实际实现会在OverloadEffectMixin中处理
	}

	/**
	 * 当超载buff被添加时调用
	 */
	public static void onOverloadAdded(PlayerEntity player) {
		// 已在OverloadEngineItem.onAttack中处理
	}

	/**
	 * 当超载buff被移除时调用
	 */
	public static void onOverloadRemoved(PlayerEntity player) {
		// 检查追踪的物品是否还在
		OverloadTrackerComponent component = ModComponents.OVERLOAD_TRACKER.get(player);
		if (component.hasTrackedItem()) {
			UUID trackedUuid = component.getTrackedItemUuid();
			
			// 检查物品是否在玩家身上
			if (!OverloadItemTracker.findItemInInventory(player, trackedUuid)) {
				// 找不到物品，销毁超载引擎并清除buff
				OverloadItemTracker.removeOverloadEngine(player);
				player.removeStatusEffect(ModStatusEffects.OVERLOAD_COOLDOWN);
				
				// 恢复主手物品附魔（如果还在）
				ItemStack mainHand = player.getMainHandStack();
				if (!mainHand.isEmpty()) {
					EnchantmentNbtHelper.restoreEnchantments(mainHand);
				}
				
				// 清除追踪
				component.clearTrackedItemUuid();
				return;
			}
		}

		// 通过UUID找到追踪的物品（而不是直接使用当前主手物品）
		UUID trackedUuid = component.getTrackedItemUuid();
		ItemStack trackedItem = OverloadItemTracker.findItemStackByUuid(player, trackedUuid);
		if (trackedItem == null || trackedItem.isEmpty()) {
			// 找不到追踪的物品，不应该发生（因为前面已经检查过了）
			return;
		}

		var config = ModConfig.config.overloadEngine;

		// 恢复原始附魔
		EnchantmentNbtHelper.restoreEnchantments(trackedItem);

		// 进入冷却期：降低附魔等级
		EnchantmentNbtHelper.backupEnchantments(trackedItem);
		EnchantmentNbtHelper.modifyEnchantmentLevels(trackedItem, -config.enchantPenaltyLevels);

		// 添加冷却buff
		player.addStatusEffect(new StatusEffectInstance(
				ModStatusEffects.OVERLOAD_COOLDOWN,
				config.cooldownTicks,
				0,
				false,
				false,
				true
		));
	}

	/**
	 * 当冷却buff被移除时调用
	 */
	public static void onCooldownRemoved(PlayerEntity player) {
		// 检查追踪的物品是否还在
		OverloadTrackerComponent component = ModComponents.OVERLOAD_TRACKER.get(player);
		if (component.hasTrackedItem()) {
			UUID trackedUuid = component.getTrackedItemUuid();
			
			// 检查物品是否在玩家身上
			if (!OverloadItemTracker.findItemInInventory(player, trackedUuid)) {
				// 找不到物品，销毁超载引擎
				OverloadItemTracker.removeOverloadEngine(player);
				
				// 恢复主手物品附魔（如果还在）
				ItemStack mainHand = player.getMainHandStack();
				if (!mainHand.isEmpty()) {
					EnchantmentNbtHelper.restoreEnchantments(mainHand);
				}
				
				// 清除追踪
				component.clearTrackedItemUuid();
				return;
			}
		}

		// 通过UUID找到追踪的物品（而不是直接使用当前主手物品）
		UUID trackedUuid = component.getTrackedItemUuid();
		ItemStack trackedItem = OverloadItemTracker.findItemStackByUuid(player, trackedUuid);
		if (trackedItem == null || trackedItem.isEmpty()) {
			// 找不到追踪的物品，不应该发生（因为前面已经检查过了）
			component.clearTrackedItemUuid();
			return;
		}

		// 恢复原始附魔
		EnchantmentNbtHelper.restoreEnchantments(trackedItem);
		
		// 清除追踪
		component.clearTrackedItemUuid();
	}
}

