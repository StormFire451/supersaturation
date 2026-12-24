package arcaios26.supersaturation.network;

import arcaios26.supersaturation.data.SuperSat;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SuperSatNetwork {
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .optional()
                .playToClient(SuperSatSyncPayload.TYPE, SuperSatSyncPayload.STREAM_CODEC, SuperSatNetwork::handleClient);
    }

    private static void handleClient(SuperSatSyncPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            SuperSat sat = SuperSat.get(ctx.player());
            sat.setSat(payload.saturation());
            sat.setHunger(payload.hunger());
        });
    }

    public static void sendToClient(SuperSatSyncPayload payload, ServerPlayer player) {
        // the channel is optional, so vanilla / mod-less clients can join: don't send to them
        if (player.connection != null && player.connection.hasChannel(payload))
            PacketDistributor.sendToPlayer(player, payload);
    }
}
