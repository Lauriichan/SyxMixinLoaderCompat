package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import game.tourism.Review;
import init.sprite.UI.UI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snake2d.SPRITE_RENDERER;

/**
 * Replaces Extra Info's vanilla class override of {@code game.tourism.Review}:
 * adds Extra Info's tourism review details without replacing the vanilla class.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = Review.class, remap = false)
public abstract class ReviewMixin {

    @Shadow
    private double score;

    @Unique
    public double attraction_score;
    @Unique
    public double service_score;
    @Unique
    public double inn_score;
    @Unique
    public double score_rand;

    @Inject(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lutil/colors/GCOLOR;T()Lutil/colors/GCOLOR$TEXT;"
        )
    )
    private void extraInfo$renderScoreBreakdown(SPRITE_RENDERER r, int x1, int y1, int width, CallbackInfoReturnable<Integer> cir) {
        int y = y1;
        y += 8 + UI.FONT().M.render(r, "--------------------------- Extra Info -------------------------", x1, y, width, 1);
        y += 8 + UI.FONT().M.render(r, "Rating score from 0 to 1 is based on the average of the following: " + this.score
            + "   " + (Math.round(((this.attraction_score + this.service_score + this.inn_score) / 3.0 + this.score_rand) * 100) / 100.0), x1, y, width, 1);
        y += 8 + UI.FONT().M.render(r, "Attraction score from 0 to 1: " + (Math.round(this.attraction_score * 100.0) / 100.0), x1, y, width, 1);
        y += 8 + UI.FONT().M.render(r, "Service score from 0 to 1: " + (Math.round(this.service_score * 100.0) / 100.0), x1, y, width, 1);
        y += 8 + UI.FONT().M.render(r, "Inn quality from 0 to 1: " + (Math.round(this.inn_score * 100.0) / 100.0), x1, y, width, 1);
        UI.FONT().M.render(r, "+-20% overall rating randomness: " + (Math.round(this.score_rand * 100.0) / 100.0), x1, y, width, 1);
    }
}
