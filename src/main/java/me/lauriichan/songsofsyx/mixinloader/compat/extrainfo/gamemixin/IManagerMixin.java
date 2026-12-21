package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoHelpers;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoUI;

import init.sprite.UI.UI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.clickable.CLICKABLE;
import snake2d.util.gui.renderable.RENDEROBJ;
import snake2d.util.sprite.SPRITE;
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

/**
 * Replaces Extra Info's vanilla class override of {@link IManager}:
 * registers Extra Info's UI tabs (recipes, values, logistics, maintenance, expenses, production, settings)
 * and appends their compact buttons aligned to the top bar.
 */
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
        int startX = s.body().x2() + 4;
        int startY = s.body().y1();
        int k = 0;
        extraInfo$addCompact(s, startX, startY, k++, this.extraInfo$recipes, UI.icons().s.money, null);
        extraInfo$addCompact(s, startX, startY, k++, this.extraInfo$values, UI.icons().s.money, null);
        extraInfo$addCompact(s, startX, startY, k++, this.extraInfo$allExpenses, ExtraInfoUI.cIcons().s.c_minus, null);
        extraInfo$addCompact(s, startX, startY, k++, this.extraInfo$allProduction, ExtraInfoUI.cIcons().s.c_plus, null);
        extraInfo$addCompact(s, startX, startY, k++, this.extraInfo$allMaintenance, UI.icons().s.degrade, ExtraInfoHelpers.createMaintValueStat());
    }

    @Unique
    private void extraInfo$addCompact(GuiSection s, int startX, int startY, int i, IFullView v, SPRITE icon, SPRITE vv) {
        RENDEROBJ p = bb(v, icon, vv);
        s.add(p, startX + (i / 2) * 37, startY + 24 * (i % 2));
    }
}
