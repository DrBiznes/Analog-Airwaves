package me.jamino.analogairwaves.server;

import com.palm1.analogaudio.api.common.AudioMediumUtil;
import com.palm1.analogaudio.item.AudioMedium;
import com.palm1.analogbroadcasting.api.AnalogBroadcastingAPI;
import com.palm1.analogbroadcasting.util.InterferingSignal;
import com.palm1.analogbroadcasting.util.ReceiverData;
import com.palm1.analogbroadcasting.util.SignalType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Asks Analog Broadcasting's FM network what a portable radio can hear. Range, towers, relays,
 * weather and interference are all decided there, so a portable radio hears what a Radio Receiver
 * standing in the same spot would.
 */
public final class RadioReception {
    /** The reach of a Radio Receiver with no tower. It is added to the transmitter's own range. */
    public static final double RANGE = 128.0D;

    public static List<ReceivedStation> receive(Level level, BlockPos pos, float frequency) {
        // There is no password prompt on a portable radio, so protected frequencies stay silent.
        if (AnalogBroadcastingAPI.radio().isPasswordRequired(frequency)) {
            return List.of();
        }

        ReceiverData receiver = new ReceiverData(pos, level.dimension(), frequency, SignalType.FM, RANGE, "");
        receiver.setActive(true);
        return toStations(AnalogBroadcastingAPI.radio().evaluatePropagation(level, receiver).audibleSignals);
    }

    public static boolean canTune(ServerPlayer player, float frequency) {
        return AnalogBroadcastingAPI.radio().hasListenPermission(player, frequency)
                && !AnalogBroadcastingAPI.radio().isPasswordRequired(frequency);
    }

    /** Keeps the signals that carry a tape and splits the sound between them by strength. */
    static List<ReceivedStation> toStations(List<InterferingSignal> signals) {
        List<InterferingSignal> playable = new ArrayList<>();
        List<AudioMedium> media = new ArrayList<>();
        Set<String> tapes = new HashSet<>();
        double totalStrength = 0.0D;
        for (InterferingSignal signal : signals) {
            AudioMedium medium = AudioMediumUtil.getMedium(signal.getCassetteItem());
            // One tape is one sound source on the client, so a second copy has nothing to add.
            if (medium == null || medium.url().isEmpty() || !tapes.add(medium.uuid())) {
                continue;
            }
            playable.add(signal);
            media.add(medium);
            totalStrength += signal.getRelativeStrength();
        }

        List<ReceivedStation> stations = new ArrayList<>();
        for (int i = 0; i < playable.size(); i++) {
            InterferingSignal signal = playable.get(i);
            double share = totalStrength > 0.0D ? signal.getRelativeStrength() / totalStrength : 1.0D;
            stations.add(new ReceivedStation(media.get(i), signal.getStartTime(), signal.isLooping(),
                    (float) share, (float) signal.getDegradationFactor()));
        }
        return List.copyOf(stations);
    }

    private RadioReception() {
    }
}
