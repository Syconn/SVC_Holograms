package mod.syconn.svc;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import eu.midnightdust.lib.config.MidnightConfig;
import mod.syconn.svc.client.SVCClient;
import mod.syconn.svc.compat.midnight.SVCConfig;
import mod.syconn.svc.core.ModBlockEntities;
import mod.syconn.svc.core.ModBlocks;
import mod.syconn.svc.core.ModItems;
import mod.syconn.svc.core.ModSounds;
import mod.syconn.svc.network.Network;
import mod.syconn.svc.server.SVCServer;
import mod.syconn.svc.utils.Constants;
import mod.syconn.svc.utils.entity.ExtraRenderInfoManager;

//? if forge {
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import dev.architectury.platform.forge.EventBuses;

@Mod(Constants.MOD)
public class SVC {

    public SVC(FMLJavaModLoadingContext context) {
        EventBuses.registerModEventBus(Constants.MOD, context.getModEventBus());
        init();
    }
//? }

//? if fabric {
/*import net.fabricmc.api.ModInitializer;

public final class SVC implements ModInitializer {

    @Override
    public void onInitialize() {
        init();
    }
    *///? }

    private void init() {
        ModBlocks.BLOCKS.register();
        ModItems.ITEMS.register();
        ModItems.TABS.register();
        ModSounds.SOUNDS.register();
        ModBlockEntities.BLOCK_ENTITIES.register();

        Network.init();
        CreativeTabRegistry.modify(ModItems.TAB, ModItems::addCreative);
        ExtraRenderInfoManager.register();

        MidnightConfig.init(Constants.MOD, SVCConfig.class);
        EnvExecutor.runInEnv(Env.CLIENT, () -> SVCClient::init);
        LifecycleEvent.SETUP.register(SVCServer::init);
    }
}
