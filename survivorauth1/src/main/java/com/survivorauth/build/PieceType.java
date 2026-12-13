package com.survivorauth.build;

import com.survivorauth.config.BuildConfig;

import net.minecraft.core.Direction;

/**
 * As quatro peças encaixáveis. Cada peça ocupa 1 bloco; para uma parede alta, empilhe paredes.
 *
 * Números base (madeira / metal). Custo é em tábuas (madeira) ou barras de ferro (metal), gasto aos poucos a cada martelada.
 * Perda de estabilidade: quanto a peça perde em relação à vizinha que a sustenta (veja BuildStability).
 */
public enum PieceType {
    //          id          custo  custo  marteladas  vida   vida   perda   perda   perda   passa
    //                      mad.   metal  (madeira)   mad.   metal  embaixo lado    em cima apoio?
    FOUNDATION("fundacao",   24,    16,     10,        800,  2400,   35,     35,     35,    true),
    WALL      ("parede",     16,    12,      8,        600,  1800,    8,     28,     30,    true),
    DOOR      ("porta",      12,    10,      6,        350,  1100,    8,     40,     40,    false),
    ROOF      ("teto",       16,    12,      8,        450,  1400,   12,     22,     30,    true);

    private final String id;
    private final int woodCost, metalCost, woodSteps, woodHp, metalHp;
    private final int decayFromBelow, decaySide, decayFromAbove;
    private final boolean structural;

    PieceType(String id, int woodCost, int metalCost, int woodSteps, int woodHp, int metalHp,
              int decayFromBelow, int decaySide, int decayFromAbove, boolean structural) {
        this.id = id;
        this.woodCost = woodCost;
        this.metalCost = metalCost;
        this.woodSteps = woodSteps;
        this.woodHp = woodHp;
        this.metalHp = metalHp;
        this.decayFromBelow = decayFromBelow;
        this.decaySide = decaySide;
        this.decayFromAbove = decayFromAbove;
        this.structural = structural;
    }

    public String id() { return id; }

    /** Porta não sustenta ninguém (como no Rust): ela recebe apoio mas não passa adiante. */
    public boolean passesSupport() { return structural; }

    /** Materiais para terminar a peça do zero. */
    public int cost(BuildTier tier) {
        int base = tier == BuildTier.METAL ? metalCost : woodCost;
        return Math.max(1, (int) Math.round(base * BuildConfig.COST_MULTIPLIER.get()));
    }

    /** Marteladas até a peça ficar pronta. */
    public int steps(BuildTier tier) {
        double base = tier == BuildTier.METAL ? woodSteps * 1.5 : woodSteps;
        return Math.max(1, (int) Math.round(base * BuildConfig.STEPS_MULTIPLIER.get()));
    }

    public int maxHp(BuildTier tier) {
        int base = tier == BuildTier.METAL ? metalHp : woodHp;
        return Math.max(1, (int) Math.round(base * BuildConfig.HP_MULTIPLIER.get()));
    }

    /** Vida da peça ainda em construção (a "estrutura"): fraca, um quarto da vida final. */
    public int frameHp(BuildTier tier) {
        return Math.max(1, maxHp(tier) / 4);
    }

    /**
     * Estabilidade perdida ao passar de uma peça vizinha para esta.
     * @param fromSupportTo direção que vai da peça que apoia até esta (UP = apoiada por baixo, DOWN = pendurada).
     */
    public int decay(BuildTier tier, Direction fromSupportTo) {
        int base;
        if (fromSupportTo == Direction.UP) base = decayFromBelow;
        else if (fromSupportTo == Direction.DOWN) base = decayFromAbove;
        else base = decaySide;
        return Math.max(1, Math.round(base * tier.decayFactor()));
    }
}
