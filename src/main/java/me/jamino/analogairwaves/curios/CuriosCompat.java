package me.jamino.analogairwaves.curios;

import me.jamino.analogairwaves.item.PortableRadioItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.items.IItemHandler;

public final class CuriosCompat {

    /** The entity capability registered by Curios; it only exists when Curios is installed. */
    public static final EntityCapability<IItemHandler, Void> CURIOS_INVENTORY =
            EntityCapability.createVoid(
                    ResourceLocation.fromNamespaceAndPath("curios", "item_handler"),
                    IItemHandler.class);

    /** Looks for a portable radio in all accessory slots. Returns empty when Curios is not installed. */
    public static ItemStack findRadio(Player player) {
        IItemHandler inventory = player.getCapability(CURIOS_INVENTORY);
        if (inventory == null) {
            return ItemStack.EMPTY;
        }
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.getItem() instanceof PortableRadioItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private CuriosCompat() {}
}