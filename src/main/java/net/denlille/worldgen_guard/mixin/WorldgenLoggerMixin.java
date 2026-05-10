package net.denlille.worldgen_guard.mixin;

import net.denlille.worldgen_guard.WorldgenGuard;
import net.denlille.worldgen_guard.config.ModConfigs;
import net.denlille.worldgen_guard.util.WorldgenContext;
import net.denlille.worldgen_guard.util.WorldgenGuardStats;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Level.class, priority = 800)
public abstract class WorldgenLoggerMixin {

    @Inject(
            method = "getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At("HEAD"),
            require = 0
    )
    private void worldgen_guard$logCrossChunkRead(BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        if (WorldgenContext.isActive() && ModConfigs.DEBUG_LOGGING.get()) {
            WorldgenGuardStats.onCrossChunkReadLogged();
            WorldgenGuard.LOGGER.warn(
                    "[Worldgen Guard] Suspect Level.getBlockState({}) during worldgen — may force-load a chunk.",
                    pos,
                    new Throwable("worldgen-guard cross-chunk read trace")
            );
        }
    }
}
