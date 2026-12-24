package me.jamino.analogairwaves.network;

import me.jamino.analogairwaves.server.RadioReception;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class AirwavesNetwork {
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("2");
        registrar.playToServer(SetHeldRadioFrequencyC2S.TYPE,
                SetHeldRadioFrequencyC2S.STREAM_CODEC,
                SetHeldRadioFrequencyC2S::handle);
        registrar.playToServer(SetPortableRadioFrequencyC2S.TYPE,
                SetPortableRadioFrequencyC2S.STREAM_CODEC,
                SetPortableRadioFrequencyC2S::handle);
        registrar.playToServer(SetPortableRadioVolumeC2S.TYPE,
                SetPortableRadioVolumeC2S.STREAM_CODEC,
                SetPortableRadioVolumeC2S::handle);
        registrar.playToClient(ReceiverSignalS2C.TYPE,
                ReceiverSignalS2C.STREAM_CODEC,
                ReceiverSignalS2C::handle);
        registrar.playToClient(PlacedReceiverSignalS2C.TYPE,
                PlacedReceiverSignalS2C.STREAM_CODEC,
                PlacedReceiverSignalS2C::handle);
    }

    /** Whether the player may tune to a frequency, telling them when they may not. */
    static boolean checkCanTune(ServerPlayer player, float frequency) {
        if (RadioReception.canTune(player, frequency)) {
            return true;
        }
        player.displayClientMessage(Component.translatable("message.analogairwaves.restricted", frequency)
                .withStyle(ChatFormatting.RED), true);
        return false;
    }

    private AirwavesNetwork() {
    }
}
