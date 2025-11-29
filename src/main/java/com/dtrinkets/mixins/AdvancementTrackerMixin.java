package com.dtrinkets.mixins;

import com.dtrinkets.item.AchievementPowerItem;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.PlayerAdvancementTracker;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin 到 AdvancementTracker，用于监听成就完成事件
 * 当玩家完成成就时，从玩家 NBT 读取成就数量，+1，然后存回去
 */
@Mixin(PlayerAdvancementTracker.class)
public class AdvancementTrackerMixin {
	
	@Shadow
	private ServerPlayerEntity owner;
	
	/**
	 * 在 grantCriterion 方法调用后拦截
	 * 当玩家完成成就时，从玩家 NBT 读取成就数量，+1，然后存回去
	 */
	@Inject(
		method = "grantCriterion",
		at = @At("RETURN")
	)
	private void onGrantCriterion(Advancement advancement, String criterionName, CallbackInfoReturnable<Boolean> cir) {
		// 检查是否成功授予了成就（即成就刚刚完成）
		if (!cir.getReturnValue()) {
			return; // 如果成就已经完成过，直接返回
		}
		
		// 检查这个成就是否真的完成了（所有条件都满足）
		ServerPlayerEntity player = this.owner;
		if (player == null) {
			return;
		}
		
		// 检查成就是否真的完成了（可能只是完成了一个条件，而不是整个成就）
		var progress = player.getAdvancementTracker().getProgress(advancement);
		if (!progress.isDone()) {
			return; // 成就还没完成，只是完成了一个条件
		}
		
		// 从玩家 NBT 读取当前成就数量，+1，然后存回去
		AchievementPowerItem.incrementAchievementCountForPlayer(player);
	}
	
}

