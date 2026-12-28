package kaptainwutax.seedcrackerX;

import com.mojang.logging.LogUtils;
import kaptainwutax.seedcrackerX.api.SeedCrackerAPI;
import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.config.ConfigScreen;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;
import kaptainwutax.seedcrackerX.finder.FinderQueue;
import kaptainwutax.seedcrackerX.init.ClientCommands;
import kaptainwutax.seedcrackerX.render.NoDepthLayer;
import kaptainwutax.seedcrackerX.util.Database;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.ServiceLoader;

@Mod(value = SeedCracker.MOD_ID, dist = Dist.CLIENT)
public class SeedCracker {
    public static final String MOD_ID = "seedcrackerx";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final ArrayList<SeedCrackerAPI> entrypoints = new ArrayList<>();
    private static SeedCracker INSTANCE;
    private final DataStorage dataStorage = new DataStorage();

    public static SeedCracker get() {
        return INSTANCE;
    }

    public SeedCracker(IEventBus modBus, ModContainer container) {
        INSTANCE = this;
        Config.load();
        Features.init(Config.get().getVersion());
        ServiceLoader.load(SeedCrackerAPI.class, SeedCracker.class.getClassLoader()).forEach(entrypoints::add);

        modBus.addListener(NoDepthLayer::registerPipelines);
        FinderQueue.registerEvents();
        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) -> ClientCommands.registerCommands(event.getDispatcher()));
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> new ConfigScreen().getConfigScreenByCloth(parent));

        Database.fetchSeeds();
    }

    public DataStorage getDataStorage() {
        return this.dataStorage;
    }

    public void reset() {
        SeedCracker.get().getDataStorage().clear();
        FinderQueue.get().finderControl.deleteFinders();
    }
}
