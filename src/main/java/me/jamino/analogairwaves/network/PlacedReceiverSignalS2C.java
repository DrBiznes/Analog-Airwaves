package me.jamino.analogairwaves.network;

import me.jamino.analogairwaves.AnalogAirwaves;
import me.jamino.analogairwaves.server.ReceivedStation;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Playback state for a single placed portable radio. The block position identifies the radio, and
 * on the client it becomes the emitter identity so several radios stay independently positioned.
 */
public record PlacedReceiverSignalS2C(
        BlockPos pos,
        List<ReceivedStation> stations,
        Stop stop) implements CustomPacketPayload {

    /**
     * Why playback stopped. The client treats both stops the same way today, but a radio that is
     * gone for good is worth distinguishing from one that merely went quiet, and the server relies
     * on the two being unequal so a pending stop is never mistaken for a pending out-of-range.
     */
    public enum Stop {
        /** Still playing; no stop is being requested. */
        NONE,
        /** The radio was broken, replaced or otherwise destroyed. */
        GONE,
        /** Still there, but no longer audible to this listener. */
        OUT_OF_RANGE
    }

    public static final Type<PlacedReceiverSignalS2C> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AnalogAirwaves.MOD_ID, "placed_receiver_signal"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlacedReceiverSignalS2C> STREAM_CODEC =
            StreamCodec.of((buffer, packet) -> packet.write(buffer), PlacedReceiverSignalS2C::new);

    /** A radio that is still there but has gone quiet for this listener. */
    public static PlacedReceiverSignalS2C stopped(BlockPos pos) {
        return new PlacedReceiverSignalS2C(pos, List.of(), Stop.OUT_OF_RANGE);
    }

    /** A radio that is gone for good, so the client can drop it immediately. */
    public static PlacedReceiverSignalS2C removed(BlockPos pos) {
        return new PlacedReceiverSignalS2C(pos, List.of(), Stop.GONE);
    }

    /** A radio that is currently receiving the given stations. */
    public static PlacedReceiverSignalS2C playing(BlockPos pos, List<ReceivedStation> stations) {
        return new PlacedReceiverSignalS2C(pos, stations, Stop.NONE);
    }

    public boolean playing() {
        return !stations.isEmpty();
    }

    private PlacedReceiverSignalS2C(RegistryFriendlyByteBuf buffer) {
        this(buffer.readBlockPos(), ReceivedStation.LIST_STREAM_CODEC.decode(buffer), buffer.readEnum(Stop.class));
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        ReceivedStation.LIST_STREAM_CODEC.encode(buffer, stations);
        buffer.writeEnum(stop);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PlacedReceiverSignalS2C packet, IPayloadContext context) {
        context.enqueueWork(
                () -> me.jamino.analogairwaves.client.ClientPlacedReceivers.handle(packet));
    }
}
