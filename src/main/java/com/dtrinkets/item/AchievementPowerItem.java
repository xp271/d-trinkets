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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation;

/**
 * 成就之力饰品
 * 每完成一个成就增加一定百分比的所有伤害（可配置）
 */
public class AchievementPowerItem extends BaseTrinketItem {
	
	/**
	 * 玩家 NBT 中存储成就数量的键
	 */
	public static final String PLAYER_NBT_KEY_ACHIEVEMENT_COUNT = "d-trinkets:achievement_count";
	
	/**
	 * 物品 NBT 中存储绑定玩家 UUID 的键
	 */
	private static final String ITEM_NBT_KEY_OWNER_UUID = "d-trinkets:owner_uuid";
	
	/**
	 * 物品 NBT 中存储绑定玩家名字的键
	 */
	private static final String ITEM_NBT_KEY_OWNER_NAME = "d-trinkets:owner_name";
	
	public AchievementPowerItem(Settings settings) {
		super(settings);
	}
	
	/**
	 * 从玩家 NBT 获取成就数量
	 * 如果不存在，返回 0（会在成就完成时自动创建）
	 * 注意：老存档的初始化在 ServerPlayerEntityPersistentDataMixin.onReadCustomDataFromNbt 中进行
	 */
	public static int getAchievementCountFromPlayer(ServerPlayerEntity player) {
		NbtCompound playerNbt = getPlayerNbt(player);
		return playerNbt.getInt(PLAYER_NBT_KEY_ACHIEVEMENT_COUNT);
	}
	
	/**
	 * 设置玩家 NBT 中的成就数量
	 */
	public static void setAchievementCountToPlayer(ServerPlayerEntity player, int count) {
		NbtCompound playerNbt = getPlayerNbt(player);
		playerNbt.putInt(PLAYER_NBT_KEY_ACHIEVEMENT_COUNT, count);
	}
	
	/**
	 * 增加玩家的成就数量（在成就完成时调用）
	 */
	public static void incrementAchievementCountForPlayer(ServerPlayerEntity player) {
		int currentCount = getAchievementCountFromPlayer(player);
		setAchievementCountToPlayer(player, currentCount + 1);
		// 同步到所有装备的饰品 NBT
		syncPlayerNbtToAllItems(player);
	}
	
	/**
	 * 同步玩家 NBT 到所有装备的成就之力饰品 NBT
	 */
	public static void syncPlayerNbtToAllItems(ServerPlayerEntity player) {
		int achievementCount = getAchievementCountFromPlayer(player);
		dev.emi.trinkets.api.TrinketsApi.getTrinketComponent(player).ifPresent(trinketComponent -> {
			trinketComponent.forEach((slotReference, itemStack) -> {
				if (itemStack.getItem() instanceof AchievementPowerItem) {
					itemStack.getOrCreateNbt().putInt("achievement_count", achievementCount);
				}
			});
		});
	}
	
	/**
	 * 获取玩家的 NBT（通过 Mixin 访问）
	 * 如果 Mixin 的 NBT 容器为空，尝试从玩家的实际 NBT 中读取（用于重生后的兼容性）
	 */
	private static NbtCompound getPlayerNbt(ServerPlayerEntity player) {
		if (player instanceof com.dtrinkets.api.ServerPlayerEntityNbtAccessor accessor) {
			NbtCompound playerNbt = accessor.dTrinkets$getPlayerNbt();
			if (playerNbt.isEmpty() || !playerNbt.contains(PLAYER_NBT_KEY_ACHIEVEMENT_COUNT)) {
				initializeAchievementCountIfNeeded(player, playerNbt);
			}
			return playerNbt;
		}
		return new NbtCompound();
	}
	
	/**
	 * 如果需要，初始化成就数量
	 */
	private static void initializeAchievementCountIfNeeded(ServerPlayerEntity player, NbtCompound playerNbt) {
		int count = 0;
		var advancementTracker = player.getAdvancementTracker();
		if (player.getServer() != null) {
			for (var advancement : player.getServer().getAdvancementLoader().getAdvancements()) {
				if (advancementTracker.getProgress(advancement).isDone()) {
					count++;
				}
			}
		}
		playerNbt.putInt(PLAYER_NBT_KEY_ACHIEVEMENT_COUNT, count);
	}
	
	/**
	 * 获取玩家当前完成的成就数量（从玩家 NBT 读取）
	 */
	private int getCurrentAchievementCount(LivingEntity entity) {
		if (entity instanceof ServerPlayerEntity player) {
			return getAchievementCountFromPlayer(player);
		}
		return 0;
	}
	
	@Override
	public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.onEquip(stack, slot, entity);
		
		// 只在服务器端执行绑定逻辑
		if (entity.getWorld().isClient) {
			return;
		}
		
		if (entity instanceof ServerPlayerEntity player) {
			NbtCompound itemNbt = stack.getOrCreateNbt();
			
			// 如果物品已绑定，检查 UUID 是否匹配
			if (itemNbt.contains(ITEM_NBT_KEY_OWNER_UUID)) {
				UUID ownerUuid = itemNbt.getUuid(ITEM_NBT_KEY_OWNER_UUID);
				UUID playerUuid = player.getUuid();
				
				// 如果 UUID 不匹配，立即脱下物品
				if (!playerUuid.equals(ownerUuid)) {
					com.dtrinkets.DTrinkets.LOGGER.info("onEquip: UUID不匹配，脱下物品。玩家: {}, 玩家UUID: {}, 物品绑定UUID: {}", 
						player.getName().getString(), playerUuid, ownerUuid);
					
					// 脱下物品：将槽位设置为空
					slot.inventory().setStack(slot.index(), ItemStack.EMPTY);
					
					// 尝试将物品放入玩家背包
					if (!player.getInventory().insertStack(stack)) {
						// 如果背包满了，掉落物品
						player.dropItem(stack, false);
					}
					
					return; // 不继续执行后续逻辑
				}
			}
			
			// 第一次装备时，保存玩家 UUID 和名字
			if (!itemNbt.contains(ITEM_NBT_KEY_OWNER_UUID)) {
				itemNbt.putUuid(ITEM_NBT_KEY_OWNER_UUID, player.getUuid());
				itemNbt.putString(ITEM_NBT_KEY_OWNER_NAME, player.getName().getString());
				com.dtrinkets.DTrinkets.LOGGER.info("onEquip: 玩家 {} 首次装备成就之力饰品，绑定 UUID: {}", 
					player.getName().getString(), player.getUuid());
			} else {
				// 如果已绑定，更新玩家名字（玩家可能改名了）
				itemNbt.putString(ITEM_NBT_KEY_OWNER_NAME, player.getName().getString());
			}
			
			NbtCompound playerNbt = getPlayerNbt(player);
			
			// 如果玩家 NBT 为空，尝试从物品 NBT 同步
			if (!playerNbt.contains(PLAYER_NBT_KEY_ACHIEVEMENT_COUNT)) {
				if (stack.hasNbt() && stack.getNbt().contains("achievement_count")) {
					playerNbt.putInt(PLAYER_NBT_KEY_ACHIEVEMENT_COUNT, stack.getNbt().getInt("achievement_count"));
				} else {
					initializeAchievementCountIfNeeded(player, playerNbt);
				}
			}
			
			// 同步玩家 NBT 到物品 NBT
			int achievementCount = getAchievementCountFromPlayer(player);
			itemNbt.putInt("achievement_count", achievementCount);
		}
	}
	
	@Override
	public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.tick(stack, slot, entity);
	}
	
	@Override
	public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		super.onUnequip(stack, slot, entity);
	}
	
	@Override
	public boolean canEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
		if (!super.canEquip(stack, slot, entity)) {
			return false;
		}
		
		// 如果不是玩家实体，不允许装备
		if (!(entity instanceof net.minecraft.entity.player.PlayerEntity)) {
			return false;
		}
		
		// UUID 检查逻辑已移到 onEquip 中，这里只做基本检查
		// 允许所有玩家尝试装备，实际的绑定检查在 onEquip 中进行
		return true;
	}
	
	/**
	 * 计算伤害加成
	 */
	private double calculateDamageBonus(int achievementCount) {
		return achievementCount * ModConfig.config.achievementPower.damagePerAchievement;
	}
	
	/**
	 * 获取每个成就的伤害加成百分比（用于显示）
	 */
	private double getDamagePerAchievementPercent() {
		return ModConfig.config.achievementPower.damagePerAchievement * 100;
	}
	
	@Override
	public Multimap<EntityAttribute, EntityAttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID uuid) {
		var map = super.getModifiers(stack, slot, entity, uuid);
		
		// 只在服务器端计算属性（客户端不需要）
		if (entity.getWorld().isClient) {
			com.dtrinkets.DTrinkets.LOGGER.debug("getModifiers: 客户端，返回空map");
			return map;
		}
		
		// 优先从物品 NBT 读取成就数量
		int achievementCount = 0;
		if (stack.hasNbt() && stack.getNbt().contains("achievement_count")) {
			achievementCount = stack.getNbt().getInt("achievement_count");
			com.dtrinkets.DTrinkets.LOGGER.debug("getModifiers: 从物品NBT读取成就数量: {}", achievementCount);
		} else if (entity instanceof ServerPlayerEntity player) {
			// 如果物品 NBT 没有数据，从玩家 NBT 读取
			achievementCount = getCurrentAchievementCount(player);
			com.dtrinkets.DTrinkets.LOGGER.info("getModifiers: 从玩家NBT读取成就数量: {}, 玩家: {}", 
				achievementCount, player.getName().getString());
			if (achievementCount > 0) {
				stack.getOrCreateNbt().putInt("achievement_count", achievementCount);
			}
		}
		
		// 应用伤害加成
		if (achievementCount > 0) {
			double damageBonus = calculateDamageBonus(achievementCount);
			EntityAttributeModifier modifier = new EntityAttributeModifier(
					uuid,
					"成就之力所有伤害加成",
					damageBonus,
					Operation.ADDITION
			);
			map.put(ModAttributes.ALL_DAMAGE_BONUS, modifier);
			com.dtrinkets.DTrinkets.LOGGER.info("getModifiers: 应用伤害加成。成就数量: {}, 伤害加成: {}, 属性: {}", 
				achievementCount, damageBonus, ModAttributes.ALL_DAMAGE_BONUS.getTranslationKey());
		} else {
			com.dtrinkets.DTrinkets.LOGGER.warn("getModifiers: 成就数量为0，不应用伤害加成");
		}
		
		return map;
	}
	
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		
		// 从物品 NBT 读取成就数量（服务器端会定期同步）
		// 这样客户端和服务器端都可以显示正确的数值
		int achievementCount = 0;
		if (stack.hasNbt() && stack.getNbt().contains("achievement_count")) {
			achievementCount = stack.getNbt().getInt("achievement_count");
		} else if (world != null && !world.isClient && world.getServer() != null) {
			// 服务器端：如果物品 NBT 中没有，尝试从玩家获取（用于首次显示）
			// 遍历所有在线玩家，找到装备了这个物品的玩家
			for (var player : world.getServer().getPlayerManager().getPlayerList()) {
				if (player.getWorld() == world) {
					// 检查玩家是否装备了这个物品
					final int[] foundCount = {0};
					dev.emi.trinkets.api.TrinketsApi.getTrinketComponent(player).ifPresent(trinketComponent -> {
						trinketComponent.forEach((slotReference, itemStack) -> {
							if (itemStack == stack) {
								foundCount[0] = getAchievementCountFromPlayer(player);
								// 同步到物品 NBT
								stack.getOrCreateNbt().putInt("achievement_count", foundCount[0]);
							}
						});
					});
					if (foundCount[0] > 0) {
						achievementCount = foundCount[0];
						break;
					}
				}
			}
		}
		double damageBonus = calculateDamageBonus(achievementCount) * 100; // 转换为百分比显示
		
		// 显示绑定玩家信息
		String ownerName = " ";
		if (stack.hasNbt() && stack.getNbt().contains(ITEM_NBT_KEY_OWNER_UUID)) {
			// 优先从物品 NBT 读取玩家名字（服务器端会同步）
			if (stack.getNbt().contains(ITEM_NBT_KEY_OWNER_NAME)) {
				ownerName = stack.getNbt().getString(ITEM_NBT_KEY_OWNER_NAME);
			} else {
				// 如果 NBT 中没有名字，尝试从 UUID 获取（服务器端）
				UUID ownerUuid = stack.getNbt().getUuid(ITEM_NBT_KEY_OWNER_UUID);
				String nameFromUuid = getPlayerNameFromUuid(world, ownerUuid);
				if (nameFromUuid != null) {
					ownerName = nameFromUuid;
					// 更新物品 NBT（服务器端）
					if (world != null && !world.isClient) {
						stack.getNbt().putString(ITEM_NBT_KEY_OWNER_NAME, nameFromUuid);
					}
				}
			}
		}
		
		Text ownerText = Text.translatable("item.d-trinkets.achievement_power.tooltip.owner", ownerName)
				.setStyle(Style.EMPTY.withColor(Formatting.GOLD).withBold(true));
		tooltip.add(ownerText);
		
		// 显示描述文本（第一行）- 使用金色显示并加粗
		Text description = Text.translatable("item.d-trinkets.achievement_power.tooltip.description")
				.setStyle(Style.EMPTY.withColor(Formatting.GOLD).withBold(true).withItalic(true));
		tooltip.add(description);
		
		// 显示伤害加成（第二行）- 使用绿色显示数值
		// 传递两个参数：当前成就数量和当前总加成百分比
		Text bonus = Text.translatable("item.d-trinkets.achievement_power.tooltip.bonus", 
				String.valueOf(achievementCount),
				String.format("%.1f", damageBonus))
				.setStyle(Style.EMPTY.withColor(Formatting.GREEN));
		tooltip.add(bonus);
	}
	
	/**
	 * 从 UUID 获取玩家名字
	 */
	private String getPlayerNameFromUuid(@Nullable World world, UUID uuid) {
		if (world == null || world.isClient) {
			return null;
		}
		
		MinecraftServer server = world.getServer();
		if (server == null) {
			return null;
		}
		
		// 从在线玩家中查找
		ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
		if (player != null) {
			return player.getName().getString();
		}
		
		// 如果玩家不在线，返回 null（不显示名字）
		return null;
	}
}

