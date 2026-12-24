package me.jamino.analogairwaves.server;

import com.palm1.analogaudio.item.AudioMedium;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** A signal is resent whenever it stops being equal to the last one, so equality sets the traffic. */
class ReceivedStationTest {
    @Test
    void aStepOrTwoOfWalkingDoesNotChangeTheSignal() {
        assertEquals(station(1.0F, 0.500F), station(1.0F, 0.505F));
    }

    @Test
    void realChangesInReceptionDoChangeTheSignal() {
        assertNotEquals(station(1.0F, 0.2F), station(1.0F, 0.4F));
        assertNotEquals(station(1.0F, 0.0F), station(0.5F, 0.0F));
    }

    @Test
    void valuesStayInRange() {
        assertEquals(1.0F, station(3.0F, 0.0F).share());
        assertEquals(0.0F, station(1.0F, -1.0F).degradation());
    }

    private static ReceivedStation station(float share, float degradation) {
        return new ReceivedStation(new AudioMedium("uuid", "https://example.invalid/a.ogg", "Track",
                0, 1.0F, 5000L, "author"), 100L, false, share, degradation);
    }
}
