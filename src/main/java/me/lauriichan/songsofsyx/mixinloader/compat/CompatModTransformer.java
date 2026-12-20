package me.lauriichan.songsofsyx.mixinloader.compat;

import me.lauriichan.songsofsyx.mixin.api.IModTransformer;
import me.lauriichan.songsofsyx.mixin.api.annotation.AutoRegister;

@AutoRegister
public class CompatModTransformer implements IModTransformer {

    @Override
    public void transform(ITransformableMod mod) {
        mod.addDependency(CompatConstant.ID);
    }

    @Override
    public boolean transforms(String modId) {
        return CompatConstant.COMPAT_IDS.contains(modId);
    }

}
