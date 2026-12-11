package com.survivorauth.client;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.soldier.SoldierEntity;
import com.survivorauth.soldier.SoldierRegistry;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class SoldierRenderer extends HumanoidMobRenderer<SoldierEntity, SoldierModel<SoldierEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SurvivorAuth.MODID, "textures/entity/soldado.png");

    public SoldierRenderer(EntityRendererProvider.Context context) {
        super(context, new SoldierModel<>(context.bakeLayer(SoldierModel.LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(SoldierEntity entity) {
        return TEXTURE;
    }

    @EventBusSubscriber(modid = SurvivorAuth.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent
        public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(SoldierModel.LAYER, SoldierModel::createLayer);
        }

        @SubscribeEvent
        public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(SoldierRegistry.SOLDIER.get(), SoldierRenderer::new);
            event.registerEntityRenderer(SoldierRegistry.ZOMBIE_SOLDIER.get(), ZombieSoldierRenderer::new);
        }

        private Registration() {}
    }
}
