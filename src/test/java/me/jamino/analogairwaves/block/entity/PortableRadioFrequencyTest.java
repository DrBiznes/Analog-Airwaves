package me.jamino.analogairwaves.block.entity;

import me.jamino.analogairwaves.RadioFrequency;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PortableRadioFrequencyTest {
    @Test
    void readsTheFmFrequency() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat(PortableRadioBlockEntity.FREQUENCY_TAG, 101.5F);
        assertEquals(101.5F, PortableRadioBlockEntity.loadFrequency(tag));
    }

    @Test
    void convertsARadioPlacedBeforeFm() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Frequency", 255);
        assertEquals(RadioFrequency.MAX, PortableRadioBlockEntity.loadFrequency(tag));
    }

    @Test
    void anEmptyTagIsTheDefault() {
        assertEquals(RadioFrequency.DEFAULT, PortableRadioBlockEntity.loadFrequency(new CompoundTag()));
    }
}
