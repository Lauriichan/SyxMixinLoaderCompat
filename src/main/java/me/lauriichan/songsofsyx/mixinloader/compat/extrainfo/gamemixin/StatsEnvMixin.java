package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoLogistics;

import game.time.TIME;
import init.resources.RESOURCE;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.entity.humanoid.Humanoid;
import settlement.stats.colls.StatsEnv;

/**
 * Replaces Extra Info's vanilla class override of {@code settlement.stats.colls.StatsEnv}:
 * populates {@code ExtraInfoLogistics} summary tables during environment stats updates.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = StatsEnv.class, remap = false)
public abstract class StatsEnvMixin {

    @Unique
    private int extraInfo$prevDay = 0;

    @Inject(method = "update16", at = @At("HEAD"))
    private void extraInfo$trackCarriedResources(Humanoid h, int updateI, boolean day, int ui, CallbackInfo ci) {
        int currDay = ((int) TIME.currentSecond()) / (int) TIME.days().bitSeconds();
        if (ExtraInfoLogistics.firstRun) {
            ExtraInfoLogistics.interval = 0;
            ExtraInfoLogistics.firstRun = false;
            this.extraInfo$prevDay = currDay;
        }
        if (this.extraInfo$prevDay != currDay) {
            ExtraInfoLogistics.interval++;
            if (ExtraInfoLogistics.interval >= ExtraInfoLogistics.SUM_RES[0].length) {
                ExtraInfoLogistics.interval = 0;
            }
            for (int i = 0; i < ExtraInfoLogistics.SUM_RES.length; i++) {
                ExtraInfoLogistics.SUM_RES[i][ExtraInfoLogistics.interval] = 0;
                ExtraInfoLogistics.SUM_EMP[i][ExtraInfoLogistics.interval] = 0;
            }
        }
        RESOURCE resource = h.ai().resourceCarried();
        if (resource != null) {
            ExtraInfoLogistics.SUM_RES[resource.index()][ExtraInfoLogistics.interval] += h.ai().resourceA();
            ExtraInfoLogistics.SUM_EMP[resource.index()][ExtraInfoLogistics.interval] += 1;
        }
        this.extraInfo$prevDay = currDay;
    }
}
