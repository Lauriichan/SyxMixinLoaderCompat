package me.lauriichan.songsofsyx.mixinloader.compat.modsdkv0.modmixin;

import com.github.argon.sos.mod.sdk.file.ResourceService;
import game.GAME;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.InputStream;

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
        ClassLoader tccl = Thread.currentThread().getContextClassLoader();
        if (tccl != null && tccl != loader) {
            in = tccl.getResourceAsStream(name);
            if (in != null) {
                return in;
            }
        }
        ClassLoader gameLoader = GAME.class.getClassLoader();
        if (gameLoader != null && gameLoader != loader) {
            return gameLoader.getResourceAsStream(name);
        }
        return null;
    }
}
