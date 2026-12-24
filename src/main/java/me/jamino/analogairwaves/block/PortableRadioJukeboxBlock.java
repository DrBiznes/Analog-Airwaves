package me.jamino.analogairwaves.block;

import com.mojang.serialization.MapCodec;
import com.palm1.analogaudio.registry.ModDataComponents;
import me.jamino.analogairwaves.block.entity.PortableRadioJukeboxBlockEntity;
import me.jamino.analogairwaves.item.PortableRadioJukeboxItem;
import me.jamino.analogairwaves.registry.AirwavesBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

import static me.jamino.analogairwaves.registry.AirwavesBlocks.PORTABLE_RADIO_JUKEBOX;

public class PortableRadioJukeboxBlock extends PortableRadioBlock {
    public static final MapCodec<PortableRadioJukeboxBlock> CODEC = simpleCodec(PortableRadioJukeboxBlock::new);
    public static final BooleanProperty HAS_RECORD = BlockStateProperties.HAS_RECORD;

    @Override
    public MapCodec<PortableRadioJukeboxBlock> codec() {
        return CODEC;
    }

    public PortableRadioJukeboxBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, true)
                .setValue(WATERLOGGED, false)
                .setValue(HAS_RECORD, false));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PortableRadioJukeboxBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof PortableRadioJukeboxBlockEntity radio)) {
            return;
        }

        ItemStack item = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
        if (!item.isEmpty() && item.has(DataComponents.JUKEBOX_PLAYABLE)){
            level.setBlock(pos, state.setValue(HAS_RECORD, true), 2);
            radio.setItem(0, item); // Save disc
            // Set playback progress
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof PortableRadioJukeboxBlockEntity blockentity) {
                blockentity.jukeboxSongPlayer.stop(level, newState);
            }

            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof PortableRadioJukeboxBlockEntity radio) {
                PortableRadioJukeboxItem.ClientDiscPlayer.setStartPoint(
                        radio.jukeboxSongPlayer.getTicksSinceSongStarted());
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (!(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY)
                instanceof PortableRadioJukeboxBlockEntity radio)) {
            return drops;
        }

        for (ItemStack drop : drops) {
            if (drop.getItem() instanceof PortableRadioJukeboxItem) {
                drop.set(ModDataComponents.FREQUENCY.get(), radio.getFrequency());
                drop.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(radio.getItem(0)))); // Save disc
                PortableRadioJukeboxItem.setVolume(drop, radio.getVolume());
            }
        }
        return drops;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof PortableRadioJukeboxBlockEntity radio) {
            stack.set(ModDataComponents.FREQUENCY.get(), radio.getFrequency());
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(radio.getItem(0)))); // Save disc
            PortableRadioJukeboxItem.ClientDiscPlayer.setStartPoint(radio.jukeboxSongPlayer.getTicksSinceSongStarted());
            PortableRadioJukeboxItem.setVolume(stack, radio.getVolume());
        }
        return stack;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if(state.is(PORTABLE_RADIO_JUKEBOX) && stack.has(DataComponents.JUKEBOX_PLAYABLE)) {
            // Insert disc
            if (!level.isClientSide) {
                if (level.getBlockEntity(pos) instanceof PortableRadioJukeboxBlockEntity blockentity) {
                    ItemStack consumed = stack.consumeAndReturn(1, player);
                    blockentity.popOutTheItem();
                    blockentity.setItem(0, consumed);
                    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
                }
                player.awardStat(Stats.PLAY_RECORD);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof PortableRadioJukeboxBlockEntity radio && radio.getItem(0).has(DataComponents.JUKEBOX_PLAYABLE)) {
            if (!level.isClientSide()) {
                radio.popOutTheItem();
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HAS_RECORD);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return state.getValue(HAS_RECORD) ? createTickerHelper(blockEntityType, AirwavesBlockEntities.PORTABLE_RADIO_JUKEBOX.get(), PortableRadioJukeboxBlockEntity::tick) : null;
    }
}
