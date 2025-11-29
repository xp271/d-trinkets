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
 * 神器槽位扩展器饰品
 * 装备后可以增加神器槽位（数量可配置）
 * 使用 SlotAttributes.addSlotModifier 来实现槽位扩展
 */
public class ArtifactSlotExpanderItem extends BaseTrinketItem {
	
	private static final UUID SLOT_MODIFIER_UUID = UUID.fromString("b2c3d4e5-f6a7-8901-bcde-f12345678901");
	
	public ArtifactSlotExpanderItem(Settings settings) {
		super(settings);
	}
	
	@Override
	public Multimap<EntityAttribute, EntityAttributeModifier> getModifiers(ItemStack stack, SlotReference slot, LivingEntity entity, UUID uuid) {
		var map = super.getModifiers(stack, slot, entity, uuid);
		
		// 使用 SlotAttributes.addSlotModifier 来增加神器槽位
		int additionalSlots = ModConfig.config.artifactSlotExpander.additionalSlots;
		SlotAttributes.addSlotModifier(map, "chest/d-trinkets_artifact", SLOT_MODIFIER_UUID, additionalSlots, EntityAttributeModifier.Operation.ADDITION);
		
		return map;
	}
	
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		
		// 移除 trinket_group 属性修饰符的显示
		tooltip.removeIf(text -> {
			String textString = text.getString();
			return textString.contains("trinket_group") || textString.contains("神器槽位");
		});
		
		// 显示自定义效果文本
		int additionalSlots = ModConfig.config.artifactSlotExpander.additionalSlots;
		Text effectText = Text.translatable("item.d-trinkets.artifact_slot_expander.effect", 
				String.valueOf(additionalSlots))
				.setStyle(Style.EMPTY.withColor(Formatting.GREEN));
		tooltip.add(effectText);
		
		// 显示自定义提示
		Text customTooltip = Text.translatable("item.d-trinkets.artifact_slot_expander.custom_tooltip")
				.setStyle(Style.EMPTY.withColor(Formatting.DARK_PURPLE).withBold(true));
		tooltip.add(customTooltip);
	}
}

