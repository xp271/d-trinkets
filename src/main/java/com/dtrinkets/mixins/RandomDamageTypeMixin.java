package com.dtrinkets.mixins;

import com.dtrinkets.DTrinkets;
import com.dtrinkets.component.DamageTypeCacheComponent;
import com.dtrinkets.item.CocktailItem;
import com.dtrinkets.registry.ModComponents;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

/**
 * Mixin 用于拦截伤害源并随机替换伤害类型
 * 当玩家装备了鸡尾酒饰品时，将所有伤害转换为随机伤害类型
 */
@Mixin(LivingEntity.class)
public class RandomDamageTypeMixin {

	// 方案1：ThreadLocal 标记，防止同一调用栈中的重复处理
	private static final ThreadLocal<Boolean> COCKTAIL_PROCESSING = ThreadLocal.withInitial(() -> false);

	// 方案4：存储当前正在处理的攻击者，防止反弹伤害导致的循环
	private static final ThreadLocal<Entity> PROCESSING_ATTACKER = ThreadLocal.withInitial(() -> null);

	@ModifyVariable(method = "damage", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private DamageSource modifyDamageSource(DamageSource source) {
		// 方案1：如果正在处理，直接返回（防止递归）
		if (COCKTAIL_PROCESSING.get()) {
			return source;
		}

		// 获取攻击者
		Entity attacker = source.getAttacker();
		if (!(attacker instanceof PlayerEntity player)) {
			return source; // 不是玩家攻击，不处理
		}

		// 方案4：如果攻击者正在被处理，跳过（可能是反弹伤害导致的循环）
		Entity currentProcessing = PROCESSING_ATTACKER.get();
		if (currentProcessing != null && currentProcessing == attacker) {
			return source;
		}

		// 检查是否装备了鸡尾酒饰品
		var opt = TrinketsApi.getTrinketComponent(player);
		if (opt.isEmpty()) {
			return source;
		}

		boolean hasCocktail = false;
		for (var entry : opt.get().getAllEquipped()) {
			if (entry.getRight().getItem() instanceof CocktailItem) {
				hasCocktail = true;
				break;
			}
		}

		if (!hasCocktail) {
			return source;
		}

		// 获取世界和注册表
		World world = player.getWorld();
		if (world.isClient) {
			return source; // 客户端不处理
		}

		// 从 Component 缓存获取伤害类型列表（性能优化）
		DamageTypeCacheComponent cache = ModComponents.DAMAGE_TYPE_CACHE.get(player);
		List<RegistryKey<DamageType>> availableDamageTypes;
		
		if (cache.isInitialized()) {
			// 使用缓存的伤害类型列表
			availableDamageTypes = cache.getCachedDamageTypes();
		} else {
			// 如果缓存未初始化，则从注册表获取并缓存（备用方案）
			DTrinkets.LOGGER.warn("[Cocktail] 缓存未初始化，从注册表获取伤害类型（这不应该发生）");
			availableDamageTypes = new ArrayList<>();
			Registry<DamageType> damageTypeRegistry = world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE);
			for (RegistryKey<DamageType> key : damageTypeRegistry.getKeys()) {
				availableDamageTypes.add(key);
			}
			cache.setCachedDamageTypes(availableDamageTypes);
		}

		if (availableDamageTypes.isEmpty()) {
			DTrinkets.LOGGER.warn("[Cocktail] 未找到任何伤害类型，无法转换");
			return source;
		}

		// 随机选择一个伤害类型
		Random random = player.getRandom();
		int randomIndex = random.nextInt(availableDamageTypes.size());
		RegistryKey<DamageType> randomDamageType = availableDamageTypes.get(randomIndex);

		// 方案1+4：设置标记和攻击者，防止递归和循环
		try {
			COCKTAIL_PROCESSING.set(true);
			PROCESSING_ATTACKER.set(attacker);

			// 创建新的伤害源，保持攻击者信息
			Registry<DamageType> damageTypeRegistry = world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE);
			DamageSource newSource = new DamageSource(damageTypeRegistry.entryOf(randomDamageType), attacker);

			return newSource;
		} catch (Exception e) {
			DTrinkets.LOGGER.error("[Cocktail] 创建新伤害源时发生异常", e);
			return source;
		} finally {
			// 方案1+4：确保在返回前清除标记，即使发生异常也不会导致死锁
			COCKTAIL_PROCESSING.set(false);
			PROCESSING_ATTACKER.set(null);
		}
	}
}

