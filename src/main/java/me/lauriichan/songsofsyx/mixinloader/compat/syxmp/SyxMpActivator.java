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
import org.spongepowered.asm.logging.ILogger;
import syxmp.boot.TestTools;

import java.lang.instrument.Instrumentation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Boots SyxMP's ASM agent through MixinLoader's {@link Instrumentation} instead of SyxMP's own
 * {@code -javaagent} launcher, supplies the active game version from {@link ModManager}, and
 * forwards JNA's JUL logs to SyxMP's mod logger.
 */
@AutoRegister
public final class SyxMpActivator implements IMixinActivator {

    @Override
    public void load(IMod mod, ILibraryLoader libraryLoader, IMixinAgentAccess agentAccess) {
        Optional<? extends IMod> syxMpOpt = ModManager.get().findMod(CompatConstant.SYXMP_ID, Mod.SearchMode.ID);
        if (syxMpOpt.isEmpty()) {
            return;
        }
        IMod syxMp = syxMpOpt.get();
        redirectJnaLogger(syxMp.loader().logger());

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

    private static void redirectJnaLogger(ILogger target) {
        Logger jnaLogger = Logger.getLogger("com.sun.jna");
        jnaLogger.setUseParentHandlers(false);
        jnaLogger.setLevel(Level.WARNING);
        jnaLogger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                if (record == null || !isLoggable(record)) {
                    return;
                }
                String msg = "[JNA] " + record.getMessage();
                Throwable thrown = record.getThrown();
                int lvl = record.getLevel().intValue();
                if (lvl >= Level.SEVERE.intValue()) {
                    if (thrown != null) target.error(msg, thrown);
                    else target.error(msg);
                } else if (lvl >= Level.WARNING.intValue()) {
                    if (thrown != null) target.warn(msg, thrown);
                    else target.warn(msg);
                } else if (lvl >= Level.INFO.intValue()) {
                    if (thrown != null) target.info(msg, thrown);
                    else target.info(msg);
                } else {
                    if (thrown != null) target.debug(msg, thrown);
                    else target.debug(msg);
                }
            }

            @Override
            public void flush() {}

            @Override
            public void close() {}
        });
    }
}
