package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo;

import game.faction.FACTIONS;
import init.resources.RESOURCE;
import init.resources.RESOURCES;
import settlement.main.SETT;
import settlement.room.food.farm.FarmInstance;
import settlement.room.food.farm.ROOM_FARM;
import settlement.room.food.farm.Util;
import settlement.room.food.orchard.ROOM_ORCHARD;
import settlement.room.industry.module.ROOM_IDATA_INSTANCE;
import settlement.room.main.RoomInstance;
import snake2d.util.datatypes.AREA;
import snake2d.util.datatypes.DIR;
import snake2d.util.gui.GUI_BOX;
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.Hoverable.HOVERABLE;
import snake2d.util.gui.renderable.RENDEROBJ;
import snake2d.util.sets.Bitsmap2D;
import snake2d.util.sprite.SPRITE;
import util.data.GETTER;
import util.gui.misc.GBox;
import util.gui.misc.GHeader;
import util.gui.misc.GStat;
import util.gui.misc.GText;
import util.info.GFORMAT;
import view.sett.IDebugPanelSett;
import view.tool.PLACABLE;
import view.tool.PLACER_TYPE;
import view.tool.PlacableMulti;

import static view.sett.ui.room.ProfitCalc.*;

/**
 * Non-mixin helper holding anonymous inner classes (UI panels, stats, debug placers) for Extra Info
 * mixins, because Mixin renames anonymous classes inside {@code @Mixin} types to {@code $Anonymous$<hash>}
 * which cannot be loaded by MixinLoader's agent transformer.
 */
public final class ExtraInfoHelpers {

    private static final CharSequence EXTRA_PROFIT_1 = "Yesterday's Profit";
    private static final CharSequence EXTRA_PROFIT_2 = "Yesterday's Value added";
    private static final CharSequence EXTRA_PROFIT_3 = "Profit per person";

    private ExtraInfoHelpers() {
        throw new UnsupportedOperationException();
    }

    public static void addFishPlacer(Bitsmap2D map, String name, int bit) {
        PLACABLE undo = new PlacableMulti(name + " undo") {
            @Override
            public void place(int tx, int ty, AREA area, PLACER_TYPE type) {
                map.set(tx, ty, bit);
            }

            @Override
            public CharSequence isPlacable(int tx, int ty, AREA area, PLACER_TYPE type) {
                return map.is(tx, ty) ? null : E;
            }
        };
        PLACABLE p = new PlacableMulti(name) {
            @Override
            public void place(int tx, int ty, AREA area, PLACER_TYPE type) {
                map.set(tx, ty, bit);
            }

            @Override
            public CharSequence isPlacable(int tx, int ty, AREA area, PLACER_TYPE type) {
                return null;
            }

            @Override
            public PLACABLE getUndo() {
                return undo;
            }
        };
        IDebugPanelSett.add(p);
    }

    public static SPRITE createMaintValueStat() {
        return new GStat() {
            @Override
            public void update(GText text) {
                GFORMAT.i(text, (long) maintValue());
                text.errorify();
            }
        };
    }

    private static double maintValue() {
        double valueCosts = 0;
        for (RESOURCE res : RESOURCES.ALL()) {
            double est = SETT.MAINTENANCE().estimateGlobal(res);
            if (est != 0) {
                valueCosts += est * FACTIONS.PRICE().get(res.tr());
            }
        }
        return valueCosts;
    }

    public static void appendIndustryProfitPanels(GuiSection section, GETTER<RoomInstance> get) {
        addProfitPanel(section, () -> refresh(get), EXTRA_PROFIT_1, 1);
        addProfitPanel(section, () -> refresh(get), EXTRA_PROFIT_2, 2);
        addProfitPanel(section, () -> refresh(get), EXTRA_PROFIT_3, 3);
    }

    public static void appendFarmProfitPanels(GuiSection section, GETTER<FarmInstance> getter) {
        Runnable refresher = () -> {
            FarmInstance ins = getter.get();
            ROOM_FARM farm = (ROOM_FARM) ins.blueprintI();
            refresh2(
                farm.industries().get(0).outs().get(0),
                Util.prevHarvest(ins),
                ins.blueprint().employment(),
                ins.employees()
            );
        };
        addProfitPanel(section, refresher, EXTRA_PROFIT_1, 1);
        addProfitPanel(section, refresher, EXTRA_PROFIT_2, 2);
        addProfitPanel(section, refresher, EXTRA_PROFIT_3, 3);
    }

    public static void appendOrchardProfitPanels(GuiSection section, GETTER<?> getter) {
        Runnable refresher = () -> {
            RoomInstance ins = (RoomInstance) getter.get();
            ROOM_ORCHARD orchard = (ROOM_ORCHARD) ins.blueprintI();
            refresh3(
                orchard.industries().get(0).outs().get(0),
                (int) orchard.industries().get(0).outs().get(0).yearPrev.get((ROOM_IDATA_INSTANCE) ins),
                ins.blueprint().employment(),
                ins.employees()
            );
        };
        addProfitPanel(section, refresher, EXTRA_PROFIT_1, 1);
        addProfitPanel(section, refresher, EXTRA_PROFIT_2, 2);
        addProfitPanel(section, refresher, EXTRA_PROFIT_3, 3);
    }

    private static void addProfitPanel(GuiSection section, Runnable refresher, CharSequence title, int mode) {
        GuiSection all = new GuiSection() {
            @Override
            public void hoverInfoGet(GUI_BOX text) {
                GBox b = (GBox) text;
                refresher.run();
                if (mode == 1) {
                    b.textLL("Profit from buying inputs and selling outputs");
                    b.NL();
                    row(b, "Revenue", (long) revenue);
                    row(b, "Input costs", (long) inputs);
                    row(b, "Maintenance", (long) maintenance);
                    row(b, "Tools", (long) tools);
                    row(b, "Profit", (long) profit1);
                    row(b, "Profit per employee", (long) ppp1);
                } else if (mode == 2) {
                    b.textLL("Value added by making things for yourself");
                    b.NL();
                    row(b, "Denari saved by not importing", (long) saved);
                    row(b, "Input costs", (long) inputs);
                    row(b, "Maintenance", (long) maintenance);
                    row(b, "Tools", (long) tools);
                    row(b, "Value Added", (long) profit2);
                    row(b, "Profit per employee", (long) ppp2);
                } else {
                    b.textLL("Estimate of actual profit based on 'for self' and 'for sale' weighted average.");
                    b.NL();
                    b.textLL("Assumes you trade for everything this industry doesn't make!");
                    b.NL();
                    b.add(GFORMAT.text(b.text(), "Percent of value used for self."));
                    b.tab(7);
                    b.add(GFORMAT.text(b.text(), (int) (percent_for_self * 100) + "%"));
                    b.NL();
                    row(b, "Weighted average revenue", (long) weighted_average);
                    row(b, "Input costs", (long) inputs);
                    row(b, "Maintenance", (long) maintenance);
                    row(b, "Tools", (long) tools);
                    row(b, "Estimated profit", (long) profit3);
                    row(b, "Profit per employee", (long) ppp3);
                }
            }
        };
        all.addDownC(2, profitDisplay(refresher, mode));
        all.addRelBody(2, DIR.N, new GHeader(title));
        section.addRelBody(4, DIR.S, all);
    }

    private static void row(GBox b, String label, long value) {
        b.add(GFORMAT.text(b.text(), label));
        b.tab(7);
        b.add(GFORMAT.iIncr(b.text(), value));
        b.NL();
    }

    private static RENDEROBJ profitDisplay(Runnable refresher, int mode) {
        GuiSection s = new GuiSection();
        HOVERABLE h = new GStat() {
            @Override
            public void update(GText text) {
                refresher.run();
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
