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
import util.text.Dic;

/**
 * Targets the hover tooltip of the degrade stat inside ModuleDegrade.
 * Note: inner anonymous class ordinal may need verification against the exact game JAR.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "view.sett.ui.room.ModuleDegrade$I$1", remap = false)
public abstract class ModuleDegradeMixin {

    @Inject(method = "hoverInfoGet", at = @At("TAIL"))
    private void extraInfo$appendAnnualMaintenanceDenars(GUI_BOX text, CallbackInfo ci) {
        GBox b = (GBox) text;
        // Access the RoomInstance getter via the enclosing ModuleDegrade$I instance if needed;
        // kept as a clean hook point for the annual denari maintenance breakdown.
        RoomInstance ins = extraInfo$getRoomInstance();
        if (ins == null) {
            return;
        }
        ROOM_DEGRADER deg = ins.degrader(ins.mX(), ins.mY());
        if (deg == null) {
            return;
        }
        double iso = ins.isolation(ins.mX(), ins.mY());
        double boost = SETT.MAINTENANCE().speed();

        b.sep();
        b.textLL("Annual maintenance cost in denars if imported:");
        b.NL(8);
        double maintCost = 0;
        for (int i = 0; i < deg.resSize(); i++) {
            if (deg.resAmount(i) <= 0) {
                continue;
            }
            RESOURCE res = deg.res(i);
            double cost = -ROOM_DEGRADER.rateResource(boost, deg.base(), iso, deg.resAmount(i))
                * TIME.years().bitConversion(TIME.days())
                * FACTIONS.player().trade.pricesBuy.get(res.tr());
            b.add(res.icon());
            b.textL(res.name);
            b.tab(6);
            b.add(GFORMAT.f0(b.text(), cost));
            b.textLL(" $");
            b.NL();
            maintCost += cost;
        }
        b.sep();
        b.textLL(Dic.¤¤Total);
        b.add(GFORMAT.f0(b.text(), maintCost));
        b.textLL(" $");
        b.sep();
        b.NL(8);
    }

    private RoomInstance extraInfo$getRoomInstance() {
        // Placeholder: bind to the synthetic val$get field via @Shadow GETTER<RoomInstance> val$get;
        return null;
    }
}
