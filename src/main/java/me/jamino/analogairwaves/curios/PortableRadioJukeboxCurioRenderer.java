package me.jamino.analogairwaves.curios;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.client.model.data.ModelData;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class PortableRadioJukeboxCurioRenderer implements ICurioRenderer {

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack,
                                                                          SlotContext slotContext,
                                                                          PoseStack matrixStack,
                                                                          RenderLayerParent<T, M> renderLayerParent,
                                                                          MultiBufferSource renderTypeBuffer,
                                                                          int light, float limbSwing,
                                                                          float limbSwingAmount,
                                                                          float partialTicks,
                                                                          float ageInTicks,
                                                                          float netHeadYaw,
                                                                          float headPitch) {
        if (!(slotContext.entity() instanceof Player player)) return;
        if (!(stack.getItem() instanceof BlockItem blockItem)) return;

        matrixStack.pushPose();

        // Follow sneaking
        if (player.isCrouching()) {
            matrixStack.translate(0.0F, 0.2F, -0.1F);
        }
        ICurioRenderer.rotateIfSneaking(matrixStack, player);
        HumanoidModel<LivingEntity> bodyModel = (HumanoidModel<LivingEntity>) renderLayerParent.getModel();
        ICurioRenderer.followBodyRotations(player, bodyModel);

        // Swing to the waist side
        matrixStack.translate(0.47D, 0.85D, 0.17D);
        matrixStack.scale(0.35F, 0.35F, 0.35F);
        matrixStack.mulPose(Axis.YP.rotationDegrees(90F));
        matrixStack.mulPose(Axis.XP.rotationDegrees(180F));


        ItemStack disc = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();

        if (!disc.isEmpty()) {
            matrixStack.translate(0D, 0D, -0.1D);
        }

        // Render block model
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                blockItem.getBlock().defaultBlockState(),
                matrixStack, renderTypeBuffer, light, OverlayTexture.NO_OVERLAY,
                ModelData.EMPTY, RenderType.cutout());

        if (!disc.isEmpty()) {
            // 调整到唱片槽的位置/缩放/旋转
            matrixStack.translate(0.2, 0.39, 0.68);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    disc, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                    matrixStack, renderTypeBuffer, player.level(), player.getId());
        }

        matrixStack.popPose();
    }
}
