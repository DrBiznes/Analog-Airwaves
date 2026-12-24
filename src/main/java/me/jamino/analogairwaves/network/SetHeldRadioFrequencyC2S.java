package me.jamino.analogairwaves.network;

import me.jamino.analogairwaves.AnalogAirwaves;
import me.jamino.analogairwaves.RadioFrequency;
import me.jamino.analogairwaves.item.PortableRadioItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Tunes the portable radio in the player's hand. */
public record SetHeldRadioFrequencyC2S(InteractionHand hand, float frequency) implements CustomPacketPayload {
    public static final Type<SetHeldRadioFrequencyC2S> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AnalogAirwaves.MOD_ID, "set_held_radio_frequency"));

    public static final StreamCodec<FriendlyByteBuf, SetHeldRadioFrequencyC2S> STREAM_CODEC =
            CustomPacketPayload.codec(SetHeldRadioFrequencyC2S::write, SetHeldRadioFrequencyC2S::new);

    private SetHeldRadioFrequencyC2S(FriendlyByteBuf buffer) {
        this(buffer.readEnum(InteractionHand.class), buffer.readFloat());
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeEnum(hand);
        buffer.writeFloat(frequency);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetHeldRadioFrequencyC2S packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ItemStack stack = player.getItemInHand(packet.hand);
            float frequency = RadioFrequency.normalize(packet.frequency);
            if (stack.getItem() instanceof PortableRadioItem
                    && AirwavesNetwork.checkCanTune(player, frequency)) {
                PortableRadioItem.setFrequency(stack, frequency);
            }
        });
    }
}
