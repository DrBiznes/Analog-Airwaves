package me.jamino.analogairwaves.client;

import com.palm1.analogbroadcasting.client.BroadcastingClientHooks;
import com.palm1.analogbroadcasting.client.gui.RadioFrequencyScreen;
import me.jamino.analogairwaves.server.RadioReception;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Analog Broadcasting's tuner, held to FM: portable radios do not receive AM voice. */
public final class PortableRadioTunerScreen extends RadioFrequencyScreen {
    /** The AM side of the dial is never shown, but the screen still needs a valid value for it. */
    private static final float UNUSED_AM_FREQUENCY = 530.0F;

    public PortableRadioTunerScreen(float frequency, BooleanSupplier receiving, Consumer<Float> onTuned) {
        super(UNUSED_AM_FREQUENCY, frequency, true, (am, fm, isFm) -> onTuned.accept(fm), true, receiving,
                null, () -> BroadcastingClientHooks.formatRange(RadioReception.RANGE));
    }

    /** The only thing to click on this screen is the AM/FM switch. */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }
}
