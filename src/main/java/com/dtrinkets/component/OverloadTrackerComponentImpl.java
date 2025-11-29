package com.dtrinkets.component;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

import java.util.UUID;

/**
 * 超载追踪组件实现
 */
public class OverloadTrackerComponentImpl implements OverloadTrackerComponent {
	
	private final PlayerEntity player;
	private UUID trackedItemUuid = null;
	
	public OverloadTrackerComponentImpl(PlayerEntity player) {
		this.player = player;
	}
	
	@Override
	public UUID getTrackedItemUuid() {
		return trackedItemUuid;
	}
	
	@Override
	public void setTrackedItemUuid(UUID uuid) {
		this.trackedItemUuid = uuid;
		markDirty();
	}
	
	@Override
	public void clearTrackedItemUuid() {
		this.trackedItemUuid = null;
		markDirty();
	}
	
	@Override
	public boolean hasTrackedItem() {
		return trackedItemUuid != null;
	}
	
	@Override
	public void readFromNbt(NbtCompound tag) {
		if (tag.contains("tracked_item_uuid", 8)) { // 8 = NBT_STRING
			String uuidStr = tag.getString("tracked_item_uuid");
			if (!uuidStr.isEmpty()) {
				try {
					trackedItemUuid = UUID.fromString(uuidStr);
				} catch (IllegalArgumentException e) {
					trackedItemUuid = null;
				}
			} else {
				trackedItemUuid = null;
			}
		} else {
			trackedItemUuid = null;
		}
	}
	
	@Override
	public void writeToNbt(NbtCompound tag) {
		if (trackedItemUuid != null) {
			tag.putString("tracked_item_uuid", trackedItemUuid.toString());
		} else {
			tag.remove("tracked_item_uuid");
		}
	}
	
	private void markDirty() {
		// AutoSyncedComponent 会自动处理同步
	}
}

