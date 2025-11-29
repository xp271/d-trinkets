package com.dtrinkets.component;

import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * 伤害类型缓存组件实现
 */
public class DamageTypeCacheComponentImpl implements DamageTypeCacheComponent {
	
	private final PlayerEntity player;
	private List<RegistryKey<DamageType>> cachedDamageTypes = null;
	
	public DamageTypeCacheComponentImpl(PlayerEntity player) {
		this.player = player;
	}
	
	@Override
	public List<RegistryKey<DamageType>> getCachedDamageTypes() {
		return cachedDamageTypes != null ? cachedDamageTypes : new ArrayList<>();
	}
	
	@Override
	public void setCachedDamageTypes(List<RegistryKey<DamageType>> damageTypes) {
		this.cachedDamageTypes = damageTypes != null ? new ArrayList<>(damageTypes) : null;
		markDirty();
	}
	
	@Override
	public boolean isInitialized() {
		return cachedDamageTypes != null && !cachedDamageTypes.isEmpty();
	}
	
	@Override
	public void clearCache() {
		this.cachedDamageTypes = null;
		markDirty();
	}
	
	@Override
	public void readFromNbt(NbtCompound tag) {
		if (tag.contains("cached_damage_types", 9)) { // 9 = NBT_LIST
			NbtList list = tag.getList("cached_damage_types", 8); // 8 = NBT_STRING
			cachedDamageTypes = new ArrayList<>();
			for (int i = 0; i < list.size(); i++) {
				String keyStr = list.getString(i);
				try {
					Identifier id = Identifier.tryParse(keyStr);
					if (id != null) {
						RegistryKey<DamageType> key = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, id);
						cachedDamageTypes.add(key);
					}
				} catch (Exception e) {
					// 忽略无效的标识符
				}
			}
		} else {
			cachedDamageTypes = null;
		}
	}
	
	@Override
	public void writeToNbt(NbtCompound tag) {
		if (cachedDamageTypes != null && !cachedDamageTypes.isEmpty()) {
			NbtList list = new NbtList();
			for (RegistryKey<DamageType> key : cachedDamageTypes) {
				list.add(NbtString.of(key.getValue().toString()));
			}
			tag.put("cached_damage_types", list);
		} else {
			tag.remove("cached_damage_types");
		}
	}
	
	private void markDirty() {
		// Component 会自动处理同步
	}
}

