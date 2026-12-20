package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import game.GAME;
import init.resources.RESOURCE;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import util.dic.ExtraInfoDic;
import util.gui.misc.GText;
import util.info.GFORMAT;

/**
 * Targets the trade history GStat inside RRow.
 * Note: inner anonymous class ordinal may need verification against the exact game JAR.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "view.ui.economy.RRow$TradeDiagram$1", remap = false)
public abstract class RRowMixin {

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void extraInfo$addMultiYearTradeSums(GText text, CallbackInfo ci) {
        RESOURCE res = extraInfo$getResource();
        if (res == null) {
            return;
        }
        GFORMAT.text(text, ExtraInfoDic.year3);
        GFORMAT.iIncr(text, GAME.player().trade.inExported.history(res.tr()).getPeriodSum(-48, 0)
            - GAME.player().trade.outImported.history(res.tr()).getPeriodSum(-48, 0));
        GFORMAT.text(text, ExtraInfoDic.year1);
        GFORMAT.iIncr(text, GAME.player().trade.inExported.history(res.tr()).getPeriodSum(-16, 0)
            - GAME.player().trade.outImported.history(res.tr()).getPeriodSum(-16, 0));
        GFORMAT.text(text, ExtraInfoDic.yesterday);
        GFORMAT.iIncr(text, GAME.player().trade.inExported.history(res.tr()).get(1)
            - GAME.player().trade.outImported.history(res.tr()).get(1));
        ci.cancel();
    }

    private RESOURCE extraInfo$getResource() {
        // Placeholder: bind to synthetic val$res via @Shadow RESOURCE val$res;
        return null;
    }
}
