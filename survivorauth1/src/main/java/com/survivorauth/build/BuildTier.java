package com.survivorauth.build;

import net.minecraft.util.StringRepresentable;

/** Material da peça. A planta de madeira cria peças de madeira; o martelo melhora para metal. */
public enum BuildTier implements StringRepresentable {
    WOOD("wood", 1.0F),
    METAL("metal", 0.7F);

    private final String id;
    private final float decayFactor;

    BuildTier(String id, float decayFactor) {
        this.id = id;
        this.decayFactor = decayFactor;
    }

    /** Multiplicador da perda de estabilidade: peça de metal passa mais apoio adiante. */
    public float decayFactor() { return decayFactor; }

    @Override
    public String getSerializedName() { return id; }
}
