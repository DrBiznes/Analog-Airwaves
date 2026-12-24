package me.jamino.analogairwaves.item;

import me.jamino.analogairwaves.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class PortableRadioJukeboxItem extends PortableRadioItem {
    public PortableRadioJukeboxItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        // not super
        int index = Math.min(tooltip.size(), 1);
        tooltip.add(index,
                Component.translatable("tooltip.analogairwaves.portable_radio.frequency", getFrequency(stack))
                        .withStyle(ChatFormatting.GRAY));
        tooltip.add(index + 1,
                Component.translatable("tooltip.analogairwaves.portable_radio.volume", getVolume(stack))
                        .withStyle(ChatFormatting.GRAY));
        AirwavesTooltips.appendControls(tooltip,
                "tooltip.analogairwaves.portable_radio_jukebox.disk",
                "tooltip.analogairwaves.portable_radio.tune",
                "tooltip.analogairwaves.portable_radio.volume_control",
                Config.universalFrequencies()
                        ? "tooltip.analogairwaves.portable_radio.held_universal"
                        : "tooltip.analogairwaves.portable_radio.held_dimension",
                "tooltip.analogairwaves.portable_radio.place",
                "tooltip.analogairwaves.portable_radio.power");
    }

    /** Imitate the bundle */

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot,
                                            ClickAction action, Player player, SlotAccess access) {
        if (stack.getCount() != 1 || action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }

        ItemStack current = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();

        if (other.isEmpty()) {
            if (current.isEmpty()) {
                return false;
            }
            // Take out
            stack.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            access.set(current);
            return true;
        }

        if (!other.has(DataComponents.JUKEBOX_PLAYABLE) || !other.canFitInsideContainerItems()) {
            return false;
        }

        if (!current.isEmpty()){
            if (!current.has(DataComponents.JUKEBOX_PLAYABLE)) {
                ;return  false;
            }
            // Swap
            ItemStack moved = other.split(1);
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(moved)));
            access.set(current);
            return true;
        }

        // Put in
        ItemStack moved = other.split(1);
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(moved)));
        return true;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (stack.getCount() != 1 || action != ClickAction.SECONDARY) {
            return false;
        }

        ItemStack current = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
        ItemStack inSlot = slot.getItem();

        if (inSlot.isEmpty()) {
            if (current.isEmpty()) {
                return false;
            }
            // // Take out
            if (!slot.mayPlace(current)) {
                return false;
            }
            stack.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            slot.safeInsert(current);
            return true;
        }

        if (!inSlot.has(DataComponents.JUKEBOX_PLAYABLE)) {
            return false;
        }

        ItemStack moved = slot.safeTake(1, 1, player);
        if (moved.isEmpty()) {
            return false;
        }
        if (!current.isEmpty()){
            if (!current.has(DataComponents.JUKEBOX_PLAYABLE)) {
                return false;
            }
            // Swap
            if (!slot.mayPlace(current)) {
                return false;
            }
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(moved)));
            slot.safeInsert(current);
            return true;
        }
        // Put in
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(moved)));
        return true;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne().isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return isBarVisible(stack) ? 13 : 0;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x4C4CFF;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ItemStack disc = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
        List<ItemStack> items = disc.isEmpty() ? List.of() : List.of(disc);
        return Optional.of(new BundleTooltip(new BundleContents(items)));
    }

    /** Disc playback logic */

    public static final class ClientDiscPlayer {
        private static FollowPlayerDiscSound sound;
        private static String currentKey;
        private static long ticksSinceStart;
        private static long startPoint;

        public static long getTicksSinceStart() {return ticksSinceStart;}
        public static void setStartPoint(long t) {startPoint = t;}

        public static boolean tick(Minecraft mc, ItemStack itemStack) {
            ItemStack disc = itemStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
            Optional<Holder<JukeboxSong>> songOpt = JukeboxSong.fromStack(mc.level.registryAccess(), disc);

            if (songOpt.isEmpty()) {
                stop(mc);
                currentKey = null;
                return false;
            }
            JukeboxSong song = songOpt.get().value();
            String key = song.description().getString();

            if (!key.equals(currentKey) ) {
                stop(mc);
                mc.gui.setNowPlaying(song.description());
                sound = new FollowPlayerDiscSound(song.soundEvent().value(), mc.player, startPoint);
                mc.getSoundManager().play(sound);
                ticksSinceStart = startPoint;
                startPoint = 0L;
                currentKey = key;
            }
            // Playback finished
            else if (song.hasFinished(ticksSinceStart) || !mc.getSoundManager().isActive(sound)) {
                stop(mc);
                startPoint = 0L;
                return false;
            }

            ticksSinceStart++;
            return true;
        }

        public static void stop(Minecraft mc) {
            if (sound != null) {
                mc.getSoundManager().stop(sound);
                sound = null;
            }
            ticksSinceStart = 0L;
        }

        /** SoundInstance A SoundInstance whose playback start point can be specified */

        public static final class FollowPlayerDiscSound extends EntityBoundSoundInstance {
            private final float startPoint;

            public FollowPlayerDiscSound(SoundEvent sound, Player player, long ticks) {
                super(sound, SoundSource.RECORDS, 4.0F, 1.0F, player,
                        player.getUUID().getLeastSignificantBits());
                startPoint = ticks / 20F;
            }

            @Override
            public CompletableFuture<AudioStream> getStream (SoundBufferLibrary buffers, Sound sound, boolean looping) {
                return super.getStream(buffers, sound, looping)
                        .thenApply(stream -> new SkippingAudioStream(stream, this.startPoint));
            }
        }

        public static final class SkippingAudioStream implements AudioStream {
            private final AudioStream delegate;

            public SkippingAudioStream(AudioStream delegate, float startSeconds) {
                this.delegate = delegate;
                try {
                    AudioFormat format = delegate.getFormat();
                    long frames = (long) (startSeconds * format.getSampleRate());
                    long bytesToSkip = frames * format.getFrameSize();
                    while (bytesToSkip > 0) {
                        ByteBuffer buf = delegate.read((int) Math.min(bytesToSkip, 8192));
                        if (!buf.hasRemaining()) break;
                        bytesToSkip -= buf.remaining();
                    }
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }

            @Override public AudioFormat getFormat() { return this.delegate.getFormat(); }
            @Override public ByteBuffer read(int size) throws IOException { return this.delegate.read(size); }
            @Override public void close() throws IOException { this.delegate.close(); }
        }

    }
}
