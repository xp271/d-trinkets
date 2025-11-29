package com.dtrinkets.registry;

import com.dtrinkets.DTrinkets;
import com.dtrinkets.component.BossKillerComponent;
import com.dtrinkets.component.BossKillerComponentImpl;
import com.dtrinkets.component.DamageTypeCacheComponent;
import com.dtrinkets.component.DamageTypeCacheComponentImpl;
import com.dtrinkets.component.OverloadTrackerComponent;
import com.dtrinkets.component.OverloadTrackerComponentImpl;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import dev.onyxstudios.cca.api.v3.entity.RespawnCopyStrategy;
import net.minecraft.util.Identifier;

/**
 * 注册 Cardinal Components
 */
public class ModComponents implements EntityComponentInitializer {
	
	public static final ComponentKey<BossKillerComponent> BOSS_KILLER = ComponentRegistry.getOrCreate(
			Identifier.of(DTrinkets.MOD_ID, "boss_killer"),
			BossKillerComponent.class
	);
	
	public static final ComponentKey<OverloadTrackerComponent> OVERLOAD_TRACKER = ComponentRegistry.getOrCreate(
			Identifier.of(DTrinkets.MOD_ID, "overload_tracker"),
			OverloadTrackerComponent.class
	);
	
	public static final ComponentKey<DamageTypeCacheComponent> DAMAGE_TYPE_CACHE = ComponentRegistry.getOrCreate(
			Identifier.of(DTrinkets.MOD_ID, "damage_type_cache"),
			DamageTypeCacheComponent.class
	);
	
	@Override
	public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
		// 为玩家注册 Boss 杀手组件
		registry.registerForPlayers(
				BOSS_KILLER,
				BossKillerComponentImpl::new,
				RespawnCopyStrategy.ALWAYS_COPY // 玩家重生时复制数据
		);
		
		// 为玩家注册超载追踪组件
		registry.registerForPlayers(
				OVERLOAD_TRACKER,
				OverloadTrackerComponentImpl::new,
				RespawnCopyStrategy.NEVER_COPY // 重生时不复制，因为超载状态不应该保留
		);
		
		// 为玩家注册伤害类型缓存组件
		registry.registerForPlayers(
				DAMAGE_TYPE_CACHE,
				DamageTypeCacheComponentImpl::new,
				RespawnCopyStrategy.ALWAYS_COPY // 重生时保留缓存
		);
	}
}

