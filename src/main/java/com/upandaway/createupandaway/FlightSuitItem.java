package com.upandaway.createupandaway;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;

public final class FlightSuitItem extends ArmorItem {
    public FlightSuitItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, ArmorItem.Type.CHESTPLATE, properties);
    }

    @Override public InteractionResult useOn(UseOnContext use) {
        BlockPlaceContext ctx = new BlockPlaceContext(use);
        var player = ctx.getPlayer();
        var pos = ctx.getClickedPos();
        var level = ctx.getLevel();
        var stack = ctx.getItemInHand();
        if (player == null || !ctx.canPlace() || !level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, ctx.getClickedFace(), stack)) return InteractionResult.FAIL;
        var state = ModRegistry.PLACED_SUIT.get().defaultBlockState()
                .setValue(FlightDockBlock.FACING, ctx.getHorizontalDirection().getOpposite());
        if (!state.canSurvive(level, pos) || !level.isUnobstructed(state, pos, CollisionContext.of(player)))
            return InteractionResult.FAIL;
        if (!level.isClientSide()) {
            if (!level.setBlock(pos, state, 11) || !(level.getBlockEntity(pos) instanceof FlightDockBlockEntity dock))
                return InteractionResult.FAIL;
            dock.insert(stack);
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
            level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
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
        tooltip.add(Component.translatable("tooltip.create_up_and_away.place"));
        int seconds = EnergyData.displaySeconds(EnergyData.get(stack));
        tooltip.add(Component.translatable("tooltip.create_up_and_away.flight_suit_charge",
                EnergyData.percent(EnergyData.get(stack)), seconds / 60, seconds % 60));
        tooltip.add(Component.translatable("tooltip.create_up_and_away.flight_key"));
    }
}
