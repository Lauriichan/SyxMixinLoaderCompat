package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoUI;

import init.sprite.UI.CustomIcons;
import init.sprite.UI.Icons;
import init.sprite.UI.UI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.reflect.Constructor;

@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = UI.class, remap = false)
public abstract class UIMixin {

    /**
     * CustomIcons extends Icons, so redirecting `new Icons()` avoids constructing Icons twice
     * (which fails ComposerUtil.validateFile in V71).
     */
    @Redirect(
        method = "<init>",
        at = @At(
            value = "NEW",
            target = "init/sprite/UI/Icons"
        )
    )
    private Icons extraInfo$createCustomIconsAsIcons() {
        try {
            Constructor<CustomIcons> ctor = CustomIcons.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            CustomIcons custom = ctor.newInstance();
            ExtraInfoUI.setCIcons(custom);
            return custom;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to initialize CustomIcons", e);
        }
    }
}
