package arcaios26.supersaturation;

import arcaios26.supersaturation.data.SuperSatEventHandler;
import arcaios26.supersaturation.network.SuperSatNetwork;
import arcaios26.supersaturation.setup.Config;
import arcaios26.supersaturation.setup.Registration;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(SuperSaturation.MODID)
public class SuperSaturation {
    public static final String MODID = "supersaturation";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SuperSaturation(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC);

        Registration.init(modBus);
        modBus.addListener(SuperSatNetwork::register);

        NeoForge.EVENT_BUS.register(SuperSatEventHandler.class);
    }
}
