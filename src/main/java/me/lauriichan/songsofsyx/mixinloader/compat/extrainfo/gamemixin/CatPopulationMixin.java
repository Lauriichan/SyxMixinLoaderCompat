package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import init.race.Race;
import init.sprite.UI.UI;
import init.type.CAUSE_ARRIVE;
import init.type.CAUSE_ARRIVES;
import init.type.CAUSE_LEAVE;
import init.type.CAUSE_LEAVES;
import init.type.HCLASS;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.stats.STATS;
import util.colors.GCOLOR;
import util.gui.misc.GBox;
import util.info.GFORMAT;
import util.text.Dic;

import static java.lang.Math.abs;

/**
 * Targets the population history staple graph hover inside CatPopulation.
 * Note: inner anonymous class ordinal may need verification against the exact game JAR.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "view.sett.ui.standing.CatPopulation$3", remap = false)
public abstract class CatPopulationMixin {

    @Inject(method = "hover", at = @At("TAIL"))
    private void extraInfo$appendAnnualPopulationSums(GBox box, int stapleI, CallbackInfo ci) {
        HCLASS cl = extraInfo$getHClass();
        Race race = extraInfo$getRace();
        if (cl == null || race == null) {
            return;
        }
        int i = extraInfo$getHistoryIndex(stapleI);

        box.textLL("Annual Sums:");
        box.NL(8);
        int tot = 0;
        for (CAUSE_ARRIVE a : CAUSE_ARRIVES.ALL()) {
            int am = STATS.POP().COUNT.enters().get(a.index()).statistics(cl).history(race).getPeriodSum(-i - 16, 0);
            if (am > 0) {
                tot += abs(am);
                box.textL(a.name);
                box.tab(7);
                box.add(GFORMAT.iIncr(box.text(), am));
                box.NL();
            }
        }
        box.NL(4);
        for (CAUSE_LEAVE a : CAUSE_LEAVES.ALL()) {
            int am = STATS.POP().COUNT.leaves().get(a.index()).statistics(cl).history(race).getPeriodSum(-i - 16, 0);
            if (am > 0) {
                tot -= abs(am);
                box.textL(a.names);
                if (a.defaultStanding() > 0) {
                    box.tab(6).add(UI.icons().s.angry, GCOLOR.UI().BAD.hovered);
                }
                box.tab(7);
                box.add(GFORMAT.iIncr(box.text(), -am));
                box.NL();
            }
        }
        box.NL(4);
        box.textLL(Dic.¤¤Total);
        box.add(GFORMAT.iIncr(box.text(), tot));
        box.NL(4);
        box.sep();
    }

    private HCLASS extraInfo$getHClass() {
        return null;
    }

    private Race extraInfo$getRace() {
        return null;
    }

    private int extraInfo$getHistoryIndex(int stapleI) {
        return stapleI;
    }
}
