package net.minecraft.client.model;

import com.shioh.sengoku.client.renderer.SengokuRenderState;
import net.minecraft.client.model.geom.ModelPart;

public abstract class HierarchicalModel<E> extends EntityModel<SengokuRenderState> {
    public HierarchicalModel(ModelPart root) {
        super(root);
    }

    public HierarchicalModel() {
        super(null);
    }

    public void setupAnim(E entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    public void prepareMobModel(E entity, float limbSwing, float limbSwingAmount, float partialTick) {}

    public void copyPropertiesTo(EntityModel<?> other) {}

    @Override
    public void setupAnim(SengokuRenderState state) {
        super.setupAnim(state);
        if (state != null) {
            try {
                setupAnim((E) state.entity, state.walkAnimationPos, state.walkAnimationSpeed, state.ageInTicks, state.yRot, state.xRot);
            } catch (Throwable ignored) {
            }
        }
    }
}
