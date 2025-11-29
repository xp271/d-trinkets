package com.dtrinkets.event;

import com.dtrinkets.item.BossKillerItem;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Boss 杀手事件处理器
 * 监听生物死亡事件和玩家死亡事件
 */
public class BossKillerEventHandler {
	
	/**
	 * 注册事件处理器
	 */
	public static void register() {
		// 使用 ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY 来更准确地检测击杀
		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((serverWorld, entity, killed) -> {
			// 检查击杀者是否是玩家
			if (entity instanceof ServerPlayerEntity) {
				ServerPlayerEntity player = (ServerPlayerEntity) entity;
				
				// 检查被击杀的实体是否是 Boss
				if (killed instanceof LivingEntity) {
					LivingEntity livingEntity = (LivingEntity) killed;
					String entityId = net.minecraft.registry.Registries.ENTITY_TYPE.getId(livingEntity.getType()).toString();
					
					if (BossKillerItem.isBossEntity(livingEntity)) {
						// 获取 Boss ID
						String bossId = entityId;
						
						// 检查玩家是否装备了 Boss 杀手饰品
						if (hasBossKillerItem(player)) {
							// 添加已击杀的 Boss
							BossKillerItem.addKilledBossToPlayer(player, bossId);
						}
					}
				}
			}
		});
		
		// 保留 AFTER_DEATH 作为备选方案（用于非直接击杀的情况）
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			// 检查被击杀的实体是否是 Boss
			if (entity instanceof LivingEntity) {
				LivingEntity livingEntity = (LivingEntity) entity;
				String entityId = net.minecraft.registry.Registries.ENTITY_TYPE.getId(livingEntity.getType()).toString();
				
				if (BossKillerItem.isBossEntity(livingEntity)) {
					// 获取 Boss ID
					String bossId = entityId;
					
					// 检查是否是玩家击杀的
					if (damageSource.getAttacker() instanceof ServerPlayerEntity) {
						ServerPlayerEntity player = (ServerPlayerEntity) damageSource.getAttacker();
						
						// 检查玩家是否装备了 Boss 杀手饰品
						if (hasBossKillerItem(player)) {
							// 添加已击杀的 Boss
							BossKillerItem.addKilledBossToPlayer(player, bossId);
						}
					}
				}
			}
		});
		
		// 监听玩家死亡事件
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			if (entity instanceof ServerPlayerEntity player) {
				// 检查玩家是否装备了 Boss 杀手饰品
				if (hasBossKillerItem(player)) {
					// 减少 50% 生命值加成
					BossKillerItem.onPlayerDeath(player);
				}
			}
		});
	}
	
	/**
	 * 检查玩家是否装备了 Boss 杀手饰品
	 */
	private static boolean hasBossKillerItem(PlayerEntity player) {
		return dev.emi.trinkets.api.TrinketsApi.getTrinketComponent(player)
				.map(component -> {
					for (var pair : component.getAllEquipped()) {
						if (pair.getRight().getItem() instanceof BossKillerItem) {
							return true;
						}
					}
					return false;
				})
				.orElse(false);
	}
}

