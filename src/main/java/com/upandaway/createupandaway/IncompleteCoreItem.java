package com.upandaway.createupandaway;

import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

/** Inherits Create's own synced sequenced-assembly progress bar. */
public final class IncompleteCoreItem extends SequencedAssemblyItem {
    private static final String[] NEXT_STEPS = {
        "tooltip.create_up_and_away.core_filling1",
        "tooltip.create_up_and_away.core_filling2",
        "tooltip.create_up_and_away.core_pressing1",
        "tooltip.create_up_and_away.core_pressing2",
        "tooltip.create_up_and_away.core_deploying"
    };

    public IncompleteCoreItem(Properties properties) {
        super(properties.fireResistant());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int completed = Math.clamp((int) (getProgress(stack) * 5f), 0, 4);
        tooltip.add(Component.translatable("tooltip.create_up_and_away.core_progress",
                completed, 5));
        tooltip.add(Component.translatable(NEXT_STEPS[completed]));
    }
}
