package net.denlille.worldgen_guard.util;

import net.denlille.worldgen_guard.WorldgenGuard;
import net.denlille.worldgen_guard.config.ModConfigs;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public final class WorldgenGuardStats {

    private static final long SUMMARY_EVERY = 500L;

    private static final AtomicBoolean firstDecorationLogged = new AtomicBoolean(false);
    private static final AtomicLong dropResourcesCancelled = new AtomicLong();
    private static final AtomicLong setChangedCancelled = new AtomicLong();
    private static final AtomicLong crossChunkReadsLogged = new AtomicLong();

    private WorldgenGuardStats() {}

    public static void onFirstDecoration() {
        if (firstDecorationLogged.compareAndSet(false, true) && ModConfigs.DEBUG_LOGGING.get()) {
            WorldgenGuard.LOGGER.info(
                    "[Worldgen Guard] ChunkGenerator.applyBiomeDecoration intercepted on thread '{}'. WorldgenContext is now active during chunk decoration.",
                    Thread.currentThread().getName()
            );
        }
    }

    public static void onDropResourcesCancelled() {
        long count = dropResourcesCancelled.incrementAndGet();
        if (count == 1L) {
            WorldgenGuard.LOGGER.info(
                    "[Worldgen Guard] First Block.dropResources cancelled during worldgen. Caller: {}",
                    findCallerMod()
            );
        } else if (count % SUMMARY_EVERY == 0L && ModConfigs.DEBUG_LOGGING.get()) {
            WorldgenGuard.LOGGER.info(
                    "[Worldgen Guard] Block.dropResources cancellations during worldgen: {} so far.",
                    count
            );
        }
    }

    public static void onSetChangedCancelled() {
        long count = setChangedCancelled.incrementAndGet();
        if (count == 1L) {
            WorldgenGuard.LOGGER.info(
                    "[Worldgen Guard] First BlockEntity.setChanged cancelled during worldgen. Caller: {}",
                    findCallerMod()
            );
        } else if (count % SUMMARY_EVERY == 0L && ModConfigs.DEBUG_LOGGING.get()) {
            WorldgenGuard.LOGGER.info(
                    "[Worldgen Guard] BlockEntity.setChanged cancellations during worldgen: {} so far.",
                    count
            );
        }
    }

    public static void onCrossChunkReadLogged() {
        crossChunkReadsLogged.incrementAndGet();
    }

    public static long getDropResourcesCancelled() {
        return dropResourcesCancelled.get();
    }

    public static long getSetChangedCancelled() {
        return setChangedCancelled.get();
    }

    public static long getCrossChunkReadsLogged() {
        return crossChunkReadsLogged.get();
    }

    private static String findCallerMod() {
        StackTraceElement[] trace = Thread.currentThread().getStackTrace();
        for (StackTraceElement frame : trace) {
            String cls = frame.getClassName();
            if (cls.startsWith("java.") || cls.startsWith("jdk.") || cls.startsWith("sun.")) continue;
            if (cls.startsWith("net.denlille.worldgen_guard.")) continue;
            if (cls.startsWith("net.minecraft.")) continue;
            if (cls.startsWith("net.minecraftforge.")) continue;
            if (cls.startsWith("org.spongepowered.")) continue;
            if (cls.startsWith("cpw.mods.")) continue;
            if (cls.startsWith("com.llamalad7.mixinextras.")) continue;
            if (cls.startsWith("it.unimi.dsi.fastutil.")) continue;
            if (cls.startsWith("com.google.")) continue;
            if (cls.startsWith("com.mojang.")) continue;
            if (cls.startsWith("org.apache.")) continue;
            if (cls.startsWith("io.netty.")) continue;
            return cls + "." + frame.getMethodName() + " (" + frame.getFileName() + ":" + frame.getLineNumber() + ")";
        }
        return "<vanilla or unknown>";
    }
}
