package me.lauriichan.songsofsyx.mixinloader.compat.extrainfo.gamemixin;

import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixin.api.annotation.OnlyIf;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snake2d.util.datatypes.Coo;
import util.gui.misc.GBox;
import view.sett.MaintHover;
import view.subview.GameWindow;

/**
 * Replaces Extra Info's vanilla class override of {@code view.sett.ToolDefault}:
 * appends maintenance drag-selection info via {@link MaintHover} to the default tool hover box.
 */
@OnlyIf(mod = @Mod(CompatConstant.EXTRA_INFO_ID))
@Mixin(targets = "view.sett.ToolDefault", remap = false)
public abstract class ToolDefaultMixin {

    @Shadow
    private boolean dragging;

    @Shadow
    @Final
    private Coo dragCoo;

    @Inject(method = "hover", at = @At("TAIL"))
    private void extraInfo$appendMaintHover(GameWindow window, GBox box, CallbackInfo ci) {
        if (this.dragging) {
            String output = MaintHover.drag(this.dragCoo.x(), this.dragCoo.y(), window.tile().x(), window.tile().y());
            box.add(box.text().add(output));
        } else {
            MaintHover.not_drag();
        }
    }
}
