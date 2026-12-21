package me.lauriichan.songsofsyx.mixinloader.compat.modsdkv0.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import game.audio.Ambiance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces Mod SDK V0's vanilla class override of {@link Ambiance}:
 * adds {@code setGainLimit(double)} and clamps {@code gain()} to that limit.
 */
@OnlyIf(mod = @Mod(CompatConstant.MODSDK_ID))
@Mixin(value = Ambiance.class, remap = false)
public abstract class AmbianceMixin {

    @Unique
    private double modSdk$gainLimit = 1.0;

    @Unique
    public void setGainLimit(double limit) {
        this.modSdk$gainLimit = limit;
    }

    @Inject(method = "gain", at = @At("RETURN"), cancellable = true)
    private void modSdk$clampGain(CallbackInfoReturnable<Double> cir) {
        if (cir.getReturnValue() > this.modSdk$gainLimit) {
            cir.setReturnValue(this.modSdk$gainLimit);
        }
    }
}
