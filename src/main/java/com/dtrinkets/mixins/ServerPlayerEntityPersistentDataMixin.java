package com.dtrinkets.mixins;

import com.dtrinkets.api.ServerPlayerEntityNbtAccessor;
import com.dtrinkets.item.AchievementPowerItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin 为 ServerPlayerEntity 添加 NBT 访问支持
 * 用于在玩家 NBT 中存储成就数量
 */
@Mixin(ServerPlayerEntity.class)
public class ServerPlayerEntityPersistentDataMixin implements ServerPlayerEntityNbtAccessor {
	
	@Unique
	private NbtCompound dTrinkets$playerNbt = new NbtCompound();
	
	/**
	 * 获取玩家 NBT 容器
	 */
	@Unique
	@Override
	public NbtCompound dTrinkets$getPlayerNbt() {
		return dTrinkets$playerNbt;
	}
	
	/**
	 * 在读取玩家数据时，从 NBT 读取数据
	 */
	@Inject(method = "readCustomDataFromNbt", at = @At("RETURN"))
	private void onReadCustomDataFromNbt(NbtCompound nbt, CallbackInfo ci) {
		ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
		
		// 创建一个容器来存储模组数据
		if (nbt.contains("d-trinkets:data", 10)) { // 10 = NBT_COMPOUND
			dTrinkets$playerNbt = nbt.getCompound("d-trinkets:data");
		} else {
			if (dTrinkets$playerNbt.isEmpty() || !dTrinkets$playerNbt.contains("d-trinkets:achievement_count")) {
				dTrinkets$playerNbt = new NbtCompound();
				initializeAchievementCountForOldSave(player);
			}
		}
		
		// 玩家重生后，同步玩家 NBT 到所有装备的饰品
		AchievementPowerItem.syncPlayerNbtToAllItems(player);
	}
	
	/**
	 * 为老存档初始化成就数量
	 * 计算玩家当前已完成的成就数量并存储
	 */
	private void initializeAchievementCountForOldSave(ServerPlayerEntity player) {
		int count = 0;
		var advancementTracker = player.getAdvancementTracker();
		if (player.getServer() != null) {
			for (var advancement : player.getServer().getAdvancementLoader().getAdvancements()) {
				if (advancementTracker.getProgress(advancement).isDone()) {
					count++;
				}
			}
		}
		dTrinkets$playerNbt.putInt("d-trinkets:achievement_count", count);
	}
	
	/**
	 * 在保存玩家数据时，将数据写入 NBT
	 */
	@Inject(method = "writeCustomDataToNbt", at = @At("RETURN"))
	private void onWriteCustomDataToNbt(NbtCompound nbt, CallbackInfo ci) {
		// 将模组数据保存到玩家 NBT
		if (!dTrinkets$playerNbt.isEmpty()) {
			nbt.put("d-trinkets:data", dTrinkets$playerNbt);
		}
	}
}

