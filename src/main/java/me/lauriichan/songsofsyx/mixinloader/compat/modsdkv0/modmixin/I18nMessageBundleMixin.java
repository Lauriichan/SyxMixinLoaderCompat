package me.lauriichan.songsofsyx.mixinloader.compat.modsdkv0.modmixin;

import com.github.argon.sos.mod.sdk.i18n.I18nMessageBundle;
import game.GAME;
import me.lauriichan.songsofsyx.mixin.api.ModManager;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Set;

/**
 * Fixes cross-mod {@link ResourceBundle} loading in {@link I18nMessageBundle}:
 * falls back to caller and active mod ClassLoaders so dependent mods (e.g. More Options) can load their bundles.
 */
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
            Set<ClassLoader> candidates = new LinkedHashSet<>();
            ClassLoader tccl = Thread.currentThread().getContextClassLoader();
            if (tccl != null) {
                candidates.add(tccl);
            }
            ClassLoader gameLoader = GAME.class.getClassLoader();
            if (gameLoader != null) {
                candidates.add(gameLoader);
            }
            StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).forEach(frame -> {
                ClassLoader cl = frame.getDeclaringClass().getClassLoader();
                if (cl != null) {
                    candidates.add(cl);
                }
            });
            ModManager manager = ModManager.get();
            if (manager != null) {
                manager.mods().forEach(mod -> {
                    if (mod.loader() instanceof ClassLoader cl) {
                        candidates.add(cl);
                    }
                });
            }
            candidates.remove(this.getClass().getClassLoader());
            for (ClassLoader cl : candidates) {
                try {
                    return ResourceBundle.getBundle(baseName, locale, cl);
                } catch (MissingResourceException ignored) {}
            }
            throw first;
        }
    }
}
