package me.jamino.analogairwaves.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.jamino.analogairwaves.block.PortableRadioBlock;
import me.jamino.analogairwaves.block.PortableRadioJukeboxBlock;
import me.jamino.analogairwaves.block.entity.PortableRadioBlockEntity;
import me.jamino.analogairwaves.block.entity.PortableRadioJukeboxBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** PortableRadioRenderer + Render the disc */
public class PortableRadioJukeboxRenderer implements BlockEntityRenderer<PortableRadioJukeboxBlockEntity> {
    private static final float HEIGHT = 1.15F;
    private static final float SIZE = 0.55F;
    private static final float AERIAL_X = 11.5F / 16.0F;
    private static final float AERIAL_Z = 7.5F / 16.0F;
    private final BlockEntityRendererProvider.Context context;

    public PortableRadioJukeboxRenderer(BlockEntityRendererProvider.Context context) {
        this.context = context;
    }

    @Override
    public void render(PortableRadioJukeboxBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {

        if (shouldDrawWaves(be)) {
            Vec3 aerial = aerialOffset(be.getBlockState());
            long time = be.getLevel() == null ? 0L : be.getLevel().getGameTime();
            BroadcastWaves.render(poseStack, bufferSource, time, aerial.x, HEIGHT, aerial.z, SIZE,
                    packedOverlay);
        }

        ItemStack disc = be.getItem(0);

        if (disc.isEmpty()) {
            return;
        }

        Direction facing = be.getBlockState().getValue(PortableRadioJukeboxBlock.FACING);

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        poseStack.translate( 5/16D, -1.5/16D, -3/16D);

        this.context.getItemRenderer().renderStatic(
                disc, ItemDisplayContext.FIXED,
                packedLight, packedOverlay,
                poseStack, bufferSource,
                be.getLevel(), 0);

        poseStack.popPose();
    }

    private static Vec3 aerialOffset(BlockState state) {
        Direction facing = state.hasProperty(PortableRadioBlock.FACING)
                ? state.getValue(PortableRadioBlock.FACING)
                : Direction.NORTH;

        // Rotate around the block's centre by the facing's step off north.
        double dx = AERIAL_X - 0.5D;
        double dz = AERIAL_Z - 0.5D;
        return switch (facing) {
            case SOUTH -> new Vec3(0.5D - dx, 0.0D, 0.5D - dz);
            case WEST -> new Vec3(0.5D + dz, 0.0D, 0.5D - dx);
            case EAST -> new Vec3(0.5D - dz, 0.0D, 0.5D + dx);
            default -> new Vec3(0.5D + dx, 0.0D, 0.5D + dz);
        };
    }

    private static boolean shouldDrawWaves(PortableRadioBlockEntity radio) {
        if (!radio.isPowered()) {
            return false;
        }
        BlockState state = radio.getBlockState();
        if (state.hasProperty(PortableRadioBlock.POWERED) && !state.getValue(PortableRadioBlock.POWERED)) {
            return false;
        }
        return ClientPlacedReceivers.isPlayingAt(radio.getBlockPos());
    }
}