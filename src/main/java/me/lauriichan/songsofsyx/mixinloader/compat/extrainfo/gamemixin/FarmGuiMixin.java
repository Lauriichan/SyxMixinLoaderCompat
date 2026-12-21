package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoHelpers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.room.food.farm.FarmInstance;
import snake2d.util.gui.GuiSection;
import util.data.GETTER;
import util.gui.misc.GGrid;

/**
 * Replaces Extra Info's vanilla class override of {@code settlement.room.food.farm.Gui}:
 * appends yesterday's profit, value added, and profit-per-person panels to farm room panels.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "settlement.room.food.farm.Gui", remap = false)
public abstract class FarmGuiMixin {

    @Inject(method = "appendPanel", at = @At("TAIL"))
    private void extraInfo$appendFarmProfitPanels(GuiSection section, GGrid grid, GETTER<FarmInstance> getter, int x1, int y1, CallbackInfo ci) {
        ExtraInfoHelpers.appendFarmProfitPanels(section, getter);
    }
}
