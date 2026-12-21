package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoHelpers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.room.main.RoomInstance;
import snake2d.util.gui.GuiSection;
import util.data.GETTER;

/**
 * Replaces Extra Info's vanilla class override of {@code view.sett.ui.room.ModuleIndustry$I}:
 * appends yesterday's profit, value added, and profit-per-person panels to industry room panels.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "view.sett.ui.room.ModuleIndustry$I", remap = false)
public abstract class ModuleIndustryMixin {

    @Inject(method = "appendPanel", at = @At("TAIL"))
    private void extraInfo$appendProfitPanels(GuiSection section, GETTER<RoomInstance> get, int x1, int y1, CallbackInfo ci) {
        ExtraInfoHelpers.appendIndustryProfitPanels(section, get);
    }
}
