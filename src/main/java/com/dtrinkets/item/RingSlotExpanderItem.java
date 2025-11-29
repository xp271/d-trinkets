package com.dtrinkets.item;

import com.dtrinkets.config.ModConfig;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotAttributes;
import dev.emi.trinkets.api.SlotReference;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 戒指槽位扩展器饰品
 * 装备后可以增加戒指槽位（数量可配置）
 * 使用 SlotAttributes.addSlotModifier 来实现槽位扩展
 */
public class RingSlotExpanderItem extends BaseTrinketItem {
	
	private static final UUID SLOT_MODIFIER_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");
	
	public RingSlotExpanderItem(Settings settings) {
		super(settings);
	}
	
	@Override
	public Multimap<EntityAttribute, EntityAttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID uuid) {
		var map = super.getModifiers(stack, slot, entity, uuid);
		
		// 使用 SlotAttributes.addSlotModifier 来增加戒指槽位
		// 参考 L2Hostility 模组的实现方式
		int additionalSlots = ModConfig.config.ringSlotExpander.additionalSlots;
		SlotAttributes.addSlotModifier(map, "hand/ring", SLOT_MODIFIER_UUID, additionalSlots, EntityAttributeModifier.Operation.ADDITION);
		
		return map;
	}
	
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		Text customTooltip = Text.translatable("item.d-trinkets.ring_slot_expander.custom_tooltip")
				.setStyle(Style.EMPTY.withColor(Formatting.DARK_PURPLE).withBold(true));
		tooltip.add(customTooltip);
	}
}

