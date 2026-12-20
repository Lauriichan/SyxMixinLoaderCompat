package me.lauriichan.songsofsyx.mixinloader.compat.modsdkv0.modmixin;

import com.github.argon.sos.mod.sdk.i18n.I18nMessageBundle;
import game.GAME;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

@OnlyIf(mod = @Mod(CompatConstant.MODSDK_ID))
@Mixin(value = I18nMessageBundle.class, remap = false)
public abstract class I18nMessageBundleMixin {

    @Redirect(
        method = "load",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/ResourceBundle;getBundle(Ljava/lang/String;Ljava/util/Locale;)Ljava/util/ResourceBundle;"
        )
    )
    private ResourceBundle modSdk$getBundleWithFallback(String baseName, Locale locale) {
        try {
            return ResourceBundle.getBundle(baseName, locale, this.getClass().getClassLoader());
        } catch (MissingResourceException first) {
            ClassLoader tccl = Thread.currentThread().getContextClassLoader();
            if (tccl != null) {
                try {
                    return ResourceBundle.getBundle(baseName, locale, tccl);
                } catch (MissingResourceException ignored) {}
            }
            ClassLoader gameLoader = GAME.class.getClassLoader();
            if (gameLoader != null) {
                try {
                    return ResourceBundle.getBundle(baseName, locale, gameLoader);
                } catch (MissingResourceException ignored) {}
            }
            throw first;
        }
    }
}
