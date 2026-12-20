package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settlement.tilemap.terrain.TWater;
import snake2d.util.datatypes.AREA;
import snake2d.util.sets.Bitsmap2D;
import view.sett.IDebugPanelSett;
import view.tool.PLACABLE;
import view.tool.PLACER_TYPE;
import view.tool.PlacableMulti;

@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(value = TWater.class, remap = false)
public abstract class TWaterMixin {

    @Shadow
    @Final
    public Bitsmap2D fishAmount;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void extraInfo$addFishDebugPlacers(CallbackInfo ci) {
        for (int bit = 0; bit < 16; bit++) {
            String name = "Fish " + String.format("%02d", bit);
            extraInfo$addFishPlacer(this.fishAmount, name, bit);
        }
    }

    @Unique
    private static void extraInfo$addFishPlacer(Bitsmap2D map, String name, int bit) {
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
}
