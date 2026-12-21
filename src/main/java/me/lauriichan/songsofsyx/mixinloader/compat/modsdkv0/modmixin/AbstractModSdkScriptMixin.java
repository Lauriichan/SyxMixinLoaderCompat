package me.lauriichan.songsofsyx.mixinloader.compat.modsdkv0.modmixin;

import com.github.argon.sos.mod.sdk.AbstractModSdkScript;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import snake2d.Errors;
import snake2d.util.misc.ERROR_HANDLER;

import java.lang.reflect.Field;

/**
 * Redirects {@code Errors.setHandler(...)} in {@link AbstractModSdkScript#initBeforeGameCreated()}
 * to set {@code snake2d.Errors.h} via reflection, since vanilla {@link Errors} has no {@code setHandler} method.
 */
@OnlyIf(mod = @Mod(CompatConstant.MODSDK_ID))
@Mixin(value = AbstractModSdkScript.class, remap = false)
public abstract class AbstractModSdkScriptMixin {

    @Redirect(
        method = "initBeforeGameCreated",
        at = @At(
            value = "INVOKE",
            target = "Lsnake2d/Errors;setHandler(Lsnake2d/util/misc/ERROR_HANDLER;)V"
        )
    )
    private void modSdk$redirectSetHandler(ERROR_HANDLER handler) {
        try {
            Field hField = Errors.class.getDeclaredField("h");
            hField.setAccessible(true);
            hField.set(null, handler);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set snake2d.Errors.h", e);
        }
    }
}
