package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import init.tech.TECH;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ITechExtra;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snake2d.util.color.COLOR;
import snake2d.util.gui.GUI_BOX;
import util.gui.misc.GBox;
import view.keyboard.KEYS;

/**
 * Replaces Extra Info's vanilla class override of {@code view.ui.tech.Node}:
 * displays Extra Info's additional tech tree node details in the hover tooltip.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "view.ui.tech.Node", remap = false)
public abstract class NodeMixin {

    @Shadow
    @Final
    private TECH tech;

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lview/ui/tech/Node;col(ZZ)Lsnake2d/util/color/COLOR;"
        )
    )
    private COLOR extraInfo$useCostBenefitColor(@Coerce Object instance, boolean isHovered, boolean isSelected) {
        return ((ITechExtra) (Object) this.tech).extraInfo$getCostBenefit().col(isHovered, this.tech);
    }

    @Inject(method = "hoverInfoGet", at = @At("TAIL"))
    private void extraInfo$appendTechCostBenefit(GUI_BOX text, CallbackInfo ci) {
        GBox b = (GBox) text;
        ITechExtra extra = (ITechExtra) (Object) this.tech;
        if (KEYS.MAIN().UNDO.isPressed()) {
            extra.extraInfo$getCostBenefit().CUR_TIME = -1;
        }
        extra.extraInfo$getCostBenefit().update(this.tech);
        extra.extraInfo$getExtra().output(this.tech, b);
    }
}
