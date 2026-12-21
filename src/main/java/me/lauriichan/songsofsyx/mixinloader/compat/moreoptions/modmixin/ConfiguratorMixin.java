package me.lauriichan.songsofsyx.mixinloader.compat.moreoptions.modmixin;

import com.github.argon.sos.moreoptions.config.Configurator;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.moreoptions.MoreOptionsState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Redirects More Options' calls to {@code Resolver.setEnemyLootMulti} and {@code Resolver.setPlayerLootMulti}
 * into {@link MoreOptionsState}, avoiding static method injection on {@code world.battle.Resolver}.
 */
@OnlyIf(mod = @Mod(CompatConstant.MORE_OPTIONS_ID))
@Mixin(value = Configurator.class, remap = false)
public abstract class ConfiguratorMixin {

    @Redirect(
        method = "applyEventsConfig",
        at = @At(
            value = "INVOKE",
            target = "Lworld/battle/Resolver;setEnemyLootMulti(D)V"
        )
    )
    private void moreOptions$redirectEnemyLootMulti(double multi) {
        MoreOptionsState.setEnemyLootMulti(multi);
    }

    @Redirect(
        method = "applyEventsConfig",
        at = @At(
            value = "INVOKE",
            target = "Lworld/battle/Resolver;setPlayerLootMulti(D)V"
        )
    )
    private void moreOptions$redirectPlayerLootMulti(double multi) {
        MoreOptionsState.setPlayerLootMulti(multi);
    }
}
