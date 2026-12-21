package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import game.GameSpeed;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snake2d.util.misc.CLAMP;

/**
 * Replaces Extra Info's vanilla class override of {@code game.GameSpeed}:
 * hooks game speed state/calculations required by Extra Info.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = GameSpeed.class, remap = false)
public abstract class GameSpeedMixin {

    @Shadow
    @Final
    @Mutable
    public int speed4;

    @Shadow
    private double actualSpeed;

    @Shadow
    private double actualSpeedI;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void extraInfo$increaseMaxSpeed(CallbackInfo ci) {
        this.speed4 = 500;
    }

    @Inject(method = "speedSet", at = @At("TAIL"))
    private void extraInfo$setActualSpeedDirectly(double speed, CallbackInfo ci) {
        this.actualSpeed = speed;
        this.actualSpeedI = 1.0 / CLAMP.d(this.actualSpeed, 1, 1000);
    }
}
