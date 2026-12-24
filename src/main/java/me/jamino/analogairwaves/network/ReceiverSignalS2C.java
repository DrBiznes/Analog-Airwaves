package me.jamino.analogairwaves.network;

import me.jamino.analogairwaves.AnalogAirwaves;
import me.jamino.analogairwaves.server.ReceivedStation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/** What the radio in a player's hand is receiving. No stations means the frequency is silent. */
public record ReceiverSignalS2C(float frequency, List<ReceivedStation> stations) implements CustomPacketPayload {
    /** Sent once when the player stops holding a radio. */
    public static final ReceiverSignalS2C NOT_HELD = new ReceiverSignalS2C(0.0F, List.of());

    public static final Type<ReceiverSignalS2C> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AnalogAirwaves.MOD_ID, "receiver_signal"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ReceiverSignalS2C> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, ReceiverSignalS2C::frequency,
            ReceivedStation.LIST_STREAM_CODEC, ReceiverSignalS2C::stations,
            ReceiverSignalS2C::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ReceiverSignalS2C packet, IPayloadContext context) {
        context.enqueueWork(() -> me.jamino.analogairwaves.client.ClientReceiverState.handle(packet));
    }
}
