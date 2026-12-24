package me.jamino.analogairwaves.server;

import com.palm1.analogaudio.item.AudioMedium;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

/**
 * One station as a portable radio hears it from where the radio is.
 *
 * @param share       how much of the sound belongs to this station, from 0 to 1; below 1 only when
 *                    several stations are competing for the frequency
 * @param degradation how poor the reception is, from 0 (clear) to 1
 */
public record ReceivedStation(AudioMedium medium, long startTime, boolean looping, float share, float degradation) {
    public static final StreamCodec<RegistryFriendlyByteBuf, ReceivedStation> STREAM_CODEC = StreamCodec.composite(
            AudioMedium.STREAM_CODEC, ReceivedStation::medium,
            ByteBufCodecs.VAR_LONG, ReceivedStation::startTime,
            ByteBufCodecs.BOOL, ReceivedStation::looping,
            ByteBufCodecs.FLOAT, ReceivedStation::share,
            ByteBufCodecs.FLOAT, ReceivedStation::degradation,
            ReceivedStation::new);

    public static final StreamCodec<RegistryFriendlyByteBuf, List<ReceivedStation>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());

    /**
     * Share and degradation are rounded to this many steps. Both drift with every block walked, and
     * a signal is only resent when it changes, so exact values would resend it constantly.
     */
    private static final float STEPS = 20.0F;

    public ReceivedStation {
        share = quantize(share);
        degradation = quantize(degradation);
    }

    private static float quantize(float value) {
        return Math.round(Math.clamp(value, 0.0F, 1.0F) * STEPS) / STEPS;
    }
}
