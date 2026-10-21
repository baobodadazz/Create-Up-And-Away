package com.upandaway.createupandaway;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

public final class FlightSuitItem extends ArmorItem {
    public FlightSuitItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, ArmorItem.Type.CHESTPLATE, properties);
    }

    @Override public boolean isBarVisible(ItemStack stack) { return true; }
    @Override public int getBarWidth(ItemStack stack) {
        return EnergyData.barWidth(EnergyData.get(stack));
    }
    @Override public int getBarColor(ItemStack stack) { return 0x69c9da; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int seconds = EnergyData.displaySeconds(EnergyData.get(stack));
        tooltip.add(Component.translatable("tooltip.create_up_and_away.flight_suit_charge",
                EnergyData.percent(EnergyData.get(stack)), seconds / 60, seconds % 60));
        tooltip.add(Component.translatable("tooltip.create_up_and_away.flight_key"));
    }
}
