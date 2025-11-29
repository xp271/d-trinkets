package com.dtrinkets.item;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketItem;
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
	 */
	@Override
	public boolean canEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		// 可以在这里添加装备条件检查
		// 例如：检查玩家等级、检查其他装备等
		return true;
	}
}

