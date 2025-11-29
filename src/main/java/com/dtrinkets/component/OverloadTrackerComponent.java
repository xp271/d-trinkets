package com.dtrinkets.component;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;

import java.util.UUID;

/**
 * 超载追踪组件接口
 * 用于存储超载buff开始时主手物品的UUID
 */
public interface OverloadTrackerComponent extends Component, AutoSyncedComponent {
	
	/**
	 * 获取追踪的物品UUID
	 */
	UUID getTrackedItemUuid();
	
	/**
	 * 设置追踪的物品UUID
	 */
	void setTrackedItemUuid(UUID uuid);
	
	/**
	 * 清除追踪的UUID
	 */
	void clearTrackedItemUuid();
	
	/**
	 * 检查是否有追踪的物品
	 */
	boolean hasTrackedItem();
}

