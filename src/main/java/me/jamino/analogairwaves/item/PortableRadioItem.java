package me.jamino.analogairwaves.item;

import com.palm1.analogaudio.registry.ModDataComponents;
import com.palm1.analogbroadcasting.registry.BroadcastingDataComponents;
import me.jamino.analogairwaves.RadioFrequency;
import me.jamino.analogairwaves.RadioVolume;
import me.jamino.analogairwaves.client.ClientTunerHooks;
import me.jamino.analogairwaves.registry.AirwavesDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * The portable radio. Held, it receives on its tuned frequency and opens Analog
 * Audio's FM tuner; aimed at a surface it places as a stationary receiver that keeps this frequency.
 *
 * <p>Analog Broadcasting's {@code FM_FREQUENCY} component is the source of truth for the item form; {@link me.jamino.analogairwaves.block.PortableRadioBlock} copies it into the block
 * entity on placement and the block's loot table copies it back on break.
 */
public final class PortableRadioItem extends BlockItem {
    public PortableRadioItem(Block block, Properties properties) {
        super(block, properties);
    }

    /**
     * Reached when {@link #useOn} did not place a block (aiming at air, or sneaking), so
     * placement keeps priority and tuning stays available everywhere else.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level.isClientSide()) {
            ClientTunerHooks.openHeldRadioTuner(getFrequency(stack), usedHand);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /**
     * Sneaking suppresses placement and falls through to {@link #use}, so a sneaking player can
     * tune the radio instead of placing it against whatever they are looking at.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    /** Block items suppress the item name by default; the radio wants its own. */
    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        // Analog Audio slots the frequency directly under the item name rather than appending it,
        // and the volume reads as a second line of the same block right beneath it.
        int index = Math.min(tooltip.size(), 1);
        tooltip.add(index,
                Component.translatable("tooltip.analogairwaves.portable_radio.frequency", getFrequency(stack))
                        .withStyle(ChatFormatting.GRAY));
        tooltip.add(index + 1,
                Component.translatable("tooltip.analogairwaves.portable_radio.volume", getVolume(stack))
                        .withStyle(ChatFormatting.GRAY));
        AirwavesTooltips.appendControls(tooltip,
                "tooltip.analogairwaves.portable_radio.tune",
                "tooltip.analogairwaves.portable_radio.volume_control",
                "tooltip.analogairwaves.portable_radio.held",
                "tooltip.analogairwaves.portable_radio.place",
                "tooltip.analogairwaves.portable_radio.power");
    }

    /**
     * The FM frequency this radio is tuned to. Radios last tuned before 0.2.0 only carry the old
     * 1-255 channel, in Analog Audio's general frequency component, and are converted as read.
     */
    public static float getFrequency(ItemStack stack) {
        Float frequency = stack.get(BroadcastingDataComponents.FM_FREQUENCY.get());
        if (frequency != null) {
            return RadioFrequency.normalize(frequency);
        }
        Float legacyChannel = stack.get(ModDataComponents.FREQUENCY.get());
        return legacyChannel == null
                ? RadioFrequency.DEFAULT
                : RadioFrequency.fromLegacyChannel(Math.round(legacyChannel));
    }

    public static void setFrequency(ItemStack stack, float frequency) {
        stack.set(BroadcastingDataComponents.FM_FREQUENCY.get(), RadioFrequency.normalize(frequency));
        stack.remove(ModDataComponents.FREQUENCY.get());
    }

    /** This radio's own listening volume, independent of the broadcasting radio's. */
    public static int getVolume(ItemStack stack) {
        return RadioVolume.clamp(
                stack.getOrDefault(AirwavesDataComponents.RADIO_VOLUME.get(), RadioVolume.DEFAULT));
    }

    public static void setVolume(ItemStack stack, int percent) {
        stack.set(AirwavesDataComponents.RADIO_VOLUME.get(), RadioVolume.clamp(percent));
    }
}
