package me.lauriichan.songsofsyx.mixinloader.compat.syxmp.modmixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import syxmp.boot.Installer;

/**
 * Prevents SyxMP from self-installing its {@code -javaagent} or requesting a game restart,
 * since {@code SyxMpActivator} already starts the agent through MixinLoader.
 */
@OnlyIf(mod = @Mod(CompatConstant.SYXMP_ID))
@Mixin(value = Installer.class, remap = false)
public abstract class InstallerMixin {

    @Inject(method = "ensureInstalled", at = @At("HEAD"), cancellable = true)
    private static void syxMp$skipSelfInstall(CallbackInfoReturnable<Installer.State> cir) {
        cir.setReturnValue(Installer.State.ACTIVE);
    }
}
