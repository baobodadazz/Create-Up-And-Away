package com.upandaway.createupandaway;

import net.minecraft.core.BlockPos;
import com.simibubi.create.AllBlocks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class CommonEvents {
    /** Swap the occupied Create shaft for a kinetic-equivalent temporary suit mount.
     * Its original axis and connections remain; extracting replaces it with a shaft. */
    @SubscribeEvent
    public static void onShaftRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        ItemStack held = event.getEntity().getItemInHand(event.getHand());
        if (!held.is(ModRegistry.FLIGHT_SUIT.get())) return;
        var level = event.getLevel();
        BlockPos pos = event.getPos();
        var current = level.getBlockState(pos);
        if (!current.is(AllBlocks.SHAFT.get())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (level.isClientSide()) return;
        var newState = ModRegistry.FLIGHT_DOCK.get().defaultBlockState()
                .setValue(FlightDockBlock.MOUNTED, true)
                .setValue(FlightDockBlock.AXIS, current.getValue(BlockStateProperties.AXIS));
        if (level.setBlock(pos, newState, Block.UPDATE_ALL)
                && level.getBlockEntity(pos) instanceof FlightDockBlockEntity dock) {
            dock.insert(held.copyWithCount(1));
            if (!event.getEntity().isCreative()) held.shrink(1);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        FlightProtocolChargingFieldGeneratorBlockEntity.chargeWornSuit(player);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);

        if (FlightSystem.active(player)) {
            if (!chest.is(ModRegistry.FLIGHT_SUIT.get()) || EnergyData.get(chest) <= 0) {
                FlightSystem.disable(player);
            } else {
                if (!player.getAbilities().mayfly) FlightSystem.refreshAbilities(player);
                // Consumption strictly while flight mode is active and player is airborne.
                if (player.getAbilities().flying && !player.onGround()) {
                    int next = EnergyData.get(chest) - EnergyData.UNIT_PER_RUNNING_TICK;
                    EnergyData.set(chest, next);
                    if (next <= 0) FlightSystem.disable(player);
                }
                player.fallDistance = 0;
            }
        }

        if (!player.isSpectator() && containsCore(player) && !anchored(player)) {
            if (!player.getAbilities().flying) {
                Vec3 velocity = player.getDeltaMovement();
                // A levitation core continuously LIFTS its carrier, not slow-falls.
                // Player gravity (~0.08 blocks/tick^2) is applied on the following
                // vanilla movement tick. Keeping Y speed >= +0.16 each tick guarantees
                // a gentle upward rise even after falling or standing still.
                // Preserve stronger upward motion (e.g. jumping).
                double upwardY = Math.max(velocity.y, 0.16D);
                player.setDeltaMovement(velocity.x, upwardY, velocity.z);
                player.hurtMarked = true;
                player.fallDistance = 0;
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity item)
                || item.level().isClientSide()) return;
        boolean isCore = item.getItem().is(ModRegistry.LEVITATION_CORE.get());
        if (!isCore) return;
        item.setNoGravity(true);
        Vec3 motion = item.getDeltaMovement();
        // Dropped cores also start moving UP immediately, never falling slowly.
        double upwardY = Math.min(0.10D, Math.max(0.035D, motion.y + 0.012D));
        // Reserve clearance BELOW ceilings, including slabs and other non-full blocks.
        // Do not forcibly move the item into the collision shape of the block overhead.
        if (!item.level().noCollision(item, item.getBoundingBox().move(0, upwardY + 0.065D, 0))) {
            upwardY = 0;
        }
        item.setDeltaMovement(motion.x * 0.94, upwardY, motion.z * 0.94);
        item.hasImpulse = true;
    }

    /**
     * In NeoForge 1.21.1 LivingJumpEvent is NOT cancellable. Remove the vanilla
     * upward jump impulse on both client and server for a player anchored on mesh.
     * Horizontal movement is kept so walking on the mesh remains possible.
     */
    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof Player player)
                || player.isSpectator()
                || player.getAbilities().flying
                || !anchored(player)) return;

        Vec3 motion = player.getDeltaMovement();
        if (motion.y > 0.0D) {
            player.setDeltaMovement(motion.x, 0.0D, motion.z);
            player.hasImpulse = true;
            player.fallDistance = 0;
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && FlightSystem.active(player)
                && FlightSystem.hasSuit(player)) {
            event.setCanceled(true);
        }
    }

    public static boolean containsCore(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModRegistry.LEVITATION_CORE.get())) return true;
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(ModRegistry.LEVITATION_CORE.get())) return true;
        }
        return false;
    }

    /**
     * Check the mesh right under the actual footprint, not arbitrary mesh below.
     * This also works when standing across a seam between two mesh blocks.
     */
    public static boolean anchored(Player player) {
        if (!player.getItemBySlot(EquipmentSlot.FEET).is(ModRegistry.HOOK_BOOTS.get()))
            return false;
        AABB bounds = player.getBoundingBox();
        double feetY = bounds.minY;
        double inset = 0.02D;
        double[] xs = { player.getX(), bounds.minX + inset, bounds.maxX - inset };
        double[] zs = { player.getZ(), bounds.minZ + inset, bounds.maxZ - inset };
        for (double x : xs) {
            for (double z : zs) {
                BlockPos underneath = BlockPos.containing(x, feetY - 0.08D, z);
                if (player.level().getBlockState(underneath).is(ModRegistry.WIRE_MESH.get())
                        && Math.abs(feetY - (underneath.getY() + 1.0D)) < 0.13D) {
                    return true;
                }
            }
        }
        return false;
    }

    private CommonEvents() {}
}
