package me.lauriichan.songsofsyx.mixinloader.compat.industryinsights.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import settlement.room.main.RoomBlueprint;
import snake2d.util.sets.LISTE;
import thalassicus.industryInsights.ThalIndustryInsightsModule;
import view.sett.ui.room.UIRoomModule;

/**
 * Replaces Industry Insights' vanilla class override of {@code view.sett.ui.room.Modules}:
 * appends {@link ThalIndustryInsightsModule} after {@code RoomBlueprint.appendView}.
 */
@OnlyIf(mod = @Mod(CompatConstant.INDUSTRY_INSIGHTS_ID))
@Mixin(targets = "view.sett.ui.room.Modules", remap = false)
public abstract class ModulesMixin {

    @Redirect(
        method = "get",
        at = @At(
            value = "INVOKE",
            target = "Lsettlement/room/main/RoomBlueprint;appendView(Lsnake2d/util/sets/LISTE;)V"
        )
    )
    private void industryInsights$appendViewLast(RoomBlueprint blueprint, LISTE<UIRoomModule> list) {
        blueprint.appendView(list);
        ThalIndustryInsightsModule.appendViewLast(blueprint, list);
    }
}
