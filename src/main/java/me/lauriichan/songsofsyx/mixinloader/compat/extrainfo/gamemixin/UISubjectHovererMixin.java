package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.entity.humanoid.Humanoid;
import settlement.stats.STATS;
import util.gui.misc.GBox;
import util.info.GFORMAT;

import static java.lang.Math.round;

/**
 * Replaces Extra Info's vanilla class override of {@code view.sett.UISubjectHoverer}:
 * appends Extra Info's extra subject/citizen details to the hover tooltip.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "view.sett.ui.subject.UISubjectHoverer", remap = false)
public abstract class UISubjectHovererMixin {

    @Inject(method = "hover", at = @At("TAIL"))
    private void extraInfo$appendSubjectDetails(Humanoid h, GBox text, CallbackInfo ci) {
        if (h.indu() != null) {
            text.add(GFORMAT.text(text.text(), "Age: " + (int) round(STATS.POP().age.years.getD(h.indu()))));
            text.NL();
        }
        if (STATS.RELIGION().getter.get(h.indu()) != null) {
            text.add(GFORMAT.text(text.text(), "Religion: " + STATS.RELIGION().getter.get(h.indu()).religion.info.name));
            text.NL();
        }
        if (STATS.BATTLE().DIV.get(h) != null && STATS.BATTLE().DIV.get(h).info != null) {
            text.add(GFORMAT.text(text.text(), "Division: " + STATS.BATTLE().DIV.get(h).info.name()));
            text.NL();
        }
        if (STATS.WORK().EMPLOYED.get(h) != null) {
            text.add(GFORMAT.text(text.text(), "Works at " + STATS.WORK().EMPLOYED.get(h).name()));
            text.NL();
        }
        if (!STATS.HOME().GETTER.has(h)) {
            text.add(GFORMAT.text(text.text(), "Homeless!"));
            text.NL();
        }
    }
}
