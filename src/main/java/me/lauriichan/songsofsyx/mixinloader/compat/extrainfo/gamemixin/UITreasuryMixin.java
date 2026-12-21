package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import init.race.RACES;
import init.race.Race;
import init.sprite.UI.UI;
import init.type.HCLASSES;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.stats.STATS;
import util.dic.ExtraInfoDic;
import util.gui.misc.GBox;
import util.gui.misc.GText;
import util.info.GFORMAT;
import view.keyboard.KEYS;
import view.ui.economy.UITreasury;

import static view.ui.goods.UIProduction.*;

/**
 * Replaces Extra Info's vanilla class override of {@code view.ui.economy.UITreasury}:
 * adds Extra Info's additional economy/treasury breakdown info.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = UITreasury.class, remap = false)
public abstract class UITreasuryMixin {

    @Inject(method = "hover", at = @At("TAIL"))
    private void extraInfo$appendTownEconomySummary(GBox b, CallbackInfo ci) {
        b.sep();
        b.add(GFORMAT.text(new GText(UI.FONT().S, 0), ExtraInfoDic.treasuryTop));
        b.NL();
        b.add(GFORMAT.text(new GText(UI.FONT().S, 0), ExtraInfoDic.treasuryMsg1)); b.tab(3);
        b.add(GFORMAT.text(new GText(UI.FONT().S, 0), ExtraInfoDic.treasuryMsg2)); b.tab(6);
        b.add(GFORMAT.text(new GText(UI.FONT().S, 0), ExtraInfoDic.treasuryMsg3)); b.tab(9);
        b.add(GFORMAT.text(new GText(UI.FONT().S, 0), ExtraInfoDic.treasuryMsg4));
        b.NL();

        b.add(GFORMAT.iIncr(new GText(UI.FONT().S, 0), (long) production())); b.tab(3);
        b.add(GFORMAT.iIncr(new GText(UI.FONT().S, 0), (long) consumption())); b.tab(6);
        b.add(GFORMAT.iIncr(new GText(UI.FONT().S, 0), (long) Math.round(production() + consumption()))); b.tab(9);
        b.add(GFORMAT.iIncr(new GText(UI.FONT().S, 0), (long) Math.round(net())));
        b.NL();

        double pop = 0;
        for (Race res : RACES.all()) {
            pop += STATS.POP().POP.data(HCLASSES.CITIZEN()).get(res);
        }
        if (pop > 0) {
            b.add(GFORMAT.iIncr(new GText(UI.FONT().S, 0), (long) (production() / pop))); b.tab(3);
            b.add(GFORMAT.iIncr(new GText(UI.FONT().S, 0), (long) (consumption() / pop))); b.tab(6);
            b.add(GFORMAT.iIncr(new GText(UI.FONT().S, 0), (long) Math.round((production() + consumption()) / pop))); b.tab(9);
            b.add(GFORMAT.iIncr(new GText(UI.FONT().S, 0), (long) Math.round(net() / pop)));
        }
        b.sep();

        GText tmp = new GText(UI.FONT().S, 0);
        GFORMAT.text(tmp, ExtraInfoDic.treasuryTip);
        tmp.insert(0, KEYS.MAIN().UNDO.repr());
        b.add(tmp);
        b.NL();

        if (KEYS.MAIN().UNDO.isPressed()) {
            b.sep();
            b.add(GFORMAT.text(new GText(UI.FONT().S, 0), ExtraInfoDic.treasuryInfo));
        }
    }
}
