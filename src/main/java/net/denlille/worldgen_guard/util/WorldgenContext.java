package net.denlille.worldgen_guard.util;

public final class WorldgenContext {

    // Boolean (not counter) so RETURN-only clearing in ChunkGeneratorMixin recovers cleanly:
    // each fresh applyBiomeDecoration HEAD overwrites any leaked TRUE from a prior exception.
    // Without MixinExtras' try/finally, we accept that an unhandled throw between HEAD and
    // RETURN leaves TRUE on the worker until its next applyBiomeDecoration call resets it.
    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private WorldgenContext() {}

    public static void enter() {
        ACTIVE.set(Boolean.TRUE);
    }

    public static void exit() {
        ACTIVE.set(Boolean.FALSE);
    }

    public static boolean isActive() {
        return ACTIVE.get();
    }
}
