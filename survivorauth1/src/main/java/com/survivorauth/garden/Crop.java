package com.survivorauth.garden;

import com.survivorauth.config.GardenConfig;

import net.minecraft.util.StringRepresentable;

/**
 * Culturas do plantio estilo DayZ. Valores base (colheita, matéria vegetal, sementes ao cortar) vêm da wiki do DayZ;
 * o tempo de crescimento fica em config/GardenConfig (em minutos reais).
 */
public enum Crop implements StringRepresentable {
    NONE("none", 0, 0, 0, 0),
    TOMATO("tomato", 7, 1, 4, 8),
    ZUCCHINI("zucchini", 3, 1, 4, 4),
    PEPPER("pepper", 3, 1, 11, 11),
    POTATO("potato", 3, 1, 0, 0),
    PUMPKIN("pumpkin", 2, 2, 46, 46);

    private final String id;
    /** Frutos por colheita. */
    public final int fruits;
    /** Matéria vegetal por colheita. */
    public final int plantMaterial;
    /** Sementes ao cortar o fruto com uma lâmina (0 = não dá sementes; a batata é plantada inteira). */
    public final int seedsMin;
    public final int seedsMax;

    Crop(String id, int fruits, int plantMaterial, int seedsMin, int seedsMax) {
        this.id = id;
        this.fruits = fruits;
        this.plantMaterial = plantMaterial;
        this.seedsMin = seedsMin;
        this.seedsMax = seedsMax;
    }

    /** Tempo médio de crescimento, em minutos reais (configurável). */
    public double growthMinutes() {
        return switch (this) {
            case TOMATO -> GardenConfig.TOMATO_MINUTES.get();
            case ZUCCHINI -> GardenConfig.ZUCCHINI_MINUTES.get();
            case PEPPER -> GardenConfig.PEPPER_MINUTES.get();
            case POTATO -> GardenConfig.POTATO_MINUTES.get();
            case PUMPKIN -> GardenConfig.PUMPKIN_MINUTES.get();
            case NONE -> 0.0;
        };
    }

    public static Crop byId(String id) {
        for (Crop c : values()) if (c.id.equals(id)) return c;
        return NONE;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
