package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

public abstract class TextureSheetParticle extends SingleQuadParticle {
    protected TextureSheetParticle(ClientLevel clientLevel, double d, double e, double f, double g, double h, double i) {
        super(clientLevel, d, e, f, g, h, i, null);
    }

    protected TextureSheetParticle(ClientLevel clientLevel, double d, double e, double f) {
        super(clientLevel, d, e, f, null);
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        if (this.sprite != null) {
            return SingleQuadParticle.Layer.bySprite(this.sprite);
        }
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }
}
