package arcaios26.supersaturation.data;

import arcaios26.supersaturation.SuperSaturation;
import arcaios26.supersaturation.setup.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

@EventBusSubscriber(modid = SuperSaturation.MODID, value = Dist.CLIENT)
public class ClientEventHandler {

    @SubscribeEvent
    public static void onRenderGameOverlayText(CustomizeGuiOverlayEvent.DebugText event) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        SuperSat sat = SuperSat.get(player);
        event.getRight().add("");
        event.getRight().add("Oversaturation: " + String.format("%.2f", sat.getSat()));
        // server config is only present when connected to a server that has the mod
        if (Config.SERVER_SPEC.isLoaded() && Config.HUNGEROVERFLOW.get() && !Config.HUNGERTOSAT.get())
            event.getRight().add("Overhunger: " + sat.getHunger());
    }
}
