package com.dtrinkets.component;

import dev.onyxstudios.cca.api.v3.component.Component;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;

import java.util.List;

/**
 * 伤害类型缓存组件接口
 * 用于缓存从注册表获取的所有伤害类型，避免每次攻击时都遍历注册表
 */
public interface DamageTypeCacheComponent extends Component {
	
	/**
	 * 获取缓存的伤害类型列表
	 */
	List<RegistryKey<DamageType>> getCachedDamageTypes();
	
	/**
	 * 设置缓存的伤害类型列表
	 */
	void setCachedDamageTypes(List<RegistryKey<DamageType>> damageTypes);
	
	/**
	 * 检查缓存是否已初始化
	 */
	boolean isInitialized();
	
	/**
	 * 清除缓存
	 */
	void clearCache();
}

