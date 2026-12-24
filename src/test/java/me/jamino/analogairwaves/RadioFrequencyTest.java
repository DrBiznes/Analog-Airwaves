package me.jamino.analogairwaves;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RadioFrequencyTest {
    @Test
    void clampsToTheBandAndSnapsToTheGrid() {
        assertEquals(88.1F, RadioFrequency.normalize(1.0F));
        assertEquals(107.9F, RadioFrequency.normalize(500.0F));
        assertEquals(95.3F, RadioFrequency.normalize(95.3000031F));
    }

    /** These arrive from clients, so they must not be able to poison a radio. */
    @Test
    void nonsenseBecomesTheDefault() {
        assertEquals(RadioFrequency.DEFAULT, RadioFrequency.normalize(Float.NaN));
        assertEquals(RadioFrequency.DEFAULT, RadioFrequency.normalize(Float.POSITIVE_INFINITY));
    }

    @Test
    void legacyChannelsSpanTheWholeBand() {
        assertEquals(88.1F, RadioFrequency.fromLegacyChannel(1));
        assertEquals(107.9F, RadioFrequency.fromLegacyChannel(255));
        assertEquals(88.1F, RadioFrequency.fromLegacyChannel(-5));
        assertEquals(107.9F, RadioFrequency.fromLegacyChannel(9999));
    }

    /** The tuner cannot show whole megahertz, so a converted radio must never land on one. */
    @Test
    void legacyChannelsAlwaysLandOnATunableFrequency() {
        float previous = 0.0F;
        for (int channel = 1; channel <= 255; channel++) {
            float frequency = RadioFrequency.fromLegacyChannel(channel);
            assertEquals(frequency, RadioFrequency.normalize(frequency));
            assertNotEquals(0, Math.round(frequency * 10.0F) % 10, "channel " + channel);
            assertTrue(frequency >= previous, "channels must keep their order");
            previous = frequency;
        }
    }
}
