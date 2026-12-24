package me.jamino.analogairwaves.client;

import com.palm1.analogaudio.client.ClientHooks;
import com.palm1.analogaudio.config.ModConfig;
import com.palm1.analoglib.api.StereoMode;
import me.jamino.analogairwaves.server.ReceivedStation;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Plays everything one radio is receiving. A clear frequency is a single sound; a contested one is
 * several at once, each as loud as its share of the signal.
 */
final class StationPlayback {
    private final Function<String, RadioEmitter> emitterForTape;
    private final Map<String, RadioEmitter> playing = new HashMap<>();

    StationPlayback(Function<String, RadioEmitter> emitterForTape) {
        this.emitterForTape = emitterForTape;
    }

    /** Called every client tick while the radio is receiving. */
    void tick(List<ReceivedStation> stations, Vec3 pos, float gain) {
        // Competing stations are mixed to mono, as Analog Audio does for its own speakers.
        StereoMode stereoMode = stations.size() > 1 ? StereoMode.MONO : null;
        for (ReceivedStation station : stations) {
            RadioEmitter emitter = playing.computeIfAbsent(station.medium().uuid(), emitterForTape);
            ClientHooks.tickRadio(emitter, pos, station.medium(), station.startTime(), gain * station.share(),
                    station.looping(), ModConfig.Synced.globalCassettePlayerRange, station.degradation(), stereoMode);
        }
        playing.entrySet().removeIf(entry -> {
            if (stations.stream().anyMatch(station -> station.medium().uuid().equals(entry.getKey()))) {
                return false;
            }
            ClientHooks.stopRadio(entry.getValue());
            return true;
        });
    }

    void stop() {
        playing.values().forEach(ClientHooks::stopRadio);
        playing.clear();
    }
}
