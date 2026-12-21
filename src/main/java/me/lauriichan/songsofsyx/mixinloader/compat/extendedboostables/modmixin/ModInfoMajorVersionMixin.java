package me.lauriichan.songsofsyx.mixinloader.compat.extendedboostables.modmixin;

import init.paths.ModInfo;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Fixes V71.96 compatibility for Extended Boostables:
 * {@code ModInfo.majorVersion} was renamed to {@code ModInfo.gameVersion}, so reads in
 * {@code UpdateNotifier} and {@code StealthAlertnessConfig} are redirected to {@code gameVersion}.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTENDED_BOOSTABLES_ID))
@Mixin(
    targets = {
        "your.mod.update.UpdateNotifier",
        "your.mod.stealth.StealthAlertnessConfig"
    },
    remap = false
)
public abstract class ModInfoMajorVersionMixin {

    @Redirect(
        method = { "evaluate", "checkMod" },
        at = @At(
            value = "FIELD",
            target = "Linit/paths/ModInfo;majorVersion:I",
            opcode = Opcodes.GETFIELD
        ),
        require = 0
    )
    private static int extendedBoostables$redirectMajorVersion(ModInfo info) {
        return info.gameVersion;
    }
}
