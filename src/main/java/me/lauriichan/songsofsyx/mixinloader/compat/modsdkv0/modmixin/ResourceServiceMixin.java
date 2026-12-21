package me.lauriichan.songsofsyx.mixinloader.compat.modsdkv0.modmixin;

import com.github.argon.sos.mod.sdk.file.ResourceService;
import game.GAME;
import me.lauriichan.songsofsyx.mixin.api.ModManager;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.InputStream;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Fixes cross-mod resource stream loading in {@link ResourceService}:
 * falls back to caller and active mod ClassLoaders so Mod SDK can read resources packaged in dependent mods.
 */
@OnlyIf(mod = @Mod(CompatConstant.MODSDK_ID))
@Mixin(value = ResourceService.class, remap = false)
public abstract class ResourceServiceMixin {

    @Redirect(
        method = { "getResourceInputStream", "readLines(Ljava/lang/String;)Ljava/util/List;" },
        at = @At(
            value = "INVOKE",
            target = "Ljava/lang/ClassLoader;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"
        )
    )
    private InputStream modSdk$getResourceWithFallback(ClassLoader loader, String name) {
        InputStream in = loader.getResourceAsStream(name);
        if (in != null) {
            return in;
        }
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
        candidates.remove(loader);
        for (ClassLoader cl : candidates) {
            in = cl.getResourceAsStream(name);
            if (in != null) {
                return in;
            }
        }
        return null;
    }
}
