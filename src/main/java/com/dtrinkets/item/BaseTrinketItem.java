package com.dtrinkets.item;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketItem;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

/**
 * 基础饰品物品类
 * 所有饰品物品都应该继承此类或使用 TrinketItem
 */
public class BaseTrinketItem extends TrinketItem implements Trinket {
	
	public BaseTrinketItem(Settings settings) {
		// 设置最大堆叠数量为 1，使所有饰品不可堆叠
		super(settings.maxCount(1));
	}
	
	/**
	 * 当饰品被装备时调用
	 */
	@Override
	public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		// 可以在这里添加装备时的逻辑
		// 例如：播放音效、应用效果等
	}
	
	/**
	 * 当饰品被卸下时调用
	 */
	@Override
	public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		// 可以在这里添加卸下时的逻辑
		// 例如：移除效果等
	}
	
	/**
	 * 每 tick 调用（当饰品被装备时）
	 */
	@Override
	public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
		// 可以在这里添加持续效果
		// 例如：每 tick 恢复生命值、增加属性等
	}
	
	/**
	 * 是否可以装备该饰品
	 * 限制：每个饰品类型只能同时装备一个
	 */
	@Override
	public boolean canEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		// 检查是否已经装备了相同类型的饰品
		var opt = TrinketsApi.getTrinketComponent(entity);
		if (opt.isPresent()) {
			// 遍历所有已装备的饰品
			for (var entry : opt.get().getAllEquipped()) {
				ItemStack equippedStack = entry.getRight();
				// 跳过当前正在装备的槽位（允许替换）
				if (entry.getLeft().equals(slot)) {
					continue;
				}
				// 检查是否已经装备了相同类型的饰品
				if (equippedStack.getItem() == this) {
					return false; // 已经装备了相同类型的饰品，不允许重复装备
				}
			}
		}
		return true;
	}
}

