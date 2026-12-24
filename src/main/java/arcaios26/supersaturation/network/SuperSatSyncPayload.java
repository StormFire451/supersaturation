package arcaios26.supersaturation.network;

import arcaios26.supersaturation.SuperSaturation;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SuperSatSyncPayload(float saturation, int hunger) implements CustomPacketPayload {
    public static final Type<SuperSatSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SuperSaturation.MODID, "sync"));

    public static final StreamCodec<ByteBuf, SuperSatSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, SuperSatSyncPayload::saturation,
            ByteBufCodecs.VAR_INT, SuperSatSyncPayload::hunger,
            SuperSatSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
