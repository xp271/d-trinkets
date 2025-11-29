package com.dtrinkets.item;

import com.dtrinkets.component.BossKillerComponent;
import com.dtrinkets.config.BossConfig;
import com.dtrinkets.config.ModConfig;
import com.dtrinkets.registry.ModComponents;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation;

/**
 * Boss 杀手饰品
 * 根据击杀 Boss 的数量增加玩家的最大生命值
 * 每个 Boss 只能计算一次
 * 玩家死亡后减少 50%
 */
public class BossKillerItem extends BaseTrinketItem {
	
	/**
	 * 属性修饰符 UUID
	 */
	private static final UUID HEALTH_MODIFIER_UUID = UUID.fromString("c1d2e3f4-a5b6-7890-cdef-123456789012");
	
	public BossKillerItem(Settings settings) {
		super(settings);
	}
	
	@Override
	public Multimap<EntityAttribute, EntityAttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID uuid) {
		var map = super.getModifiers(stack, slot, entity, uuid);
		
		// 只在服务器端计算
		if (entity.getWorld().isClient) {
			return map;
		}
		
		if (entity instanceof ServerPlayerEntity player) {
			// 从 Component 读取生命值加成
			BossKillerComponent component = ModComponents.BOSS_KILLER.get(player);
			double healthBonus = component.getHealthBonus();
			
			if (healthBonus > 0) {
				map.put(EntityAttributes.GENERIC_MAX_HEALTH, new EntityAttributeModifier(
						HEALTH_MODIFIER_UUID,
						"Boss Killer Health Bonus",
						healthBonus,
						Operation.ADDITION
				));
			}
		}
		
		return map;
	}
	
	@Override
	public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		if (entity instanceof ServerPlayerEntity player) {
			// 同步 Component 数据到物品 NBT（用于 tooltip 显示）
			syncComponentToItemNbt(player, stack);
		}
	}
	
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		
		// 显示描述
		Text description = Text.translatable("item.d-trinkets.boss_killer.tooltip.description")
				.setStyle(Style.EMPTY.withColor(Formatting.DARK_PURPLE).withBold(true));
		tooltip.add(description);
		
		// 显示效果说明
		Text effectText = Text.translatable("item.d-trinkets.boss_killer.tooltip.effect",
				String.valueOf(ModConfig.config.bossKiller.healthPerBoss))
				.setStyle(Style.EMPTY.withColor(Formatting.GREEN));
		tooltip.add(effectText);
		
		// 显示统计信息（从物品 NBT 读取）
		NbtCompound nbt = stack.getOrCreateNbt();
		int bossCount = nbt.contains("d-trinkets:boss_count") ? nbt.getInt("d-trinkets:boss_count") : 0;
		double healthBonus = nbt.contains("d-trinkets:health_bonus") ? nbt.getDouble("d-trinkets:health_bonus") : 0.0;
		
		// 始终显示统计信息，即使都是 0
		Text statsText = Text.translatable("item.d-trinkets.boss_killer.tooltip.stats",
				String.valueOf(bossCount),
				String.format("%.1f", healthBonus))
				.setStyle(Style.EMPTY.withColor(Formatting.AQUA));
		tooltip.add(statsText);
	}
	
	/**
	 * 从 Component 获取生命值加成
	 */
	public static double getHealthBonusFromPlayer(ServerPlayerEntity player) {
		BossKillerComponent component = ModComponents.BOSS_KILLER.get(player);
		return component.getHealthBonus();
	}
	
	/**
	 * 设置玩家生命值加成
	 */
	public static void setHealthBonusToPlayer(ServerPlayerEntity player, double healthBonus) {
		BossKillerComponent component = ModComponents.BOSS_KILLER.get(player);
		component.setHealthBonus(healthBonus);
	}
	
	/**
	 * 获取玩家已击杀的 Boss 列表
	 */
	public static List<String> getKilledBossesFromPlayer(ServerPlayerEntity player) {
		BossKillerComponent component = ModComponents.BOSS_KILLER.get(player);
		return component.getKilledBosses();
	}
	
	/**
	 * 添加已击杀的 Boss
	 */
	public static void addKilledBossToPlayer(ServerPlayerEntity player, String bossId) {
		BossKillerComponent component = ModComponents.BOSS_KILLER.get(player);
		
		// 检查是否已经击杀过
		if (!component.hasKilledBoss(bossId)) {
			component.addKilledBoss(bossId);
			
			// 更新生命值加成
			updateHealthBonus(player);
			
			// 同步到所有装备的饰品 NBT
			syncComponentToAllItems(player);
		}
	}
	
	/**
	 * 更新玩家生命值加成（根据已击杀的 Boss 数量）
	 */
	public static void updateHealthBonus(ServerPlayerEntity player) {
		BossKillerComponent component = ModComponents.BOSS_KILLER.get(player);
		int bossCount = component.getBossCount();
		double healthPerBoss = ModConfig.config.bossKiller.healthPerBoss;
		double healthBonus = bossCount * healthPerBoss;
		
		component.setHealthBonus(healthBonus);
	}
	
	/**
	 * 玩家死亡后减少 50% 生命值加成
	 */
	public static void onPlayerDeath(ServerPlayerEntity player) {
		BossKillerComponent component = ModComponents.BOSS_KILLER.get(player);
		double currentBonus = component.getHealthBonus();
		double newBonus = currentBonus * 0.5; // 减少 50%
		component.setHealthBonus(newBonus);
		
		// 同步到所有装备的饰品 NBT
		syncComponentToAllItems(player);
	}
	
	/**
	 * 同步 Component 数据到所有装备的 Boss 杀手饰品
	 */
	public static void syncComponentToAllItems(ServerPlayerEntity player) {
		dev.emi.trinkets.api.TrinketsApi.getTrinketComponent(player).ifPresent(trinketComponent -> {
			for (var pair : trinketComponent.getAllEquipped()) {
				ItemStack stack = pair.getRight();
				if (stack.getItem() instanceof BossKillerItem) {
					syncComponentToItemNbt(player, stack);
				}
			}
		});
	}
	
	/**
	 * 同步 Component 数据到物品 NBT（用于 tooltip 显示）
	 */
	private static void syncComponentToItemNbt(ServerPlayerEntity player, ItemStack stack) {
		BossKillerComponent component = ModComponents.BOSS_KILLER.get(player);
		int bossCount = component.getBossCount();
		double healthBonus = component.getHealthBonus();
		
		NbtCompound itemNbt = stack.getOrCreateNbt();
		
		// 写入物品 NBT
		itemNbt.putInt("d-trinkets:boss_count", bossCount);
		itemNbt.putDouble("d-trinkets:health_bonus", healthBonus);
	}
	
	/**
	 * 检查实体是否是 Boss
	 */
	public static boolean isBossEntity(LivingEntity entity) {
		Identifier entityId = net.minecraft.registry.Registries.ENTITY_TYPE.getId(entity.getType());
		String entityIdStr = entityId.toString();
		
		return BossConfig.isBoss(entityIdStr);
	}
}
