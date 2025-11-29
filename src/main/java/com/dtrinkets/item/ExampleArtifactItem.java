package com.dtrinkets.item;

import com.dtrinkets.config.ModConfig;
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
 * 示例神器饰品
 * 这是一个模板饰品，展示如何创建一个具有属性加成的饰品
 */
public class ExampleArtifactItem extends BaseTrinketItem {
	
	public ExampleArtifactItem(Settings settings) {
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
	public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.tick(stack, slot, entity);
		
		// 每 tick 执行的效果
		// 根据配置恢复生命值
		int healInterval = ModConfig.config.exampleArtifact.healInterval;
		if (entity.getWorld().getTime() % healInterval == 0 && entity.getHealth() < entity.getMaxHealth()) {
			entity.heal(ModConfig.config.exampleArtifact.healthPerSecond);
		}
	}
	
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		
		// 显示自定义提示
		Text customTooltip = Text.translatable("item.d-trinkets.example_artifact.custom_tooltip")
				.setStyle(Style.EMPTY.withColor(Formatting.DARK_PURPLE).withBold(true));
		tooltip.add(customTooltip);
		
		// 显示恢复生命值效果
		float healthPerSecond = ModConfig.config.exampleArtifact.healthPerSecond;
		Text effect = Text.translatable("item.d-trinkets.example_artifact.effect", 
				String.format("%.1f", healthPerSecond))
				.setStyle(Style.EMPTY.withColor(Formatting.GREEN));
		tooltip.add(effect);
	}
}

