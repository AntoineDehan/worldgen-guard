package net.denlille.worldgen_guard.mixin;

import net.denlille.worldgen_guard.config.ModConfigs;
import net.denlille.worldgen_guard.util.WorldgenContext;
import net.denlille.worldgen_guard.util.WorldgenGuardStats;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Block.class, priority = 800)
public abstract class BlockMixin {

    @Inject(
            method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void worldgen_guard$skipDropResourcesAccessor(
            BlockState state, LevelAccessor level, BlockPos pos, BlockEntity blockEntity, CallbackInfo ci
    ) {
        if (!ModConfigs.CANCEL_DROP_RESOURCES.get()) return;
        if (level instanceof WorldGenRegion || WorldgenContext.isActive()) {
            WorldgenGuardStats.onDropResourcesCancelled();
            ci.cancel();
        }
    }
}
