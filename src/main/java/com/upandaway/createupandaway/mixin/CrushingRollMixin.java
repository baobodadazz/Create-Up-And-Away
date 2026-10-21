package com.upandaway.createupandaway.mixin;

import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.upandaway.createupandaway.ModRegistry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

/**
 * Make the netherite crushing a single mutually exclusive 2% / 98% roll.
 * Plain Create multi-output chance recipes roll each result independently,
 * permitting unintended double output or nothing.
 */
@Mixin(value = ProcessingRecipe.class, remap = false)
public abstract class CrushingRollMixin {
    @Inject(method = "rollResults(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/util/List;", at = @At("HEAD"), cancellable = true)
    private void upandaway$rollNetherite(List<ProcessingOutput> results,
                                                RandomSource random,
                                                CallbackInfoReturnable<List<ItemStack>> cir) {
        if (results.size() != 2) return;
        ProcessingOutput dust = results.get(0);
        ProcessingOutput ingot = results.get(1);
        if (dust.getStack().is(ModRegistry.NETHERITE_DUST.get())
                && ingot.getStack().is(net.minecraft.world.item.Items.NETHERITE_INGOT)) {
            cir.setReturnValue(List.of(random.nextFloat() < 0.02F
                    ? dust.getStack().copy() : ingot.getStack().copy()));
        }
    }
}
