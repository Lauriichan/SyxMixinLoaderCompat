package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoUI;

import game.faction.FACTIONS;
import init.resources.RESOURCE;
import init.resources.RESOURCES;
import init.sprite.UI.UI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settlement.main.SETT;
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.clickable.CLICKABLE;
import snake2d.util.gui.renderable.RENDEROBJ;
import snake2d.util.sprite.SPRITE;
import util.gui.misc.GStat;
import util.gui.misc.GText;
import util.info.GFORMAT;
import view.ui.UIView;
import view.ui.goods.UIExpenses;
import view.ui.goods.UILogistics;
import view.ui.goods.UIMaintenance;
import view.ui.goods.UIModSettings;
import view.ui.goods.UIProduction;
import view.ui.goods.UIRecipes;
import view.ui.goods.UIValues;
import view.ui.manage.IFullView;
import view.ui.manage.IManager;

@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = IManager.class, remap = false)
public abstract class IManagerMixin {

    @Shadow
    protected abstract CLICKABLE bb(IFullView v, SPRITE icon, SPRITE vv);

    @Unique
    private UIRecipes extraInfo$recipes;
    @Unique
    private UIValues extraInfo$values;
    @Unique
    private UILogistics extraInfo$logistics;
    @Unique
    private UIMaintenance extraInfo$allMaintenance;
    @Unique
    private UIExpenses extraInfo$allExpenses;
    @Unique
    private UIProduction extraInfo$allProduction;
    @Unique
    private UIModSettings extraInfo$modSettings;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void extraInfo$registerExtraTabs(UIView view, CallbackInfo ci) {
        this.extraInfo$recipes = new UIRecipes();
        this.extraInfo$values = new UIValues();
        this.extraInfo$logistics = new UILogistics();
        this.extraInfo$allMaintenance = new UIMaintenance();
        this.extraInfo$allExpenses = new UIExpenses();
        this.extraInfo$allProduction = new UIProduction();
        this.extraInfo$modSettings = new UIModSettings();
    }

    @Inject(method = "butt", at = @At("RETURN"))
    private void extraInfo$appendTopBarButtons(CallbackInfoReturnable<GuiSection> cir) {
        GuiSection s = cir.getReturnValue();
        GuiSection extra = new GuiSection();
        int k = 0;
        extraInfo$addCompact(extra, k++, this.extraInfo$recipes, UI.icons().s.money, null);
        extraInfo$addCompact(extra, k++, this.extraInfo$values, UI.icons().s.money, null);
        extraInfo$addCompact(extra, k++, this.extraInfo$allExpenses, ExtraInfoUI.cIcons().s.c_minus, null);
        extraInfo$addCompact(extra, k++, this.extraInfo$allProduction, ExtraInfoUI.cIcons().s.c_plus, null);
        extraInfo$addCompact(extra, k++, this.extraInfo$allMaintenance, UI.icons().s.degrade, new GStat() {
            @Override
            public void update(GText text) {
                GFORMAT.i(text, (long) extraInfo$maintValue());
                text.errorify();
            }
        });
        s.addRightC(4, extra);
    }

    @Unique
    private void extraInfo$addCompact(GuiSection s, int i, IFullView v, SPRITE icon, SPRITE vv) {
        RENDEROBJ p = bb(v, icon, vv);
        s.add(p, (i / 2) * 37, 24 * (i % 2));
    }

    @Unique
    private static double extraInfo$maintValue() {
        double valueCosts = 0;
        for (RESOURCE res : RESOURCES.ALL()) {
            double est = SETT.MAINTENANCE().estimateGlobal(res);
            if (est != 0) {
                valueCosts += est * FACTIONS.PRICE().get(res.tr());
            }
        }
        return valueCosts;
    }
}
