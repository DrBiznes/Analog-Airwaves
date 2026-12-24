package me.jamino.analogairwaves.client;

import me.jamino.analogairwaves.network.SetHeldRadioFrequencyC2S;
import me.jamino.analogairwaves.network.SetPortableRadioFrequencyC2S;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;

/** Opens the FM tuner for a held or placed portable radio. */
public final class ClientTunerHooks {
    public static void openHeldRadioTuner(float currentFrequency, InteractionHand hand) {
        Minecraft.getInstance().setScreen(new PortableRadioTunerScreen(currentFrequency,
                ClientReceiverState::isPlaying,
                frequency -> PacketDistributor.sendToServer(new SetHeldRadioFrequencyC2S(hand, frequency))));
    }

    public static void openPortableRadioTuner(float currentFrequency, BlockPos radioPos) {
        Minecraft.getInstance().setScreen(new PortableRadioTunerScreen(currentFrequency,
                () -> ClientPlacedReceivers.isPlayingAt(radioPos),
                frequency -> PacketDistributor.sendToServer(new SetPortableRadioFrequencyC2S(radioPos, frequency))));
    }

    private ClientTunerHooks() {
    }
}
