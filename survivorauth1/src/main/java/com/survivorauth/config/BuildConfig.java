package com.survivorauth.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Regras do sistema de construção: world/serverconfig/survivorauth-build.toml
 *
 * Vida, custo e tempo de cada peça ficam em com.survivorauth.build.PieceType; aqui estão os multiplicadores e as
 * regras de dano. Todos os números de dano/vida são estimativas de equilíbrio: ajuste até ficar com a sensação desejada.
 */
public final class BuildConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue STABILITY_ENABLED;
    public static final ModConfigSpec.DoubleValue COST_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue STEPS_MULTIPLIER;
    public static final ModConfigSpec.IntValue STEP_COOLDOWN_TICKS;

    public static final ModConfigSpec.DoubleValue HP_MULTIPLIER;
    public static final ModConfigSpec.IntValue REPAIR_HP_PERCENT;
    public static final ModConfigSpec.IntValue REPAIR_COST_PERCENT;

    public static final ModConfigSpec.IntValue DEMOLISH_REFUND_PERCENT;
    public static final ModConfigSpec.IntValue DESTROY_DROP_PERCENT;
    public static final ModConfigSpec.IntValue COLLAPSE_DROP_PERCENT;
    public static final ModConfigSpec.BooleanValue OWNER_ONLY_DEMOLISH;
    public static final ModConfigSpec.BooleanValue BLOCK_VANILLA_BREAKING;

    public static final ModConfigSpec.BooleanValue ZOMBIES_ATTACK;
    public static final ModConfigSpec.DoubleValue ZOMBIE_DAMAGE_PER_SECOND;
    public static final ModConfigSpec.DoubleValue BULLET_DAMAGE;
    public static final ModConfigSpec.DoubleValue ARROW_DAMAGE;
    public static final ModConfigSpec.DoubleValue EXPLOSION_DAMAGE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("building");
        STABILITY_ENABLED = b
                .comment("true: peça sem apoio desaba (fundação em chão firme é a origem; cada peça perde estabilidade com a distância).",
                        "false: qualquer peça pode ser colocada em qualquer lugar e nunca desaba.")
                .define("stabilityEnabled", true);
        COST_MULTIPLIER = b
                .comment("Multiplica o custo em materiais de todas as peças (1.0 = padrão).")
                .defineInRange("costMultiplier", 1.0, 0.1, 20.0);
        STEPS_MULTIPLIER = b
                .comment("Multiplica quantas marteladas cada peça leva para ficar pronta (1.0 = padrão).")
                .defineInRange("stepsMultiplier", 1.0, 0.1, 20.0);
        STEP_COOLDOWN_TICKS = b
                .comment("Ticks entre uma martelada e outra (20 ticks = 1 segundo). Segurar o botão direito repete sozinho.")
                .defineInRange("stepCooldownTicks", 8, 1, 100);
        b.pop();

        b.push("durability");
        HP_MULTIPLIER = b
                .comment("Multiplica a vida de todas as peças (1.0 = padrão).")
                .defineInRange("hpMultiplier", 1.0, 0.1, 50.0);
        REPAIR_HP_PERCENT = b
                .comment("Cada martelada de reparo devolve esta % da vida máxima da peça.")
                .defineInRange("repairHpPercent", 20, 1, 100);
        REPAIR_COST_PERCENT = b
                .comment("Cada martelada de reparo gasta esta % do custo total da peça em materiais (mínimo 1 item).")
                .defineInRange("repairCostPercent", 10, 0, 100);
        b.pop();

        b.push("refunds");
        DEMOLISH_REFUND_PERCENT = b
                .comment("Demolir com o martelo devolve esta % dos materiais já gastos na peça.")
                .defineInRange("demolishRefundPercent", 50, 0, 100);
        DESTROY_DROP_PERCENT = b
                .comment("Peça destruída por dano (zumbi, tiro, explosão) solta esta % dos materiais já gastos.")
                .defineInRange("destroyDropPercent", 15, 0, 100);
        COLLAPSE_DROP_PERCENT = b
                .comment("Peça que desaba por falta de apoio solta esta % dos materiais já gastos.")
                .defineInRange("collapseDropPercent", 25, 0, 100);
        OWNER_ONLY_DEMOLISH = b
                .comment("true: só quem construiu a peça (ou admin/criativo) pode demolir com o martelo.",
                        "Os outros jogadores só conseguem derrubar a peça causando dano.")
                .define("ownerOnlyDemolish", true);
        BLOCK_VANILLA_BREAKING = b
                .comment("true: no survival não dá para quebrar peça na mão/picareta; só demolindo com o martelo ou causando dano.")
                .define("blockVanillaBreaking", true);
        b.pop();

        b.push("damage");
        ZOMBIES_ATTACK = b
                .comment("Zumbis que estão perseguindo alguém e ficam travados numa peça fechada passam a danificá-la.")
                .define("zombiesAttackPieces", true);
        ZOMBIE_DAMAGE_PER_SECOND = b
                .comment("Dano por segundo que cada zumbi causa na peça em que está batendo.")
                .defineInRange("zombieDamagePerSecond", 6.0, 0.0, 10000.0);
        BULLET_DAMAGE = b
                .comment("Dano por tiro (TaCZ) numa peça. Precisa do TaCZ instalado; veja TaczBridge.")
                .defineInRange("bulletDamage", 12.0, 0.0, 10000.0);
        ARROW_DAMAGE = b
                .comment("Dano por flecha/projétil comum numa peça.")
                .defineInRange("arrowDamage", 3.0, 0.0, 10000.0);
        EXPLOSION_DAMAGE = b
                .comment("Dano em cada peça atingida por uma explosão.")
                .defineInRange("explosionDamage", 150.0, 0.0, 100000.0);
        b.pop();

        SPEC = b.build();
    }

    private BuildConfig() {}
}
