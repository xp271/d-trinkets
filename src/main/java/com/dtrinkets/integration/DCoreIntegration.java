package com.dtrinkets.integration;

import com.dtrinkets.DTrinkets;
import com.dtrinkets.config.ModConfig;
import com.dtrinkets.item.VacuumZeroPointCollectorItem;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 与 d-core 的联动逻辑：
 * - 如果检测到 d-core 存在，则通过反射向其 MediaCostModifierRegistry 注册媒质消耗修正器，
 *   让真空零点能收集器减少所有媒质消耗。
 */
public class DCoreIntegration {

	public static void registerMediaCostModifier() {
		try {
			Class<?> dcoreClass = Class.forName("com.dcore.DCore");
			ClassLoader cl = dcoreClass.getClassLoader();
			Class<?> modifierInterface = Class.forName("com.dcore.media.api.MediaCostModifier", false, cl);
			Class<?> registryClass = Class.forName("com.dcore.media.api.MediaCostModifierRegistry", false, cl);

			Object proxy = Proxy.newProxyInstance(
					cl,
					new Class[]{modifierInterface},
					(proxyObj, method, args) -> {
						if (!"getCostMultiplier".equals(method.getName()) || args == null || args.length != 2) {
							return 1.0D;
						}
						Object playerObj = args[0];
						if (!(playerObj instanceof LivingEntity living)) {
							return 1.0D;
						}

						boolean hasTrinket = TrinketsApi.getTrinketComponent(living)
								.map(comp -> comp.isEquipped(stack -> {
									ItemStack s = stack;
									return s.getItem() instanceof VacuumZeroPointCollectorItem;
								}))
								.orElse(false);

						if (!hasTrinket) {
							return 1.0D;
						}

						double percent = ModConfig.config.vacuumCollector.costReductionPercent;
						double m = 1.0 - percent / 100.0;
						if (m < 0.0) m = 0.0;
						if (m > 1.0) m = 1.0;
						return m;
					}
			);

			Method registerMethod = registryClass.getMethod("register", modifierInterface);
			registerMethod.invoke(null, proxy);
			DTrinkets.LOGGER.info("[D-Trinkets] 已检测到 d-core，使用反射注册真空零点能收集器的媒质消耗修正器");
		} catch (ClassNotFoundException e) {
			DTrinkets.LOGGER.info("[D-Trinkets] 未检测到 d-core，跳过媒质消耗修正器注册");
		} catch (Throwable t) {
			DTrinkets.LOGGER.error("[D-Trinkets] 注册真空零点能收集器媒质消耗修正器时出错", t);
		}
	}
}


