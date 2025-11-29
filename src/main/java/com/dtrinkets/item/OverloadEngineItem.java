package com.dtrinkets.item;

import com.dtrinkets.config.ModConfig;
import com.dtrinkets.event.OverloadItemTracker;
import com.dtrinkets.registry.ModStatusEffects;
import com.dtrinkets.util.EnchantmentNbtHelper;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 超载引擎（神器）
 *
 * 效果：
 * - 攻击时有一定几率进入"超载"状态，持续时间内主手武器所有附魔等级 +X
 * - 超载期间玩家不能切换主手物品，不能右键交互
 * - 超载结束后进入冷却时间，冷却期间主手武器所有附魔等级 -Y
 * - 冷却期间同样不能切换主手物品，不能右键交互
 *
 * 数值通过 d-trinkets.json 中的 overloadEngine 配置
 */
public class OverloadEngineItem extends BaseTrinketItem {

	public OverloadEngineItem(Settings settings) {
		super(settings);
	}

	/**
	 * 在玩家造成伤害时调用，尝试触发超载。
	 */
	public static void onAttack(LivingEntity attacker) {
		if (!(attacker instanceof PlayerEntity player)) {
			return;
		}

		var opt = TrinketsApi.getTrinketComponent(player);
		if (opt.isEmpty()) return;

		var config = ModConfig.config.overloadEngine;

		// 检查是否已有buff或冷却
		if (player.hasStatusEffect(ModStatusEffects.OVERLOAD) ||
				player.hasStatusEffect(ModStatusEffects.OVERLOAD_COOLDOWN)) {
			return;
		}

		// 检查是否装备了超载引擎
		boolean hasItem = false;
		for (var entry : opt.get().getAllEquipped()) {
			if (entry.getRight().getItem() instanceof OverloadEngineItem) {
				hasItem = true;
				break;
			}
		}
		if (!hasItem) return;

		// 触发判定
		if (player.getRandom().nextDouble() <= config.triggerChance) {
			// 备份并修改主手武器附魔
			ItemStack mainHand = player.getMainHandStack();
			if (!mainHand.isEmpty()) {
				EnchantmentNbtHelper.backupEnchantments(mainHand);
				EnchantmentNbtHelper.modifyEnchantmentLevels(mainHand, config.enchantIncreaseLevels);
				
				// 保存物品UUID到Component
				OverloadItemTracker.saveItemUuid(player, mainHand);
			}

			// 添加超载buff
			player.addStatusEffect(new StatusEffectInstance(
					ModStatusEffects.OVERLOAD,
					config.buffDurationTicks,
					0,
					false,
					false,
					true
			));
		}
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);

		var cfg = ModConfig.config.overloadEngine;

		tooltip.add(Text.translatable("item.d-trinkets.overload_engine.tooltip")
				.setStyle(Style.EMPTY.withColor(Formatting.DARK_PURPLE).withBold(true)));

		tooltip.add(Text.translatable(
						"item.d-trinkets.overload_engine.effect",
						String.format("%.0f", cfg.triggerChance * 100.0),
						cfg.enchantIncreaseLevels,
						String.format("%.1f", cfg.buffDurationTicks / 20.0),
						String.format("%.1f", cfg.cooldownTicks / 20.0),
						cfg.enchantPenaltyLevels
				)
				.setStyle(Style.EMPTY.withColor(Formatting.RED)));

		tooltip.add(Text.literal("-贡献者 lovin家的卫龙")
				.setStyle(Style.EMPTY.withColor(Formatting.GOLD)));
	}
}
