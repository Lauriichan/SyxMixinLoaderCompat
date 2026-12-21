package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import init.tech.CostBenefit;
import init.tech.TECH;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ITechExtra;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import view.ui.tech.Node_Extra;

/**
 * Replaces Extra Info's vanilla class override of {@code init.tech.TECH}:
 * implements {@code ITechExtra} to expose Extra Info's additional tech metadata.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = TECH.class, remap = false)
public abstract class TechMixin implements ITechExtra {

    @Unique
    public CostBenefit Tech_CostBenefit;

    @Unique
    public Node_Extra Extra;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void extraInfo$initTechExtras(CallbackInfo ci) {
        this.Tech_CostBenefit = new CostBenefit((TECH) (Object) this);
        this.Extra = new Node_Extra();
    }

    @Override
    public CostBenefit extraInfo$getCostBenefit() {
        return this.Tech_CostBenefit;
    }

    @Override
    public Node_Extra extraInfo$getExtra() {
        return this.Extra;
    }
}
