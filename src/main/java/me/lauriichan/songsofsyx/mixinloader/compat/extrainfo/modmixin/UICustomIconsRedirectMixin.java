package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.modmixin;

import init.sprite.UI.CustomIcons;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoUI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import view.ui.goods.UIExpenses;
import view.ui.goods.UIMaintenance;
import view.ui.goods.UIProduction;

/**
 * Redirects Extra Info's calls to {@code UI.c_icons()} in {@link UIProduction}, {@link UIExpenses},
 * and {@link UIMaintenance} to {@link ExtraInfoUI#cIcons()}, avoiding static method injection on {@code UI}.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = { UIProduction.class, UIExpenses.class, UIMaintenance.class }, remap = false)
public abstract class UICustomIconsRedirectMixin {

    @Redirect(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Linit/sprite/UI/UI;c_icons()Linit/sprite/UI/CustomIcons;"
        )
    )
    private static CustomIcons extraInfo$redirectCustomIcons() {
        return ExtraInfoUI.cIcons();
    }
}
