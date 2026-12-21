package me.lauriichan.songsofsyx.mixinloader.compat.betterresourcetooltips.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import init.resources.RESOURCE;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snake2d.util.gui.GUI_BOX;
import util.data.GETTER;
import util.text.Dic;

/**
 * Replaces Better Resource Tooltips' vanilla class override of {@code view.ui.goods.UIGoods$Entry}:
 * delegates resource hover tooltips to {@code RESOURCE.hoverDetailed}.
 */
@OnlyIf(mod = @Mod(CompatConstant.BETTER_RESOURCE_TOOLTIPS_ID))
@Mixin(targets = "view.ui.goods.UIGoods$Entry", remap = false)
public abstract class UIGoodsEntryMixin {

    @Shadow
    @Final
    private GETTER<RESOURCE> res;

    @Inject(method = "hoverInfoGet", at = @At("HEAD"), cancellable = true)
    private void brt$showDetailedResourceTooltip(GUI_BOX text, CallbackInfo ci) {
        RESOURCE r = this.res.get();
        if (r != null) {
            text.title(r.name);
            r.hoverDetailed(text);
        } else {
            text.title(Dic.¤¤Total);
        }
        ci.cancel();
    }
}
