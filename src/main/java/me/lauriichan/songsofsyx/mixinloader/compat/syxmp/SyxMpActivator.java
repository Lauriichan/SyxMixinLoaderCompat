package me.lauriichan.songsofsyx.mixinloader.compat.syxmp;

import me.lauriichan.songsofsyx.mixin.api.ILibraryLoader;
import me.lauriichan.songsofsyx.mixin.api.IMixinActivator;
import me.lauriichan.songsofsyx.mixin.api.IMixinAgentAccess;
import me.lauriichan.songsofsyx.mixin.api.IMod;
import me.lauriichan.songsofsyx.mixin.api.IModDescription;
import me.lauriichan.songsofsyx.mixin.api.ModManager;
import me.lauriichan.songsofsyx.mixin.api.annotation.AutoRegister;
import me.lauriichan.songsofsyx.mixin.api.annotation.Mod;
import me.lauriichan.songsofsyx.mixinloader.compat.CompatConstant;
import syxmp.boot.TestTools;

import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

@AutoRegister
public final class SyxMpActivator implements IMixinActivator {

    @Override
    public void load(IMod mod, ILibraryLoader libraryLoader, IMixinAgentAccess agentAccess) {
        Optional<? extends IMod> syxMpOpt = ModManager.get().findMod(CompatConstant.SYXMP_ID, Mod.SearchMode.ID);
        if (syxMpOpt.isEmpty()) {
            return;
        }
        IMod syxMp = syxMpOpt.get();
        ClassLoader syxMpLoader = syxMp.loader() instanceof ClassLoader cl
            ? cl
            : SyxMpActivator.class.getClassLoader();
        try {
            IModDescription.Version version = ModManager.get().gameVersion();
            String gameVersion = version != null
                ? version.major() + "." + version.minor() + "." + version.patch()
                : null;
            if (gameVersion != null) {
                Field currentField = TestTools.class.getDeclaredField("current");
                currentField.setAccessible(true);
                currentField.set(null, new TestTools() {
                    @Override
                    public String gameVersion() {
                        return gameVersion;
                    }
                });
            }
            Class<?> agentClass = Class.forName("syxmp.boot.Agent", true, syxMpLoader);
            Method start = agentClass.getMethod("start", Instrumentation.class);
            start.invoke(null, agentAccess.instrumentation());
            mod.loader().logger().info("Started SyxMP agent via MixinLoader instrumentation (game version: {})", gameVersion);
        } catch (Throwable t) {
            mod.loader().logger().error("Failed to start SyxMP agent via MixinLoader", t);
        }
    }
}
