package me.lauriichan.songsofsyx.mixinloader.compat.modsdkv0.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import snake2d.Errors;
import snake2d.util.misc.ERROR_HANDLER;

@OnlyIf(mod = @Mod(CompatConstant.MODSDK_ID))
@Mixin(value = Errors.class, remap = false)
public interface ErrorsAccessor {

    @Accessor("h")
    static void setHandler(ERROR_HANDLER handler) {
        throw new AssertionError();
    }
}
