package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoHelpers;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.tilemap.terrain.TWater;
import snake2d.util.sets.Bitsmap2D;

/**
 * Replaces Extra Info's vanilla class override of {@link TWater}:
 * registers the 16 fish-amount debug placers on {@code IDebugPanelSett}.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = TWater.class, remap = false)
public abstract class TWaterMixin {

    @Shadow
    @Final
    public Bitsmap2D fishAmount;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void extraInfo$addFishDebugPlacers(CallbackInfo ci) {
        for (int bit = 0; bit < 16; bit++) {
            String name = "Fish " + String.format("%02d", bit);
            ExtraInfoHelpers.addFishPlacer(this.fishAmount, name, bit);
        }
    }
}
