package me.lauriichan.songsofsyx.mixinloader.compat.modsdkv0.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import com.github.argon.sos.mod.sdk.ModSdkModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import snake2d.util.file.Json;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Replaces Mod SDK V0's vanilla class override of {@link Json}:
 * serves overridden JSON content from {@link ModSdkModule#gameJsonStore()} when present.
 */
@OnlyIf(mod = @Mod(CompatConstant.MODSDK_ID))
@Mixin(value = Json.class, remap = false)
public abstract class JsonMixin {

    /**
     * Intercepts JSON file reads in Json(Path, boolean) / read(Path) to serve
     * overridden content from ModSdkModule.gameJsonStore() when available.
     */
    @Redirect(
        method = "<init>(Ljava/nio/file/Path;Z)V",
        at = @At(
            value = "INVOKE",
            target = "Ljava/nio/file/Files;readAllBytes(Ljava/nio/file/Path;)[B"
        ),
        require = 0
    )
    private byte[] modSdk$readFromGameJsonStore(Path path) throws Exception {
        String content = ModSdkModule.gameJsonStore().getContent(path);
        if (content != null) {
            return content.getBytes(Charset.defaultCharset());
        }
        return Files.readAllBytes(path);
    }
}
