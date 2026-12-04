package com.alterealidades.client;

import com.alterealidades.AlteraMod;
import com.alterealidades.ModEffects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Alas negras que se difuminan a rojo. */
public class WingsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(AlteraMod.MODID, "wings"), "main");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AlteraMod.MODID, "textures/entity/wings.png");

    private final ModelPart left;
    private final ModelPart right;

    public WingsLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                      EntityModelSet models) {
        super(parent);
        ModelPart root = models.bakeLayer(LAYER);
        this.left = root.getChild("left_wing");
        this.right = root.getChild("right_wing");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 0).addBox(0f, -6f, 0f, 16f, 24f, 1f), PartPose.ZERO);
        root.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-16f, -6f, 0f, 16f, 24f, 1f), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (!player.hasEffect(ModEffects.POWER.get()) || player.isInvisible() || player.isSpectator()
                || player.hasEffect(ModEffects.CUBED.get())) {
            return;
        }

        boolean air = !player.onGround() || player.getAbilities().flying;
        float angle = air
                ? 0.55f + 0.35f * Mth.sin(ageInTicks * 0.35f)
                : 0.25f + 0.03f * Mth.sin(ageInTicks * 0.1f);

        left.setPos(2f, 2f, 2.5f);
        left.yRot = -angle;
        right.setPos(-2f, 2f, 2.5f);
        right.yRot = angle;

        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
        left.render(poseStack, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        right.render(poseStack, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
