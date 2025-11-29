package com.dtrinkets.item;

import com.dtrinkets.DTrinkets;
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
 * 鸡尾酒饰品
 * 效果：将玩家的所有伤害随机转换为其他伤害类型
 */
public class CocktailItem extends BaseTrinketItem {

	public CocktailItem(Settings settings) {
		super(settings);
	}

	@Override
	public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.onEquip(stack, slot, entity);
		
		// 缓存初始化已移至 CocktailEventHandler，在玩家加入世界时自动初始化
		// 这里不再需要初始化逻辑
	}

	@Override
	public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.onUnequip(stack, slot, entity);
		
		// 可以选择清除缓存，但为了性能，我们保留缓存
		// 因为其他玩家可能也在使用，而且伤害类型列表不会经常变化
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);

		Text desc = Text.translatable("item.d-trinkets.cocktail.tooltip")
				.setStyle(Style.EMPTY.withColor(Formatting.DARK_PURPLE).withBold(true));
		tooltip.add(desc);

		Text effect = Text.translatable("item.d-trinkets.cocktail.effect")
				.setStyle(Style.EMPTY.withColor(Formatting.LIGHT_PURPLE));
		tooltip.add(effect);
	}
}

