package com.survivorauth.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Regras do plantio estilo DayZ: world/serverconfig/survivorauth-garden.toml
 *
 * Tempos de crescimento, rendimento e consumo de água seguem a wiki do DayZ. Os valores que a wiki NÃO informa
 * (secar, apodrecer, pragas, quanto a água dura) são estimativas minhas e estão marcados "(estimado)":
 * ajuste aqui até ficar com a sensação do servidor que você quer copiar.
 */
public final class GardenConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue DIG_REQUIRES_SNEAK;
    public static final ModConfigSpec.IntValue MIN_FLAT_NEIGHBORS;

    public static final ModConfigSpec.DoubleValue TOMATO_MINUTES;
    public static final ModConfigSpec.DoubleValue ZUCCHINI_MINUTES;
    public static final ModConfigSpec.DoubleValue PEPPER_MINUTES;
    public static final ModConfigSpec.DoubleValue POTATO_MINUTES;
    public static final ModConfigSpec.DoubleValue PUMPKIN_MINUTES;
    public static final ModConfigSpec.DoubleValue GROWTH_VARIANCE_PERCENT;

    public static final ModConfigSpec.DoubleValue PLANT_MATERIAL_TIME_FACTOR;
    public static final ModConfigSpec.DoubleValue LIME_TIME_FACTOR;

    public static final ModConfigSpec.BooleanValue RAIN_WATERS;
    public static final ModConfigSpec.DoubleValue WATER_DRAIN_MINUTES;
    public static final ModConfigSpec.DoubleValue DRY_DEATH_MINUTES;
    public static final ModConfigSpec.DoubleValue SPOIL_MINUTES;

    public static final ModConfigSpec.DoubleValue PEST_CHANCE_PERCENT_PER_MINUTE;
    public static final ModConfigSpec.DoubleValue SPRAY_PROTECTION_MINUTES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("digging");
        DIG_REQUIRES_SNEAK = b
                .comment("true: abrir um canteiro exige SHIFT + botão direito (pá, enxada ou picareta) na terra.",
                        "false: o botão direito sozinho cava (conflita com fazer trilha/arar do Minecraft).")
                .define("requireSneak", true);
        MIN_FLAT_NEIGHBORS = b
                .comment("Terreno muito inclinado não aceita canteiro (regra do DayZ).",
                        "Quantos dos 4 blocos vizinhos precisam estar no mesmo nível. 0 = aceita qualquer terreno.")
                .defineInRange("minFlatNeighbors", 2, 0, 4);
        b.pop();

        b.push("growth");
        TOMATO_MINUTES = b.comment("Minutos reais até o tomate amadurecer (wiki DayZ: 27,5).")
                .defineInRange("tomatoMinutes", 27.5, 0.5, 600.0);
        ZUCCHINI_MINUTES = b.comment("Abobrinha (wiki DayZ: 22,5).")
                .defineInRange("zucchiniMinutes", 22.5, 0.5, 600.0);
        PEPPER_MINUTES = b.comment("Pimentão (wiki DayZ: 37,5).")
                .defineInRange("pepperMinutes", 37.5, 0.5, 600.0);
        POTATO_MINUTES = b.comment("Batata (wiki DayZ: 47,5).")
                .defineInRange("potatoMinutes", 47.5, 0.5, 600.0);
        PUMPKIN_MINUTES = b.comment("Abóbora (wiki DayZ: 47,5).")
                .defineInRange("pumpkinMinutes", 47.5, 0.5, 600.0);
        GROWTH_VARIANCE_PERCENT = b
                .comment("A wiki diz que o tempo varia \"alguns minutos\". Cada planta sorteia o tempo +/- esse %.")
                .defineInRange("varianceDeviationPercent", 10.0, 0.0, 50.0);
        PLANT_MATERIAL_TIME_FACTOR = b
                .comment("Matéria vegetal como adubo: multiplica o tempo de crescimento (1.0 = sem efeito).",
                        "0.79 = média da tabela de tempos da wiki antiga do DayZ.")
                .defineInRange("plantMaterialTimeFactor", 0.79, 0.1, 1.0);
        LIME_TIME_FACTOR = b
                .comment("Cal de jardim como adubo: multiplica o tempo de crescimento.",
                        "0.67 = média da tabela de tempos da wiki antiga do DayZ.")
                .defineInRange("limeTimeFactor", 0.67, 0.1, 1.0);
        b.pop();

        b.push("water");
        RAIN_WATERS = b.comment("A chuva rega os canteiros expostos ao céu (regra do DayZ).")
                .define("rainWaters", true);
        WATER_DRAIN_MINUTES = b
                .comment("Minutos para a água do canteiro (200 mL) secar enquanto a planta cresce (estimado).")
                .defineInRange("drainMinutes", 25.0, 1.0, 600.0);
        DRY_DEATH_MINUTES = b
                .comment("Minutos sem água até a planta secar e sumir. A wiki diz só \"depois de um tempo\" (estimado).")
                .defineInRange("dryDeathMinutes", 10.0, 0.5, 600.0);
        b.pop();

        b.push("ripening");
        SPOIL_MINUTES = b
                .comment("Minutos depois de madura até a planta apodrecer se ninguém colher (estimado).")
                .defineInRange("spoilMinutes", 10.0, 0.5, 600.0);
        b.pop();

        b.push("pests");
        PEST_CHANCE_PERCENT_PER_MINUTE = b
                .comment("Chance (%) por minuto de a planta pegar praga enquanto cresce. 0 = sem pragas (estimado).",
                        "Planta com praga que chega a madura fica marrom e não dá nada. Spray desinfetante cura/protege.")
                .defineInRange("chancePercentPerMinute", 0.7, 0.0, 100.0);
        SPRAY_PROTECTION_MINUTES = b
                .comment("Minutos de proteção contra pragas depois de usar o spray (estimado).")
                .defineInRange("sprayProtectionMinutes", 15.0, 0.0, 600.0);
        b.pop();

        SPEC = b.build();
    }

    private GardenConfig() {}
}
