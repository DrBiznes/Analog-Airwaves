package me.jamino.analogairwaves.server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ReceiverHandTest {
    @Test
    void prefersTheMainHandWhenBothHandsHoldARadio() {
        assertEquals(ReceiverHand.MAIN_HAND, ReceiverHand.select(true, true,false));
    }

    @Test
    void usesTheMainHandWhenOnlyTheMainHandHoldsARadio() {
        assertEquals(ReceiverHand.MAIN_HAND, ReceiverHand.select(true, false,false));
    }

    @Test
    void fallsBackToTheOffhandOnlyWhenTheMainHandHasNoRadio() {
        assertEquals(ReceiverHand.OFF_HAND, ReceiverHand.select(false, true,false));
    }

    @Test
    void selectsNoHandWhenNeitherHandHoldsARadio() {
        assertNull(ReceiverHand.select(false, false,false));
    }

    @Test
    void switchesHandsWhenTheMainHandRadioIsPutAway() {
        // Dual-wielding resolves to the main hand...
        assertEquals(ReceiverHand.MAIN_HAND, ReceiverHand.select(true, true,false));
        // ...and hands over to the offhand once the main-hand radio is gone.
        assertEquals(ReceiverHand.OFF_HAND, ReceiverHand.select(false, true,false));
    }
}
