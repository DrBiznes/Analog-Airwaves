package me.jamino.analogairwaves;

import net.minecraft.util.Mth;

/**
 * The FM band a portable radio tunes, matching Analog Broadcasting's own dial.
 *
 * <p>Frequencies are kept on a 0.1 MHz grid so that two values naming the same channel are always
 * the same float, which is what lets them be compared and used in packets directly.
 */
public final class RadioFrequency {
    public static final float MIN = 88.1F;
    public static final float MAX = 107.9F;
    public static final float DEFAULT = MIN;

    /** Before 0.2.0, radios tuned to whole channels from 1 to 255. */
    private static final int LEGACY_MIN = 1;
    private static final int LEGACY_MAX = 255;

    /** Clamps to the band and snaps to the grid. Anything that is not a number becomes the default. */
    public static float normalize(float frequency) {
        if (!Float.isFinite(frequency)) {
            return DEFAULT;
        }
        return Math.round(Mth.clamp(frequency, MIN, MAX) * 10.0F) / 10.0F;
    }

    /**
     * Converts a pre-0.2.0 channel, spreading 1-255 across the band the way Analog Broadcasting's
     * tuner does. The dial skips whole megahertz (88.9 goes to 89.1), so those move up one step.
     */
    public static float fromLegacyChannel(int channel) {
        float position = (Mth.clamp(channel, LEGACY_MIN, LEGACY_MAX) - LEGACY_MIN)
                / (float) (LEGACY_MAX - LEGACY_MIN);
        int tenths = Math.round((MIN + position * (MAX - MIN)) * 10.0F);
        if (tenths % 10 == 0) {
            tenths++;
        }
        return normalize(tenths / 10.0F);
    }

    private RadioFrequency() {
    }
}
