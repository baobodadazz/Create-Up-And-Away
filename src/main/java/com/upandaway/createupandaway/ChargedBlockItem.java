package com.upandaway.createupandaway;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import java.util.List;

public final class ChargedBlockItem extends BlockItem {
    public ChargedBlockItem(Block block, Properties properties) { super(block, properties); }
    @Override public boolean isBarVisible(ItemStack stack) { return true; }
    @Override public int getBarWidth(ItemStack stack) { return EnergyData.barWidth(EnergyData.get(stack)); }
    @Override public int getBarColor(ItemStack stack) { return 0xd4a354; }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.create_up_and_away.motor_charge", EnergyData.percent(EnergyData.get(stack))));
        tooltip.add(Component.translatable("tooltip.create_up_and_away.runtime", EnergyData.runtime(EnergyData.get(stack))));
        tooltip.add(Component.translatable("tooltip.create_up_and_away.wind"));
    }
}
