package me.lauriichan.songsofsyx.mixinloader.compat.moreoptions.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.moreoptions.MoreOptionsState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import world.battle.BattleListener;
import world.battle.Resolver;
import world.battle.Side;
import world.map.regions.Region;

/**
 * Replaces More Options' vanilla class override of {@code world.battle.Resolver}:
 * applies the enemy/player battle loot multipliers stored in {@code MoreOptionsState}.
 */
@OnlyIf(mod = @Mod(CompatConstant.MORE_OPTIONS_ID))
@Mixin(value = Resolver.class, remap = false)
public abstract class ResolverMixin {

    @ModifyArg(
        method = "auto",
        at = @At(
            value = "INVOKE",
            target = "Lworld/battle/ResolverUnit;count(Lworld/battle/Counter;DZ)V",
            ordinal = 0
        ),
        index = 1
    )
    private double moreOptions$scaleEnemyLootFull(double value) {
        return value * MoreOptionsState.getEnemyLootMulti();
    }

    @ModifyArg(
        method = "auto",
        at = @At(
            value = "INVOKE",
            target = "Lworld/battle/ResolverUnit;count(Lworld/battle/Counter;DZ)V",
            ordinal = 1
        ),
        index = 1
    )
    private double moreOptions$scaleEnemyLootRetreat(double value) {
        return value * MoreOptionsState.getEnemyLootMulti();
    }

    @ModifyArg(
        method = "auto",
        at = @At(
            value = "INVOKE",
            target = "Lworld/battle/ResolverUnit;count(Lworld/battle/Counter;DZ)V",
            ordinal = 2
        ),
        index = 1
    )
    private double moreOptions$scalePlayerLootFull(double value) {
        return value * MoreOptionsState.getPlayerLootMulti();
    }

    @ModifyArg(
        method = "auto",
        at = @At(
            value = "INVOKE",
            target = "Lworld/battle/ResolverUnit;count(Lworld/battle/Counter;DZ)V",
            ordinal = 3
        ),
        index = 1
    )
    private double moreOptions$scalePlayerLootRetreat(double value) {
        return value * MoreOptionsState.getPlayerLootMulti();
    }

    @Inject(
        method = "besige",
        at = @At(
            value = "INVOKE",
            target = "Lworld/map/regions/Region;capitol()Z"
        )
    )
    private void moreOptions$notifyBattleListener(Side besieger, Side besieged, boolean first, CallbackInfoReturnable<Boolean> cir) {
        Region reg = besieged.us.get(0).r();
        BattleListener.notify(besieger, reg);
    }
}
