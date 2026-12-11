package com.survivorauth.client;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.soldier.ZombieSoldierEntity;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Mesmo corpo do soldado, textura de infectado e braços de zumbi esticados. */
public class ZombieSoldierRenderer
        extends HumanoidMobRenderer<ZombieSoldierEntity, SoldierModel<ZombieSoldierEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(SurvivorAuth.MODID, "textures/entity/soldado_zumbi.png");

    public ZombieSoldierRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(SoldierModel.LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(ZombieSoldierEntity entity) {
        return TEXTURE;
    }

    private static final class Model extends SoldierModel<ZombieSoldierEntity> {
        Model(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(ZombieSoldierEntity entity, float limbSwing, float limbSwingAmount,
                              float age, float headYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
            AnimationUtils.animateZombieArms(leftArm, rightArm, entity.isAggressive(), attackTime, age);
        }
    }
}
