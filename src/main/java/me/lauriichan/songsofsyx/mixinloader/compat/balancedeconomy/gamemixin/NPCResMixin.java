package me.lauriichan.songsofsyx.mixinloader.compat.balancedeconomy.gamemixin;

import game.faction.npc.FactionNPC;
import game.faction.npc.stockpile.NPCRes;
import init.trade.TRADABLE;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.main.SETT;
import settlement.recipe.Recipe;

/**
 * Replaces Balanced Economy's vanilla class override of {@link NPCRes}:
 * scales NPC manpower rates by 0.5 and uses the vanilla 0-arg {@code manpowerTotal()} for base prices.
 */
@OnlyIf(mod = @Mod(CompatConstant.BALANCED_ECONOMY_ID))
@Mixin(value = NPCRes.class, remap = false)
public abstract class NPCResMixin {

    @Shadow
    private int ri;

    @Shadow
    private double rate;

    @Shadow
    private double totRate;

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void balancedEconomy$update(TRADABLE res, FactionNPC f, CallbackInfo ci) {
        Recipe recipe = SETT.RECIPES().rates.bestRecipe(f, res);
        this.ri = recipe.index;
        double mult = 0.5;
        this.rate = 1.0 / (mult * recipe.manpower(f));
        this.totRate = 1.0 / (mult * recipe.manpowerTotal());
        ci.cancel();
    }
}
