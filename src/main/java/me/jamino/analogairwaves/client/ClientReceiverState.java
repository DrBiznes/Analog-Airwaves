package me.jamino.analogairwaves.client;

import me.jamino.analogairwaves.AnalogAirwaves;
import me.jamino.analogairwaves.RadioVolume;
import me.jamino.analogairwaves.item.PortableRadioItem;
import me.jamino.analogairwaves.network.ReceiverSignalS2C;
import me.jamino.analogairwaves.server.ReceivedStation;
import me.jamino.analogairwaves.server.ReceiverHand;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = AnalogAirwaves.MOD_ID, value = Dist.CLIENT)
public final class ClientReceiverState {
    private static final long STALE_AFTER_MILLIS = 3_500L;

    /**
     * How long the held radio's sound survives the radio leaving the hand.
     *
     * <p>Placing a radio is really a handover: the item stops receiving on the very next client
     * tick, but the block it became is only announced on the server's next sweep. Holding the old
     * sound open across that window lets the placed radio's emitter join the stream before the held
     * one leaves, so the engine never sees the stream drop to zero emitters — which is what would
     * otherwise park it and produce an audible cut. This comfortably covers the sweep interval plus
     * a round trip; if the radio went somewhere else entirely, it is just the tidy-up delay.
     */
    private static final long PLACEMENT_LINGER_MILLIS = 750L;

    private static ReceiverSignalS2C currentSignal;
    private static StationPlayback playback;
    private static ResourceKey<Level> signalDimension;
    private static long lastSignalMillis;
    private static String announcedKey = "";

    /** When the held radio went away while still playing, or 0 when it did not. */
    private static long heldLostAtMillis;

    /** The held radio's volume as of the last tick it was actually in hand. */
    private static int lastHeldVolume = RadioVolume.DEFAULT;

    public static void handle(ReceiverSignalS2C signal) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            clear(false);
            return;
        }

        // The server notices the radio left the hand on its own schedule and sends NOT_HELD. Acting
        // on that would tear the sound down mid-handover, so the old signal is kept while lingering.
        if (isLingering()) {
            return;
        }

        currentSignal = signal;
        signalDimension = minecraft.level.dimension();
        lastSignalMillis = System.currentTimeMillis();

        announceTransition(signal);
    }

    /** Whether the held radio is picking anything up right now. */
    public static boolean isPlaying() {
        return currentSignal != null && !currentSignal.stations().isEmpty();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || currentSignal == null) {
            clear(false);
            return;
        }

        if (!minecraft.level.dimension().equals(signalDimension)
                || System.currentTimeMillis() - lastSignalMillis > STALE_AFTER_MILLIS) {
            clear(false);
            return;
        }

        ItemStack heldReceiver = getHeldReceiver(minecraft);
        List<ReceivedStation> stations = currentSignal.stations();
        boolean playing = !stations.isEmpty();

        if (heldReceiver.isEmpty()) {
            // The radio may have just been placed: keep playing briefly so the block can take over.
            if (!playing || !lingerFor(stations.getFirst())) {
                clear(false);
                return;
            }
        } else if (PortableRadioItem.getFrequency(heldReceiver) != currentSignal.frequency()) {
            clear(false);
            return;
        } else {
            heldLostAtMillis = 0L;
        }

        if (playing) {
            if (playback == null) {
                UUID listener = minecraft.player.getUUID();
                playback = new StationPlayback(tape -> new RadioEmitter.Handheld(listener, tape));
            }
            // The listener's own volume, not the broadcasting player's: a station turned all the
            // way down is still a signal, and it is this radio that decides how loud it plays.
            // While lingering through a placement the stack is already gone, so the last known
            // level carries the handover rather than snapping to the default.
            if (!heldReceiver.isEmpty()) {
                lastHeldVolume = PortableRadioItem.getVolume(heldReceiver);
            }
            playback.tick(stations, minecraft.player.position(), RadioVolume.toGain(lastHeldVolume));
        } else {
            stopPlayback();
        }
    }

    /**
     * Whether to keep the held radio's sound going for now. It ends the moment a placed radio picks
     * up this exact broadcast — the handover is done — or once the grace period runs out.
     */
    private static boolean lingerFor(ReceivedStation station) {
        long now = System.currentTimeMillis();
        if (heldLostAtMillis == 0L) {
            heldLostAtMillis = now;
        }
        if (ClientPlacedReceivers.isPlaying(station)) {
            return false;
        }
        return now - heldLostAtMillis <= PLACEMENT_LINGER_MILLIS;
    }

    private static boolean isLingering() {
        return heldLostAtMillis != 0L;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear(false);
    }

    /**
     * Mirrors {@link me.jamino.analogairwaves.server.ReceiverService#getHeldReceiver}: the main
     * hand is authoritative, so both sides agree on which radio is receiving.
     */
    private static ItemStack getHeldReceiver(Minecraft minecraft) {
        ItemStack mainHand = minecraft.player.getMainHandItem();
        ItemStack offHand = minecraft.player.getOffhandItem();
        ReceiverHand hand = ReceiverHand.select(
                mainHand.getItem() instanceof PortableRadioItem,
                offHand.getItem() instanceof PortableRadioItem);
        if (hand == null) {
            return ItemStack.EMPTY;
        }
        return hand == ReceiverHand.MAIN_HAND ? mainHand : offHand;
    }

    private static void announceTransition(ReceiverSignalS2C signal) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || signal.frequency() <= 0.0F) {
            announcedKey = "";
            return;
        }

        // Both share the action bar. A station transition is worth noting but not worth talking
        // over someone who is mid-adjustment, so the volume readout holds the bar while it is up.
        if (PortableRadioVolumeInput.isShowingVolume()) {
            return;
        }

        List<ReceivedStation> stations = signal.stations();
        String key = signal.frequency() + ":"
                + stations.stream().map(station -> station.medium().uuid()).sorted().toList();
        if (key.equals(announcedKey)) {
            return;
        }
        announcedKey = key;

        Component message = switch (stations.size()) {
            case 0 -> Component.translatable("message.analogairwaves.no_signal", signal.frequency());
            case 1 -> Component.translatable("message.analogairwaves.playing",
                    signal.frequency(), stations.getFirst().medium().name());
            default -> Component.translatable("message.analogairwaves.interference", signal.frequency());
        };
        minecraft.player.displayClientMessage(message, true);
    }

    private static void stopPlayback() {
        if (playback != null) {
            playback.stop();
            playback = null;
        }
    }

    private static void clear(boolean announce) {
        stopPlayback();
        currentSignal = null;
        signalDimension = null;
        lastSignalMillis = 0L;
        heldLostAtMillis = 0L;
        if (!announce) {
            announcedKey = "";
        }
    }

    private ClientReceiverState() {
    }
}
