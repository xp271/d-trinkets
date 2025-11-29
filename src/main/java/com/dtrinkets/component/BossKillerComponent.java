package com.dtrinkets.component;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;

import java.util.List;

/**
 * Boss 杀手组件接口
 * 用于存储玩家击杀 Boss 的数据
 */
public interface BossKillerComponent extends Component, AutoSyncedComponent {
	
	/**
	 * 获取已击杀的 Boss 列表
	 */
	List<String> getKilledBosses();
	
	/**
	 * 添加已击杀的 Boss
	 */
	void addKilledBoss(String bossId);
	
	/**
	 * 检查是否已击杀过某个 Boss
	 */
	boolean hasKilledBoss(String bossId);
	
	/**
	 * 获取生命值加成
	 */
	double getHealthBonus();
	
	/**
	 * 设置生命值加成
	 */
	void setHealthBonus(double healthBonus);
	
	/**
	 * 获取已击杀的 Boss 数量
	 */
	int getBossCount();
}

