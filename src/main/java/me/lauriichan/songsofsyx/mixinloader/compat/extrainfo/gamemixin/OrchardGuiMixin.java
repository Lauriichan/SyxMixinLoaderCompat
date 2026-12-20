package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.room.food.orchard.ROOM_ORCHARD;
import settlement.room.industry.module.ROOM_IDATA_INSTANCE;
import settlement.room.main.RoomInstance;
import snake2d.util.datatypes.DIR;
import snake2d.util.gui.GUI_BOX;
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.Hoverable.HOVERABLE;
import snake2d.util.gui.renderable.RENDEROBJ;
import util.data.GETTER;
import util.gui.misc.GBox;
import util.gui.misc.GGrid;
import util.gui.misc.GHeader;
import util.gui.misc.GStat;
import util.gui.misc.GText;
import util.info.GFORMAT;

import static view.sett.ui.room.ProfitCalc.*;

@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "settlement.room.food.orchard.Gui", remap = false)
public abstract class OrchardGuiMixin {

    @Unique
    private static final CharSequence EXTRA_PROFIT_1 = "Yesterday's Profit";
    @Unique
    private static final CharSequence EXTRA_PROFIT_2 = "Yesterday's Value added";
    @Unique
    private static final CharSequence EXTRA_PROFIT_3 = "Profit per person";

    @Inject(method = "appendPanel", at = @At("TAIL"))
    private void extraInfo$appendOrchardProfitPanels(GuiSection section, GGrid grid, GETTER<?> getter, int x1, int y1, CallbackInfo ci) {
        extraInfo$addPanel(section, getter, EXTRA_PROFIT_1, 1);
        extraInfo$addPanel(section, getter, EXTRA_PROFIT_2, 2);
        extraInfo$addPanel(section, getter, EXTRA_PROFIT_3, 3);
    }

    @Unique
    private void extraInfo$refresh(RoomInstance ins) {
        ROOM_ORCHARD orchard = (ROOM_ORCHARD) ins.blueprintI();
        refresh3(
            orchard.industries().get(0).outs().get(0),
            (int) orchard.industries().get(0).outs().get(0).yearPrev.get((ROOM_IDATA_INSTANCE) ins),
            ins.blueprint().employment(),
            ins.employees()
        );
    }

    @Unique
    private void extraInfo$addPanel(GuiSection section, GETTER<?> getter, CharSequence title, int mode) {
        GuiSection all = new GuiSection() {
            @Override
            public void hoverInfoGet(GUI_BOX text) {
                GBox b = (GBox) text;
                extraInfo$refresh((RoomInstance) getter.get());
                if (mode == 1) {
                    b.textLL("Profit from buying inputs and selling outputs");
                    b.NL();
                    extraInfo$row(b, "Revenue", (long) revenue);
                    extraInfo$row(b, "Input costs", (long) inputs);
                    extraInfo$row(b, "Maintenance", (long) maintenance);
                    extraInfo$row(b, "Tools", (long) tools);
                    extraInfo$row(b, "Profit", (long) profit1);
                    extraInfo$row(b, "Profit per employee", (long) ppp1);
                } else if (mode == 2) {
                    b.textLL("Value added by making things for yourself");
                    b.NL();
                    extraInfo$row(b, "Denari saved by not importing", (long) saved);
                    extraInfo$row(b, "Input costs", (long) inputs);
                    extraInfo$row(b, "Maintenance", (long) maintenance);
                    extraInfo$row(b, "Tools", (long) tools);
                    extraInfo$row(b, "Value Added", (long) profit2);
                    extraInfo$row(b, "Profit per employee", (long) ppp2);
                } else {
                    b.textLL("Estimate of actual profit based on 'for self' and 'for sale' weighted average.");
                    b.NL();
                    b.textLL("Assumes you trade for everything this industry doesn't make!");
                    b.NL();
                    b.add(GFORMAT.text(b.text(), "Percent of value used for self."));
                    b.tab(7);
                    b.add(GFORMAT.text(b.text(), (int) (percent_for_self * 100) + "%"));
                    b.NL();
                    extraInfo$row(b, "Weighted average revenue", (long) weighted_average);
                    extraInfo$row(b, "Input costs", (long) inputs);
                    extraInfo$row(b, "Maintenance", (long) maintenance);
                    extraInfo$row(b, "Tools", (long) tools);
                    extraInfo$row(b, "Estimated profit", (long) profit3);
                    extraInfo$row(b, "Profit per employee", (long) ppp3);
                }
            }
        };
        all.addDownC(2, extraInfo$profitDisplay(getter, mode));
        all.addRelBody(2, DIR.N, new GHeader(title));
        section.addRelBody(4, DIR.S, all);
    }

    @Unique
    private static void extraInfo$row(GBox b, String label, long value) {
        b.add(GFORMAT.text(b.text(), label));
        b.tab(7);
        b.add(GFORMAT.iIncr(b.text(), value));
        b.NL();
    }

    @Unique
    private RENDEROBJ extraInfo$profitDisplay(GETTER<?> getter, int mode) {
        GuiSection s = new GuiSection();
        HOVERABLE h = new GStat() {
            @Override
            public void update(GText text) {
                extraInfo$refresh((RoomInstance) getter.get());
                int val = mode == 1 ? (int) profit1 : (mode == 2 ? (int) profit2 : (int) ppp3);
                GFORMAT.iIncr(text, val);
            }
        }.r();
        s.addRightC(6, h);
        s.body().incrW(48);
        s.pad(4);
        return s;
    }
}
