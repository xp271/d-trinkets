package com.dtrinkets.util;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Map;

/**
 * 附魔NBT操作工具类
 */
public class EnchantmentNbtHelper {
	private static final String BACKUP_KEY = "d-trinkets:enchant_backup";

	/**
	 * 备份当前附魔到物品NBT
	 */
	public static void backupEnchantments(ItemStack stack) {
		if (stack.isEmpty()) return;

		NbtCompound nbt = stack.getOrCreateNbt();
		if (nbt.contains(BACKUP_KEY)) {
			// 已有备份，不覆盖
			return;
		}

		Map<Enchantment, Integer> enchantments = net.minecraft.enchantment.EnchantmentHelper.get(stack);
		if (enchantments.isEmpty()) {
			// 没有附魔，备份空列表
			nbt.put(BACKUP_KEY, new NbtList());
			return;
		}

		NbtList backupList = new NbtList();
		for (Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
			NbtCompound enchantNbt = new NbtCompound();
			Identifier id = Registries.ENCHANTMENT.getId(entry.getKey());
			if (id != null) {
				enchantNbt.putString("id", id.toString());
				enchantNbt.putShort("lvl", entry.getValue().shortValue());
				backupList.add(enchantNbt);
			}
		}
		nbt.put(BACKUP_KEY, backupList);
	}

	/**
	 * 从备份恢复附魔
	 */
	public static void restoreEnchantments(ItemStack stack) {
		if (stack.isEmpty()) return;

		NbtCompound nbt = stack.getNbt();
		if (nbt == null || !nbt.contains(BACKUP_KEY)) {
			return;
		}

		NbtList backupList = nbt.getList(BACKUP_KEY, 10);
		NbtList enchantList = new NbtList();

		for (int i = 0; i < backupList.size(); i++) {
			NbtCompound enchantNbt = backupList.getCompound(i);
			enchantList.add(enchantNbt.copy());
		}

		// 恢复附魔列表
		if (stack.hasNbt()) {
			stack.getNbt().put("Enchantments", enchantList);
		} else {
			NbtCompound newNbt = new NbtCompound();
			newNbt.put("Enchantments", enchantList);
			stack.setNbt(newNbt);
		}

		// 清理备份
		nbt.remove(BACKUP_KEY);
	}

	/**
	 * 修改所有附魔等级（+delta）
	 */
	public static void modifyEnchantmentLevels(ItemStack stack, int delta) {
		if (stack.isEmpty() || delta == 0) return;

		Map<Enchantment, Integer> enchantments = net.minecraft.enchantment.EnchantmentHelper.get(stack);
		if (enchantments.isEmpty()) return;

		NbtList enchantList = new NbtList();
		for (Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
			int newLevel = entry.getValue() + delta;
			if (newLevel < 1) newLevel = 1; // 最低1级
			if (newLevel > 255) newLevel = 255; // 最高255级

			NbtCompound enchantNbt = new NbtCompound();
			Identifier id = Registries.ENCHANTMENT.getId(entry.getKey());
			if (id != null) {
				enchantNbt.putString("id", id.toString());
				enchantNbt.putShort("lvl", (short) newLevel);
				enchantList.add(enchantNbt);
			}
		}

		if (stack.hasNbt()) {
			stack.getNbt().put("Enchantments", enchantList);
		} else {
			NbtCompound nbt = new NbtCompound();
			nbt.put("Enchantments", enchantList);
			stack.setNbt(nbt);
		}
	}
}

