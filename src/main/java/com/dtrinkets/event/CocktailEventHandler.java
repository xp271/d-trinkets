package com.dtrinkets.event;

import com.dtrinkets.DTrinkets;
import com.dtrinkets.component.DamageTypeCacheComponent;
import com.dtrinkets.config.ModConfig;
import com.dtrinkets.registry.ModComponents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 鸡尾酒饰品事件处理器
 * 在玩家加入世界时初始化伤害类型缓存
 */
public class CocktailEventHandler {

	public static void register() {
		// 当玩家加入服务器时（首次加入世界）
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.player;
			// 延迟初始化，确保玩家完全加载
			// 强制重新初始化，确保使用最新的配置
			server.execute(() -> {
				initializeDamageTypeCache(player, true);
			});
		});

		// 当玩家从旧实体复制数据时（重生、维度切换等）
		ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			// 只在服务端处理
			if (newPlayer.getWorld().isClient) {
				return;
			}

			// 强制重新初始化，确保使用最新的配置
			initializeDamageTypeCache(newPlayer, true);
		});
	}

	/**
	 * 初始化玩家的伤害类型缓存（不强制重新初始化）
	 */
	public static void initializeDamageTypeCache(PlayerEntity player) {
		initializeDamageTypeCache(player, false);
	}

	/**
	 * 初始化玩家的伤害类型缓存
	 * @param forceReinit 是否强制重新初始化（即使缓存已存在）
	 */
	public static void initializeDamageTypeCache(PlayerEntity player, boolean forceReinit) {
		if (player.getWorld().isClient) {
			return;
		}

		DamageTypeCacheComponent cache = ModComponents.DAMAGE_TYPE_CACHE.get(player);
		
		// 如果缓存已初始化且不强制重新初始化，跳过
		if (cache.isInitialized() && !forceReinit) {
			return;
		}

		// 如果强制重新初始化，先清除旧缓存
		if (forceReinit && cache.isInitialized()) {
			cache.clearCache();
		}

		// 获取黑名单配置
		Set<String> blacklist = new HashSet<>(ModConfig.config.cocktail.damageTypeBlacklist);

		// 从注册表获取所有伤害类型，排除黑名单中的类型
		List<RegistryKey<DamageType>> availableDamageTypes = new ArrayList<>();
		Registry<DamageType> damageTypeRegistry =
				player.getWorld().getRegistryManager().get(RegistryKeys.DAMAGE_TYPE);

		for (RegistryKey<DamageType> key : damageTypeRegistry.getKeys()) {
			String damageTypeId = key.getValue().toString();
			// 检查是否在黑名单中
			if (!blacklist.contains(damageTypeId)) {
				availableDamageTypes.add(key);
			}
		}

		cache.setCachedDamageTypes(availableDamageTypes);
	}
}

