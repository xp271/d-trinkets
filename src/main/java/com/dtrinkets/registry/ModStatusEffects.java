package com.dtrinkets.registry;

import com.dtrinkets.DTrinkets;
import com.dtrinkets.effect.OverloadCooldownEffect;
import com.dtrinkets.effect.OverloadEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModStatusEffects {
	public static final StatusEffect OVERLOAD = new OverloadEffect();
	public static final StatusEffect OVERLOAD_COOLDOWN = new OverloadCooldownEffect();

	public static void register() {
		Registry.register(Registries.STATUS_EFFECT,
				Identifier.of(DTrinkets.MOD_ID, "overload"),
				OVERLOAD);
		Registry.register(Registries.STATUS_EFFECT,
				Identifier.of(DTrinkets.MOD_ID, "overload_cooldown"),
				OVERLOAD_COOLDOWN);
	}
}

