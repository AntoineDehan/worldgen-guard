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
