package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.modmixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.ExtraInfoLogistics;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Redirects {@code StatsEnv.sum_res} and {@code StatsEnv.sum_emp} reads in {@code UILogistics$AddRow_table2}
 * to {@link ExtraInfoLogistics}, avoiding static field injection on {@code StatsEnv}.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "view.ui.goods.UILogistics$AddRow_table2", remap = false)
public abstract class UILogisticsTable2Mixin {

    @Redirect(
        method = "<init>",
        at = @At(
            value = "FIELD",
            target = "Lsettlement/stats/colls/StatsEnv;sum_res:[[I",
            opcode = Opcodes.GETSTATIC
        )
    )
    private int[][] extraInfo$redirectSumRes() {
        return ExtraInfoLogistics.SUM_RES;
    }

    @Redirect(
        method = "<init>",
        at = @At(
            value = "FIELD",
            target = "Lsettlement/stats/colls/StatsEnv;sum_emp:[[I",
            opcode = Opcodes.GETSTATIC
        )
    )
    private int[][] extraInfo$redirectSumEmp() {
        return ExtraInfoLogistics.SUM_EMP;
    }
}
