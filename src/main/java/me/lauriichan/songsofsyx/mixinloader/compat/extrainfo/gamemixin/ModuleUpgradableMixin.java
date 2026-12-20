package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import game.faction.FACTIONS;
import game.time.TIME;
import init.resources.RESOURCE;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.main.SETT;
import settlement.maintenance.ROOM_DEGRADER;
import settlement.room.main.RoomInstance;
import snake2d.util.gui.GUI_BOX;
import util.gui.misc.GBox;
import util.info.GFORMAT;

/**
 * Targets the upgrade button hover tooltip inside ModuleUpgradable.
 * Note: inner anonymous class ordinal may need verification against the exact game JAR.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "view.sett.ui.room.ModuleUpgradable$I$1", remap = false)
public abstract class ModuleUpgradableMixin {

    @Inject(method = "hoverInfoGet", at = @At("TAIL"))
    private void extraInfo$appendDailyUpgradeMaintenance(GUI_BOX text, CallbackInfo ci) {
        RoomInstance ins = extraInfo$getRoomInstance();
        if (ins == null) {
            return;
        }
        ROOM_DEGRADER deg = ins.degrader(ins.mX(), ins.mY());
        if (deg == null) {
            return;
        }
        GBox b = (GBox) text;
        double iso = ins.isolation(ins.mX(), ins.mY());
        double boost = SETT.MAINTENANCE().speed();
        double maintCost = 0;

        b.NL();
        b.textLL("Daily maintenance cost estimate:");
        b.NL(8);
        for (int ri = 0; ri < ins.blueprintI().constructor().resources(); ri++) {
            int am = ins.resAmount(ri, ins.upgrade() + 1) - ins.resAmount(ri, ins.upgrade());
            if (am <= 0) {
                continue;
            }
            RESOURCE res = deg.res(ri);
            double rate = -ROOM_DEGRADER.rateResource(boost, deg.base(), iso, am)
                * TIME.years().bitConversion(TIME.days()) / 16.0;
            double cost = rate * FACTIONS.player().trade.pricesBuy.get(res.tr());
            b.add(res.icon());
            b.add(GFORMAT.f0(b.text(), rate));
            b.textL(res.name);
            b.tab(6);
            b.add(GFORMAT.f0(b.text(), cost));
            b.textLL(" $");
            b.NL();
            maintCost += cost;
        }
        b.sep();
        b.textLL("Total Denari Cost");
        b.tab(6);
        b.add(GFORMAT.f0(b.text(), maintCost));
        b.textLL(" $");
    }

    private RoomInstance extraInfo$getRoomInstance() {
        // Placeholder: bind to the synthetic val$get field via @Shadow GETTER<RoomInstance> val$get;
        return null;
    }
}
