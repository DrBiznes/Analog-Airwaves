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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.data.ModelData;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class PortableRadioCurioRenderer implements ICurioRenderer {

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

        // Render block model
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                blockItem.getBlock().defaultBlockState(),
                matrixStack, renderTypeBuffer, light, OverlayTexture.NO_OVERLAY,
                ModelData.EMPTY, RenderType.cutout());

        matrixStack.popPose();
    }
}
