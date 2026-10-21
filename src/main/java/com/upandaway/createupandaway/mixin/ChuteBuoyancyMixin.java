package com.upandaway.createupandaway.mixin;

import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.upandaway.createupandaway.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A levitation core climbs unpowered, vertically stacked Create chutes. */
@Mixin(value = ChuteBlockEntity.class, remap = false)
public abstract class ChuteBuoyancyMixin {
    @Shadow ItemStack item;
    @Shadow float pull;
    @Shadow float push;

    @Inject(method = "getItemMotion", at = @At("RETURN"), cancellable = true)
    private void upandaway$reverseGravity(CallbackInfoReturnable<Float> cir) {
        ChuteBlockEntity chute = (ChuteBlockEntity) (Object) this;
        if (chute.getLevel() == null || Math.abs(pull + push) > 0.01f) return;

        if (item.is(ModRegistry.LEVITATION_CORE.get())) {
            cir.setReturnValue(0.2f);
            return;
        }
        // The chute immediately above a buoyant core must receive upward items.
        if (item.isEmpty()) {
            BlockPos below = chute.getBlockPos().below();
            BlockEntity be = chute.getLevel().getBlockEntity(below);
            if (be instanceof ChuteBlockEntity belowChute
                    && belowChute.getItem().is(ModRegistry.LEVITATION_CORE.get())) {
                cir.setReturnValue(0.2f);
            }
        }
    }
}
