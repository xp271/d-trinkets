package com.dtrinkets.item;

import dev.emi.trinkets.api.SlotReference;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 真空零点能收集器
 * 作为神器槽位饰品，减少 Hex 媒质消耗（倍率在 d-trinkets 配置中设置）。
 * 实际减耗逻辑在 d-core 的 MediaCostModifier 中实现，这里只负责展示信息。
 */
public class VacuumZeroPointCollectorItem extends BaseTrinketItem {

	public VacuumZeroPointCollectorItem(Settings settings) {
		super(settings);
	}

	@Override
	public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.onEquip(stack, slot, entity);
	}

	@Override
	public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.onUnequip(stack, slot, entity);
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);

		double percent = com.dtrinkets.config.ModConfig.config.vacuumCollector.costReductionPercent;

		// 第一行：名称说明
		Text desc = Text.translatable("item.d-trinkets.vacuum_zero_point_collector.tooltip")
				.setStyle(Style.EMPTY.withColor(Formatting.DARK_PURPLE).withBold(true));
		tooltip.add(desc);

		// 第二行：实际减耗百分比
		Text effect = Text.translatable("item.d-trinkets.vacuum_zero_point_collector.effect",
						String.format("%.1f", percent))
				.setStyle(Style.EMPTY.withColor(Formatting.GREEN));
		tooltip.add(effect);
	}
}


