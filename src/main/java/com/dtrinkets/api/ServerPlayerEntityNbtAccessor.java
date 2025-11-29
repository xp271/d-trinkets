package com.dtrinkets.api;

import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Unique;

/**
 * 访问器接口，用于从其他类访问 ServerPlayerEntityPersistentDataMixin 的方法
 * 注意：这个接口必须在非 mixin 包中，因为 Mixin 系统不允许直接引用 mixin 包中的类
 */
public interface ServerPlayerEntityNbtAccessor {
	@Unique
	NbtCompound dTrinkets$getPlayerNbt();
}

