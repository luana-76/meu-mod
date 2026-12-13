package com.survivorauth.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Integração com o Serene Seasons: world/serverconfig/survivorauth-seasons.toml
 *
 * O Serene Seasons é opcional. Sem ele instalado nada aqui faz efeito. O frio de inverno e o calor de verão
 * ficam no datapack (zs:frio/tick e zs:quente/tick); aqui ficam só o crescimento das plantas e o relógio.
 */
public final class SeasonConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.BooleanValue ADVANCE_WHEN_TIME_FROZEN;

    public static final ModConfigSpec.DoubleValue GROWTH_SPRING;
    public static final ModConfigSpec.DoubleValue GROWTH_SUMMER;
    public static final ModConfigSpec.DoubleValue GROWTH_AUTUMN;
    public static final ModConfigSpec.DoubleValue GROWTH_WINTER;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("general");
        ENABLED = b
                .comment("Liga a integração com o Serene Seasons (frio de inverno, calor de verão e plantio por estação).")
                .define("enabled", true);
        ADVANCE_WHEN_TIME_FROZEN = b
                .comment("O Serene Seasons conta as estações pelo relógio do dia. Com a gamerule doDaylightCycle desligada",
                        "(noite permanente do zs:clima/ativar) o relógio não anda e as estações ficariam paradas.",
                        "true: o mod faz a estação andar sozinha nesse caso, no mesmo ritmo de um dia normal (24000 ticks).",
                        "A duração de cada estação continua sendo a do próprio Serene Seasons (sub_season_duration).")
                .define("advanceWhenTimeFrozen", true);
        b.pop();

        b.push("garden");
        GROWTH_SPRING = b
                .comment("Velocidade de crescimento das plantas do canteiro na primavera (1.0 = normal) (estimado).")
                .defineInRange("growthSpring", 1.0, 0.0, 5.0);
        GROWTH_SUMMER = b
                .comment("Verão (estimado).")
                .defineInRange("growthSummer", 1.25, 0.0, 5.0);
        GROWTH_AUTUMN = b
                .comment("Outono (estimado).")
                .defineInRange("growthAutumn", 0.75, 0.0, 5.0);
        GROWTH_WINTER = b
                .comment("Inverno. 0 = a planta não cresce no inverno (estimado).")
                .defineInRange("growthWinter", 0.4, 0.0, 5.0);
        b.pop();

        SPEC = b.build();
    }

    private SeasonConfig() {}
}
