package me.lauriichan.songsofsyx.mixinloader.compat.modsdkv0.gamemixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import settlement.weather.WeatherThing;

/**
 * Replaces Mod SDK V0's vanilla class override of {@code settlement.weather.WeatherThing}:
 * allows Mod SDK / More Options to override weather values without replacing the vanilla class.
 */
@OnlyIf(mod = @Mod(CompatConstant.MODSDK_ID))
@Mixin(value = WeatherThing.class, remap = false)
public abstract class WeatherThingMixin {

    @Unique
    private double modSdk$amountLimit = 1.0;

    @Unique
    public void setAmountLimit(double limit) {
        this.modSdk$amountLimit = limit;
    }

    @Inject(method = "getD", at = @At("RETURN"), cancellable = true)
    private void modSdk$clampAmount(CallbackInfoReturnable<Double> cir) {
        if (cir.getReturnValue() > this.modSdk$amountLimit) {
            cir.setReturnValue(this.modSdk$amountLimit);
        }
    }
}
