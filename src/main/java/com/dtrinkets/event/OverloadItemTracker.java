package com.dtrinkets.event;

import com.dtrinkets.component.OverloadTrackerComponent;
import com.dtrinkets.item.OverloadEngineItem;
import com.dtrinkets.registry.ModComponents;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

import java.util.UUID;

/**
 * 超载物品追踪器
 * 管理追踪物品的UUID，并提供检查物品是否在玩家身上的方法
 */
public class OverloadItemTracker {

	private static final String ITEM_UUID_KEY = "d-trinkets:item_uuid";

	/**
	 * 确保物品有UUID，如果没有则生成一个
	 */
	public static UUID getOrCreateItemUuid(ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}

		NbtCompound nbt = stack.getOrCreateNbt();
		if (nbt.containsUuid(ITEM_UUID_KEY)) {
			return nbt.getUuid(ITEM_UUID_KEY);
		}

		UUID uuid = UUID.randomUUID();
		nbt.putUuid(ITEM_UUID_KEY, uuid);
		return uuid;
	}

	/**
	 * 获取物品UUID（如果存在）
	 */
	public static UUID getItemUuid(ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}

		NbtCompound nbt = stack.getNbt();
		if (nbt != null && nbt.containsUuid(ITEM_UUID_KEY)) {
			return nbt.getUuid(ITEM_UUID_KEY);
		}

		return null;
	}

	/**
	 * 在buff开始时保存物品UUID
	 */
	public static void saveItemUuid(PlayerEntity player, ItemStack mainHand) {
		if (mainHand.isEmpty()) {
			return;
		}

		UUID uuid = getOrCreateItemUuid(mainHand);
		OverloadTrackerComponent component = ModComponents.OVERLOAD_TRACKER.get(player);
		component.setTrackedItemUuid(uuid);
	}

	/**
	 * 搜索物品是否在玩家身上（快捷栏或背包）
	 */
	public static boolean findItemInInventory(PlayerEntity player, UUID targetUuid) {
		return findItemStackByUuid(player, targetUuid) != null;
	}

	/**
	 * 通过UUID找到物品的ItemStack（如果存在）
	 */
	public static ItemStack findItemStackByUuid(PlayerEntity player, UUID targetUuid) {
		if (targetUuid == null) {
			return null;
		}

		// 检查快捷栏（0-8）
		for (int i = 0; i < 9; i++) {
			ItemStack stack = player.getInventory().getStack(i);
			UUID uuid = getItemUuid(stack);
			if (uuid != null && uuid.equals(targetUuid)) {
				return stack;
			}
		}

		// 检查背包（9-35）
		for (int i = 9; i < 36; i++) {
			ItemStack stack = player.getInventory().getStack(i);
			UUID uuid = getItemUuid(stack);
			if (uuid != null && uuid.equals(targetUuid)) {
				return stack;
			}
		}

		// 检查副手
		ItemStack offHand = player.getOffHandStack();
		UUID offHandUuid = getItemUuid(offHand);
		if (offHandUuid != null && offHandUuid.equals(targetUuid)) {
			return offHand;
		}

		return null;
	}

	/**
	 * 销毁超载引擎饰品
	 */
	public static void removeOverloadEngine(PlayerEntity player) {
		var opt = TrinketsApi.getTrinketComponent(player);
		if (opt.isEmpty()) return;

		var component = opt.get();
		// 遍历所有已装备的饰品
		for (var entry : component.getAllEquipped()) {
			var slotRef = entry.getLeft();
			var stack = entry.getRight();
			if (stack.getItem() instanceof OverloadEngineItem) {
				// 移除饰品：直接操作slotRef的inventory
				slotRef.inventory().setStack(slotRef.index(), ItemStack.EMPTY);
			}
		}
	}

	public static void register() {
		// 不再需要tick检查，检查逻辑移到buff结束时
	}
}

