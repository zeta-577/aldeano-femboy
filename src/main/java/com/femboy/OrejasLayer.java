package com.femboy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.npc.Villager;

public class OrejasLayer extends RenderLayer<Villager, VillagerModel<Villager>> {
    static final ModelLayerLocation CAPA = new ModelLayerLocation(FemboyMod.id("orejas"), "main");
    private final ModelPart orejas;

    OrejasLayer(RenderLayerParent<Villager, VillagerModel<Villager>> padre, ModelPart orejas) {
        super(padre);
        this.orejas = orejas;
    }

    static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        malla.getRoot().addOrReplaceChild("orejas", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, -13, -1, 3, 3, 1)
                .texOffs(0, 0).addBox(1.5f, -13, -1, 3, 3, 1)
                .texOffs(0, 8).addBox(-4f, -14, -1, 2, 1, 1)
                .texOffs(0, 8).addBox(2f, -14, -1, 2, 1, 1), PartPose.ZERO);
        return LayerDefinition.create(malla, 32, 32);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int luz, Villager v, float paso,
                       float fuerza, float parcial, float edad, float giro, float inclinacion) {
        if (v.isInvisible() || v.getVillagerData().getProfession() != FemboyMod.FEMBOY) return;
        pose.pushPose();
        getParentModel().getHead().translateAndRotate(pose);
        VertexConsumer vc = buffers.getBuffer(
                RenderType.entityCutoutNoCull(FemboyMod.id("textures/entity/orejas.png")));
        orejas.render(pose, vc, luz, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
