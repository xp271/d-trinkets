package com.dtrinkets.registry;

import com.dtrinkets.DTrinkets;

public class ModTrinketSlots {
	/**
	 * 注册自定义饰品槽位
	 * 
	 * 注意：本模组现在使用 Trinkets 的标准槽位，不再使用自定义槽位
	 * - 示例饰品使用 chest/necklace（项链槽位）
	 * - 戒指槽位扩展器使用 hand/ring（戒指槽位）
	 */
	public static void registerSlots() {
		DTrinkets.LOGGER.info("使用 Trinkets 标准槽位...");
		DTrinkets.LOGGER.info("  - 示例饰品: chest/necklace（项链槽位）");
		DTrinkets.LOGGER.info("  - 戒指槽位扩展器: hand/ring（戒指槽位）");
	}
}

