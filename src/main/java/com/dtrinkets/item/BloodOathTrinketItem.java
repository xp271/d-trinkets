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
 * 绝境血契饰品：
 * - 血量低于 50% 时，血量越低伤害越高、吸血越高（最低约 1% 时达到 +50% 伤害与最大吸血）
 * - 血量高于 50% 时，不再加伤害，并根据当前吸血值对自己造成“对称”伤害（满血时自损 5%）。
 *
 * 吸血/自伤的具体数值通过 LIFE_STEAL 属性提供：
 * - LIFE_STEAL > 0：按比例吸血
 * - LIFE_STEAL < 0：按比例自伤
 * 本饰品根据当前血量实时调整 LIFE_STEAL 的正负和大小。
 */
public class BloodOathTrinketItem extends BaseTrinketItem {

	public BloodOathTrinketItem(Settings settings) {
		super(settings);
	}

	@Override
	public Multimap<EntityAttribute, EntityAttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID uuid) {
		var map = super.getModifiers(stack, slot, entity, uuid);

		if (entity.getWorld().isClient) {
			return map;
		}

		float currentHealth = entity.getHealth();
		float maxHealth = entity.getMaxHealth();
		double maxLifeSteal = ModConfig.config.bloodOath.maxLifeStealAtLowHp;
		double maxDamageBonus = ModConfig.config.bloodOath.maxDamageBonusAtLowHp;
		if (maxHealth <= 0.0f) {
			return map;
		}

		double hpFrac = currentHealth / maxHealth;
		double lifeStealValue = 0.0;
		double damageBonusValue = 0.0;

		if (hpFrac <= 0.5) {
			// 低血量：线性从 50% -> 1% 血量放大到最大吸血（0 ~ +MAX_LIFESTEAL）
			double t = (0.5 - hpFrac) / 0.49;
			if (t < 0.0) t = 0.0;
			if (t > 1.0) t = 1.0;
			if (maxLifeSteal != 0.0) {
				lifeStealValue = maxLifeSteal * t; // 正值 -> 吸血
			}
			if (maxDamageBonus != 0.0) {
				// 额外伤害加成（例如 0.5 = +50%），同样按 t 缩放
				damageBonusValue = maxDamageBonus * t;
			}
		} else {
			// 高血量：从 50% -> 100% 线性放大到最大自伤（0 ~ -MAX_LIFESTEAL）
			double t = (hpFrac - 0.5) / 0.5;
			if (t < 0.0) t = 0.0;
			if (t > 1.0) t = 1.0;
			if (maxLifeSteal != 0.0) {
				lifeStealValue = -maxLifeSteal * t; // 负值 -> 自伤
			}
			// 高血量阶段不增加伤害
		}

		if (lifeStealValue != 0.0) {
			map.put(ModAttributes.LIFE_STEAL, new EntityAttributeModifier(
					uuid,
					"Blood Oath Lifesteal",
					lifeStealValue,
					Operation.ADDITION
			));
		}

		if (damageBonusValue != 0.0) {
			map.put(ModAttributes.ALL_DAMAGE_BONUS, new EntityAttributeModifier(
					uuid,
					"Blood Oath Low HP Damage Bonus",
					damageBonusValue,
					Operation.ADDITION
			));
		}

		return map;
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);

		Text desc = Text.translatable("item.d-trinkets.blood_oath.tooltip")
				.setStyle(Style.EMPTY.withColor(Formatting.DARK_RED).withBold(true));
		tooltip.add(desc);

		Text effect = Text.translatable("item.d-trinkets.blood_oath.effect")
				.setStyle(Style.EMPTY.withColor(Formatting.RED));
		tooltip.add(effect);

		// 贡献者署名
		Text credit = Text.literal("-贡献者 一隅清梦")
				.setStyle(Style.EMPTY.withColor(Formatting.GRAY).withItalic(true));
		tooltip.add(credit);
	}
}


