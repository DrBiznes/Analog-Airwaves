package me.jamino.analogairwaves.registry;

import com.palm1.analogaudio.registry.ModDataComponents;
import me.jamino.analogairwaves.AnalogAirwaves;
import me.jamino.analogairwaves.RadioVolume;
import me.jamino.analogairwaves.item.IncompletePortableRadioItem;
import me.jamino.analogairwaves.item.PortableRadioItem;
import me.jamino.analogairwaves.item.PortableRadioJukeboxItem;
import me.jamino.analogairwaves.item.TransmitterItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AirwavesItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AnalogAirwaves.MOD_ID);

    public static final DeferredItem<TransmitterItem> TRANSMITTER_ITEM = ITEMS.register("transmitter",
            () -> new TransmitterItem(AirwavesBlocks.TRANSMITTER.get(), new Item.Properties()));

    public static final DeferredItem<PortableRadioItem> PORTABLE_RADIO = ITEMS.register("portable_radio",
            () -> new PortableRadioItem(AirwavesBlocks.PORTABLE_RADIO.get(), new Item.Properties()
                    .stacksTo(1)
                    .component(ModDataComponents.FREQUENCY.get(), 1)
                    .component(AirwavesDataComponents.RADIO_VOLUME.get(), RadioVolume.DEFAULT)));

    public static final DeferredItem<PortableRadioJukeboxItem> PORTABLE_RADIO_JUKEBOX = ITEMS.register("portable_radio_jukebox",
            () -> new PortableRadioJukeboxItem(AirwavesBlocks.PORTABLE_RADIO_JUKEBOX.get(), new Item.Properties()
                    .stacksTo(1)
                    .component(ModDataComponents.FREQUENCY.get(), 1)
                    .component(AirwavesDataComponents.RADIO_VOLUME.get(), RadioVolume.DEFAULT)
                    .component(DataComponents.CONTAINER,ItemContainerContents.EMPTY)));

    // Transitional item for the Create sequenced assembly recipe. Always registered so the
    // registry is identical with or without Create; only that recipe ever produces it.
    public static final DeferredItem<IncompletePortableRadioItem> INCOMPLETE_PORTABLE_RADIO = ITEMS.register(
            "incomplete_portable_radio", () -> new IncompletePortableRadioItem(new Item.Properties()));

    private AirwavesItems() {
    }
}
