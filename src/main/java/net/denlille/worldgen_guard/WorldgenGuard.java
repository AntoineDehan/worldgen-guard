package net.denlille.worldgen_guard;

import com.mojang.logging.LogUtils;
import net.denlille.worldgen_guard.config.ModConfigs;
import net.denlille.worldgen_guard.util.WorldgenGuardStats;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(WorldgenGuard.MODID)
public class WorldgenGuard {

    public static final String MODID = "worldgen_guard";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WorldgenGuard() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModConfigs.SPEC);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        if (ModConfigs.DEBUG_LOGGING.get()) {
            LOGGER.info(
                    "[Worldgen Guard] Server started. Guards: dropResources={}, setChanged={}, debugLogging=true.",
                    ModConfigs.CANCEL_DROP_RESOURCES.get(),
                    ModConfigs.CANCEL_BLOCK_ENTITY_SET_CHANGED.get()
            );
        }
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        if (ModConfigs.DEBUG_LOGGING.get()) {
            LOGGER.info(
                    "[Worldgen Guard] Session summary: {} dropResources cancelled, {} setChanged cancelled, {} cross-chunk reads logged.",
                    WorldgenGuardStats.getDropResourcesCancelled(),
                    WorldgenGuardStats.getSetChangedCancelled(),
                    WorldgenGuardStats.getCrossChunkReadsLogged()
            );
        }
    }
}
