package me.lauriichan.songsofsyx.mixinloader.compat.betterresourcetooltips.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import init.resources.RESOURCE;
import init.resources.RESOURCEPatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snake2d.util.gui.GUI_BOX;
import util.gui.misc.GBox;
import util.info.GFORMAT;
import view.keyboard.KEYS;

/**
 * Replaces Better Resource Tooltips' vanilla class override of {@link RESOURCE}:
 * injects production, consumption, daily net, and capacity reports into {@code hoverDetailed}.
 */
@OnlyIf(mod = @Mod(CompatConstant.BETTER_RESOURCE_TOOLTIPS_ID))
@Mixin(value = RESOURCE.class, remap = false)
public abstract class ResourceMixin {

    @Shadow
    public abstract void hover(GUI_BOX box);

    @Inject(
        method = "hoverDetailed",
        at = @At(
            value = "INVOKE",
            target = "Linit/resources/RESOURCE;hover(Lsnake2d/util/gui/GUI_BOX;)V",
            shift = At.Shift.AFTER
        ),
        cancellable = true
    )
    private void brt$addResourceReports(GUI_BOX box, CallbackInfo ci) {
        RESOURCE self = (RESOURCE) (Object) this;
        GBox b = (GBox) box;

        double prod;
        double cons;
        if (KEYS.MAIN().MOD.isPressed()) {
            prod = RESOURCEPatch.addProductionReport(self, b);
            RESOURCEPatch.addProductionReportDetail(self, b);
            cons = RESOURCEPatch.addConsumptionReport(self, b);
            RESOURCEPatch.addConsumptionReportDetail(self, b);
        } else {
            prod = RESOURCEPatch.addProductionReport(self, b);
            cons = RESOURCEPatch.addConsumptionReport(self, b);
        }

        double daily = prod - cons;
        b.textLL("Daily:");
        b.tab(6);
        b.add(GFORMAT.iIncr(b.text(), (long) Math.ceil(daily)));
        b.NL();

        b.sep();
        RESOURCEPatch.addCapacityReport(self, b);

        if (KEYS.MAIN().MOD.isPressed()) {
            // When MOD key is held, skip the remaining vanilla stockpile/spoilage breakdown.
            ci.cancel();
        }
    }
}
