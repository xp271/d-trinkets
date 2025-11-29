package com.dtrinkets.item;

import com.dtrinkets.config.ModConfig;
import com.dtrinkets.registry.ModAttributes;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation;

/**
 * 固定全伤害加成饰品
 * 将所有伤害增加固定数值（可配置，默认 20 点）
 */
public class ConstantPowerItem extends BaseTrinketItem {

	public ConstantPowerItem(Settings settings) {
		super(settings);
	}

	@Override
	public Multimap<EntityAttribute, EntityAttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID uuid) {
		var map = super.getModifiers(stack, slot, entity, uuid);

		// 只在服务器端计算属性
		if (entity.getWorld().isClient) {
			return map;
		}

		double damageBonus = ModConfig.config.constantPower.flatDamageBonus;
		if (damageBonus != 0.0) {
			EntityAttributeModifier modifier = new EntityAttributeModifier(
					uuid,
					"Constant fixed all damage bonus",
					damageBonus,
					Operation.ADDITION
			);
			map.put(ModAttributes.FIXED_ALL_DAMAGE_BONUS, modifier);
		}

		return map;
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);

		// 从配置读取当前固定加成数值，用于显示
		double damageBonus = ModConfig.config.constantPower.flatDamageBonus;

		// 显示描述，传入真实数值
		Text description = Text.translatable("item.d-trinkets.constant_power.tooltip",
						String.format("%.1f", damageBonus))
				.setStyle(Style.EMPTY.withColor(Formatting.DARK_PURPLE).withBold(true));
		tooltip.add(description);
	}
}


