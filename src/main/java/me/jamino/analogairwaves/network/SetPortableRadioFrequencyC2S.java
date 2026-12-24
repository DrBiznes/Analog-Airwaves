package me.jamino.analogairwaves.network;

import me.jamino.analogairwaves.AnalogAirwaves;
import me.jamino.analogairwaves.RadioFrequency;
import me.jamino.analogairwaves.block.entity.PortableRadioBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Tunes a placed portable radio. */
public record SetPortableRadioFrequencyC2S(BlockPos pos, float frequency) implements CustomPacketPayload {
    public static final Type<SetPortableRadioFrequencyC2S> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AnalogAirwaves.MOD_ID, "set_portable_radio_frequency"));

    public static final StreamCodec<FriendlyByteBuf, SetPortableRadioFrequencyC2S> STREAM_CODEC =
            CustomPacketPayload.codec(SetPortableRadioFrequencyC2S::write, SetPortableRadioFrequencyC2S::new);

    private SetPortableRadioFrequencyC2S(FriendlyByteBuf buffer) {
        this(buffer.readBlockPos(), buffer.readFloat());
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeFloat(frequency);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetPortableRadioFrequencyC2S packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)
                    || player.distanceToSqr(Vec3.atCenterOf(packet.pos)) > 64.0D
                    || !player.level().hasChunkAt(packet.pos)) {
                return;
            }

            float frequency = RadioFrequency.normalize(packet.frequency);
            if (player.level().getBlockEntity(packet.pos) instanceof PortableRadioBlockEntity radio
                    && AirwavesNetwork.checkCanTune(player, frequency)) {
                radio.setFrequency(frequency);
            }
        });
    }
}
