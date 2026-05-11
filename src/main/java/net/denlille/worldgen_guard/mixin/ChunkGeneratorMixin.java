package net.denlille.worldgen_guard.mixin;

import net.denlille.worldgen_guard.util.WorldgenContext;
import net.denlille.worldgen_guard.util.WorldgenGuardStats;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Tracks "we are inside chunk decoration on this thread" via a ThreadLocal flag.
// HEAD sets, RETURN clears. If applyBiomeDecoration THROWS, the RETURN inject is
// never reached and the flag stays TRUE on that worker until its next decoration
// resets it. Real-world impact is minor (workers mostly handle worldgen only),
// but a proper try/finally would require MixinExtras 0.4+ (@WrapMethod), which
// is not yet bundled by Forge 1.20.1 at the time of writing.
@Mixin(value = ChunkGenerator.class, priority = 800)
public abstract class ChunkGeneratorMixin {

    @Inject(
            method = "applyBiomeDecoration(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/StructureManager;)V",
            at = @At("HEAD"),
            require = 0
    )
    private void worldgen_guard$enterDecoration(
            WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager, CallbackInfo ci
    ) {
        WorldgenContext.enter();
        WorldgenGuardStats.onFirstDecoration();
    }

    @Inject(
            method = "applyBiomeDecoration(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/StructureManager;)V",
            at = @At("RETURN"),
            require = 0
    )
    private void worldgen_guard$exitDecoration(
            WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager, CallbackInfo ci
    ) {
        WorldgenContext.exit();
    }
}
