package com.dtrinkets.component;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.List;

/**
 * Boss 杀手组件实现
 */
public class BossKillerComponentImpl implements BossKillerComponent {
	
	private final PlayerEntity player;
	private final List<String> killedBosses = new ArrayList<>();
	private double healthBonus = 0.0;
	
	public BossKillerComponentImpl(PlayerEntity player) {
		this.player = player;
	}
	
	@Override
	public List<String> getKilledBosses() {
		return new ArrayList<>(killedBosses);
	}
	
	@Override
	public void addKilledBoss(String bossId) {
		if (!killedBosses.contains(bossId)) {
			killedBosses.add(bossId);
			markDirty();
		}
	}
	
	@Override
	public boolean hasKilledBoss(String bossId) {
		return killedBosses.contains(bossId);
	}
	
	@Override
	public double getHealthBonus() {
		return healthBonus;
	}
	
	@Override
	public void setHealthBonus(double healthBonus) {
		this.healthBonus = healthBonus;
		markDirty();
	}
	
	@Override
	public int getBossCount() {
		return killedBosses.size();
	}
	
	@Override
	public void readFromNbt(NbtCompound tag) {
		killedBosses.clear();
		if (tag.contains("killed_bosses", 9)) { // 9 = NBT_LIST
			NbtList list = tag.getList("killed_bosses", 8); // 8 = NBT_STRING
			for (int i = 0; i < list.size(); i++) {
				killedBosses.add(list.getString(i));
			}
		}
		healthBonus = tag.getDouble("health_bonus");
	}
	
	@Override
	public void writeToNbt(NbtCompound tag) {
		NbtList list = new NbtList();
		for (String bossId : killedBosses) {
			list.add(NbtString.of(bossId));
		}
		tag.put("killed_bosses", list);
		tag.putDouble("health_bonus", healthBonus);
	}
	
	private void markDirty() {
		// AutoSyncedComponent 会自动处理同步
		// 组件数据会在写入 NBT 时自动同步到客户端
	}
}

