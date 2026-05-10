package net.denlille.worldgen_guard.mixin;

import net.denlille.worldgen_guard.config.ModConfigs;
import net.denlille.worldgen_guard.util.WorldgenContext;
import net.denlille.worldgen_guard.util.WorldgenGuardStats;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockEntity.class, priority = 800)
public abstract class BlockEntityMixin {

    @Shadow
    protected Level level;

    @Inject(
            method = "setChanged()V",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void worldgen_guard$skipSetChangedDuringWorldgen(CallbackInfo ci) {
        if (!ModConfigs.CANCEL_BLOCK_ENTITY_SET_CHANGED.get()) return;
        if (!WorldgenContext.isActive()) return;
        // Skip the no-op case: vanilla setChanged() returns early when level==null,
        // so cancelling it changes nothing and just inflates the metric.
        if (this.level == null) return;
        WorldgenGuardStats.onSetChangedCancelled();
        ci.cancel();
    }
}
