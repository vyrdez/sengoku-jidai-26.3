package com.shioh.sengoku.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

public abstract class SengokuLivingEntityRenderer<T extends LivingEntity, M extends EntityModel<? super SengokuRenderState>> extends LivingEntityRenderer<T, SengokuRenderState, M> {
    public SengokuLivingEntityRenderer(Context context, M model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    public SengokuRenderState createRenderState() {
        return new SengokuRenderState();
    }

    @Override
    public void extractRenderState(T entity, SengokuRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTick);
    }

    @Override
    public Identifier getTextureLocation(SengokuRenderState state) {
        if (state != null && state.entity != null) {
            try {
                return getTextureLocation((T) state.entity);
            } catch (Throwable ignored) {}
        }
        return getDefaultTexture();
    }

    public Identifier getTextureLocation(T entity) {
        return getDefaultTexture();
    }

    protected Identifier getDefaultTexture() {
        return null;
    }

    @Override
    protected void scale(SengokuRenderState state, PoseStack poseStack) {
        super.scale(state, poseStack);
        if (state != null && state.entity != null) {
            try {
                scale((T) state.entity, poseStack, 0.0F);
            } catch (Throwable ignored) {}
        }
    }

    protected void scale(T entity, PoseStack poseStack, float partialTickTime) {}

    @Override
    protected boolean shouldShowName(T entity, double d) {
        return shouldShowName(entity) && super.shouldShowName(entity, d);
    }

    protected boolean shouldShowName(T entity) {
        return true;
    }
}
