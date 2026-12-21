package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoHelpers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snake2d.util.gui.GuiSection;
import util.data.GETTER;
import util.gui.misc.GGrid;

/**
 * Replaces Extra Info's vanilla class override of {@code settlement.room.food.orchard.Gui}:
 * appends yesterday's profit, value added, and profit-per-person panels to orchard room panels.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "settlement.room.food.orchard.Gui", remap = false)
public abstract class OrchardGuiMixin {

    @Inject(method = "appendPanel", at = @At("TAIL"))
    private void extraInfo$appendOrchardProfitPanels(GuiSection section, GGrid grid, GETTER<?> getter, int x1, int y1, CallbackInfo ci) {
        ExtraInfoHelpers.appendOrchardProfitPanels(section, getter);
    }
}
