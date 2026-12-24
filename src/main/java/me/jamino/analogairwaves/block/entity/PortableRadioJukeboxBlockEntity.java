package me.jamino.analogairwaves.block.entity;

import me.jamino.analogairwaves.block.PortableRadioJukeboxBlock;
import me.jamino.analogairwaves.item.PortableRadioJukeboxItem;
import me.jamino.analogairwaves.registry.AirwavesBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class PortableRadioJukeboxBlockEntity extends PortableRadioBlockEntity implements Container {
    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    public final JukeboxSongPlayer jukeboxSongPlayer = new JukeboxSongPlayer(this::onSongChanged, this.getBlockPos());

    public PortableRadioJukeboxBlockEntity(BlockPos pos, BlockState blockState) {
        super(AirwavesBlockEntities.PORTABLE_RADIO_JUKEBOX.get(),pos, blockState);
    }

    public void popOutTheItem() {
        if (this.level != null && !this.level.isClientSide) {
            BlockPos blockpos = this.getBlockPos();
            ItemStack itemstack = this.getItem(0);
            if (!itemstack.isEmpty()) {
                this.clearContent();
                Vec3 vec3 = Vec3.atLowerCornerWithOffset(blockpos, 0.5, 1.01, 0.5).offsetRandom(this.level.random, 0.7F);
                ItemStack itemstack1 = itemstack.copy();
                ItemEntity itementity = new ItemEntity(this.level, vec3.x(), vec3.y(), vec3.z(), itemstack1);
                itementity.setDefaultPickUpDelay();
                this.level.addFreshEntity(itementity);
            }
        }
    }

    public void onSongChanged() {
        this.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
        this.setChanged();
    }

    private void notifyItemChangedInJukebox(boolean hasRecord) {
        if (this.level != null && this.level.getBlockState(this.getBlockPos()) == this.getBlockState()) {
            this.level.setBlock(this.getBlockPos(),
                    this.getBlockState().setValue(PortableRadioJukeboxBlock.HAS_RECORD, Boolean.valueOf(hasRecord)), 2);
            this.setPowered(!hasRecord);
            this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(),
                    GameEvent.Context.of(this.getBlockState()));
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PortableRadioJukeboxBlockEntity blockEntity){
            blockEntity.jukeboxSongPlayer.tick(level, state);
    }

    /** Container */

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize() { return 1; }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(this.items, slot, amount);
        this.setItem(slot, this.items.get(slot));
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = ContainerHelper.takeItem(this.items, slot);
        this.setItem(slot, this.items.get(slot));
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        stack.limitSize(this.getMaxStackSize(stack));
        this.items.set(slot, stack);
        boolean flag = !this.items.get(slot).isEmpty();
        Optional<Holder<JukeboxSong>> optional = JukeboxSong.fromStack(this.level.registryAccess(), this.items.get(slot));
        this.notifyItemChangedInJukebox(flag);
        if (flag && optional.isPresent()) {
            this.jukeboxSongPlayer.play(this.level, optional.get());
        } else {
            this.jukeboxSongPlayer.stop(this.level, this.getBlockState());
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        this.setItem(0, ItemStack.EMPTY);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.has(DataComponents.JUKEBOX_PLAYABLE) && this.getItem(slot).isEmpty();
    }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return target.hasAnyMatching(ItemStack::isEmpty);
    }

    /** Storing Data */

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("items")) {
            this.items.set(0, ItemStack.parse(registries, tag.getCompound("items")).orElse(ItemStack.EMPTY));
        } else {
            this.items.set(0,ItemStack.EMPTY);
        }

        if (tag.contains("ticks_since_song_started", 4)) {
            JukeboxSong.fromStack(registries, this.items.getFirst())
                    .ifPresent(
                            F -> this.jukeboxSongPlayer.setSongWithoutPlaying((Holder<JukeboxSong>)F, tag.getLong("ticks_since_song_started"))
                    );
        }
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.items.getFirst().isEmpty()) {
            tag.put("items", this.items.getFirst().save(registries));
        }
        if (this.jukeboxSongPlayer.getSong() != null) {
            tag.putLong("ticks_since_song_started",
                    this.jukeboxSongPlayer.getTicksSinceSongStarted());
        }
    }
}
