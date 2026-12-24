package com.femboy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.VillagerRenderer;

public class FemboyCliente implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(OrejasLayer.CAPA, OrejasLayer::crear);
        BlockRenderLayerMap.INSTANCE.putBlock(FemboyMod.PELUCHE, RenderType.cutout());
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((tipo, render, ayuda, contexto) -> {
            if (render instanceof VillagerRenderer aldeano) {
                ayuda.register(new OrejasLayer(aldeano, contexto.bakeLayer(OrejasLayer.CAPA)));
            }
        });
    }
}
