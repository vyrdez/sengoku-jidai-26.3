package com.shioh.sengoku.client.renderer;

import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.illager.AbstractIllager;

public abstract class SengokuIllagerRenderer<T extends AbstractIllager> extends IllagerRenderer<T, IllagerRenderState> {
    public SengokuIllagerRenderer(Context context, IllagerModel<IllagerRenderState> model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    public IllagerRenderState createRenderState() {
        return new IllagerRenderState();
    }

    @Override
    public Identifier getTextureLocation(IllagerRenderState state) {
        return getTextureLocation((T) null);
    }

    public abstract Identifier getTextureLocation(T entity);
}
