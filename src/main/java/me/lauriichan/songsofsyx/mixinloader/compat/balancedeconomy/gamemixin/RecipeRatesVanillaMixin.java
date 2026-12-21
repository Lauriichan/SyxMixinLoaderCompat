package me.lauriichan.songsofsyx.mixinloader.compat.balancedeconomy.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settlement.recipe.Recipe;
import settlement.recipe.RecipeInput;
import settlement.recipe.RecipeRatesVanilla;
import thalassicus.util.ThalTechGating;

/**
 * Replaces Balanced Economy's vanilla class override of {@link RecipeRatesVanilla}:
 * applies the processing margin (1.5x) and tech-gating innovation multiplier via {@link ThalTechGating}.
 */
@OnlyIf(mod = @Mod(CompatConstant.BALANCED_ECONOMY_ID))
@Mixin(value = RecipeRatesVanilla.class, remap = false)
public abstract class RecipeRatesVanillaMixin {

    @Shadow
    @Final
    private double[] bestTotal;

    @Shadow
    @Final
    private Recipe[] bestR;

    @Shadow
    @Final
    private double[] rateTot;

    @Unique
    private ThalTechGating balancedEconomy$techGating;

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void balancedEconomy$init(Recipe r, CallbackInfoReturnable<Boolean> cir) {
        if (this.balancedEconomy$techGating == null) {
            this.balancedEconomy$techGating = new ThalTechGating();
        }
        double total;
        if (r.ins.length == 0) {
            total = 1.0 / r.aiRate;
        } else {
            total = 0.0;
            for (RecipeInput in : r.ins) {
                double inTotal = this.bestTotal[in.res.index()];
                if (inTotal == Double.MAX_VALUE) {
                    cir.setReturnValue(true);
                    return;
                }
                total += in.rate * inTotal / r.aiRate;
            }
            total *= 1.5;
        }
        if (this.balancedEconomy$techGating.isRecipeTechGated(r)) {
            total *= 1.5 + 0.2 * this.balancedEconomy$techGating.innovationCost(r) / 50.0;
        }
        this.rateTot[r.index] = total;
        int outIdx = r.out.index();
        if (total < this.bestTotal[outIdx]) {
            this.bestTotal[outIdx] = total;
            this.bestR[outIdx] = r;
        }
        cir.setReturnValue(false);
    }
}
