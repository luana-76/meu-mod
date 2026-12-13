package com.survivorauth.config;

import java.util.List;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Configuração do servidor: world/serverconfig/survivorauth-server.toml */
public final class ServerConfig {
    public enum RequireLogin { OFFLINE_ONLY, ALWAYS }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<RequireLogin> REQUIRE_LOGIN;
    public static final ModConfigSpec.IntValue LOGIN_TIMEOUT_SECONDS;
    public static final ModConfigSpec.IntValue MIN_PASSWORD_LENGTH;
    public static final ModConfigSpec.IntValue HASH_ITERATIONS;
    public static final ModConfigSpec.IntValue MAX_ATTEMPTS;
    public static final ModConfigSpec.IntValue LOCKOUT_MINUTES;
    public static final ModConfigSpec.BooleanValue SHOP_GRANTS_ENABLED;

    public static final ModConfigSpec.IntValue VIP_KIT_COOLDOWN_HOURS;

    public static final ModConfigSpec.IntValue SOLDIERS_PER_VILLAGE;

    public static final ModConfigSpec.IntValue TURN_CHANCE;
    public static final ModConfigSpec.IntValue TURN_DELAY_SECONDS;

    public static final ModConfigSpec.BooleanValue CARS_ENABLED;
    public static final ModConfigSpec.IntValue CARS_MAX;
    public static final ModConfigSpec.IntValue CARS_INTERVAL_SECONDS;
    public static final ModConfigSpec.IntValue CARS_MIN_DISTANCE;
    public static final ModConfigSpec.IntValue CARS_MAX_DISTANCE;

    public static final ModConfigSpec.BooleanValue CLOTHES_ENABLED;
    public static final ModConfigSpec.IntValue CLOTHES_INTERVAL_SECONDS;
    public static final ModConfigSpec.IntValue CLOTHES_MAX_PER_PLAYER;
    public static final ModConfigSpec.IntValue CLOTHES_MIN_DISTANCE;
    public static final ModConfigSpec.IntValue CLOTHES_MAX_DISTANCE;

    public static final ModConfigSpec.ConfigValue<List<? extends String>> SUPER_ADMINS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        REQUIRE_LOGIN = b
                .comment("OFFLINE_ONLY: pede senha só quando o servidor está com online-mode=false.",
                        "ALWAYS: pede senha em qualquer servidor.")
                .defineEnum("requireLogin", RequireLogin.OFFLINE_ONLY);

        LOGIN_TIMEOUT_SECONDS = b
                .comment("Segundos que o jogador tem para entrar/registrar antes de ser expulso.")
                .defineInRange("loginTimeoutSeconds", 90, 10, 600);

        MIN_PASSWORD_LENGTH = b
                .comment("Tamanho mínimo da senha.")
                .defineInRange("minPasswordLength", 6, 1, 64);

        HASH_ITERATIONS = b
                .comment("Iterações do PBKDF2 para NOVAS senhas (mais = mais seguro e mais lento).")
                .defineInRange("hashIterations", 210_000, 10_000, 2_000_000);

        MAX_ATTEMPTS = b
                .comment("Senhas erradas permitidas por IP antes de expulsar.")
                .defineInRange("failedAttempts.maxAttempts", 5, 1, 50);

        LOCKOUT_MINUTES = b
                .comment("Minutos que o IP fica impedido de entrar depois de estourar as tentativas.",
                        "0 = só expulsa, sem bloquear.")
                .defineInRange("failedAttempts.lockoutMinutes", 10, 0, 1440);

        SHOP_GRANTS_ENABLED = b
                .comment("true: quando o jogador compra uma roupa VIP na loja, o servidor entrega a peça.",
                        "ATENÇÃO: o saldo da loja ainda é só do cliente, então o servidor não confere o pagamento.",
                        "Em servidor público deixe false até existir uma carteira no servidor.")
                .define("shopGrantsEnabled", true);

        VIP_KIT_COOLDOWN_HOURS = b
                .comment("Horas até o VIP poder resgatar o mesmo item de novo no /vip kit.")
                .defineInRange("vipKitCooldownHours", 24, 0, 720);

        SOLDIERS_PER_VILLAGE = b
                .comment("Quantos aldeões soldados cada vila mantém (0 = não aparecem sozinhos).")
                .defineInRange("soldiersPerVillage", 3, 0, 20);

        TURN_CHANCE = b
                .comment("Chance (%) de um ataque de zumbi infectar aldeão ou soldado. Morto por zumbi sempre vira.")
                .defineInRange("villagerInfection.chancePercent", 100, 0, 100);
        TURN_DELAY_SECONDS = b
                .comment("Segundos entre a mordida e virar zumbi.")
                .defineInRange("villagerInfection.delaySeconds", 15, 1, 600);

        CARS_ENABLED = b
                .comment("Carros abandonados pelo mapa (Ultimate Car Mod), quebrados e sem peças, estilo DayZ.")
                .define("veiculos.ativado", true);
        CARS_MAX = b
                .comment("Limite global de carros abandonados no mundo (conta os de chunks descarregados também).")
                .defineInRange("veiculos.maxCarros", 8, 0, 1000);
        CARS_INTERVAL_SECONDS = b
                .comment("De quanto em quanto tempo o servidor tenta criar um carro novo, em segundos.")
                .defineInRange("veiculos.intervaloSegundos", 300, 5, 86400);
        CARS_MIN_DISTANCE = b
                .comment("Distância mínima do jogador sorteado para o carro aparecer, em blocos.")
                .defineInRange("veiculos.distanciaMin", 48, 16, 512);
        CARS_MAX_DISTANCE = b
                .comment("Distância máxima do jogador sorteado para o carro aparecer, em blocos.")
                .defineInRange("veiculos.distanciaMax", 128, 32, 1024);

        CLOTHES_ENABLED = b
                .comment("Roupas de frio e calor jogadas pelo mapa (além dos baús e da loja).")
                .define("roupas.ativado", true);
        CLOTHES_INTERVAL_SECONDS = b
                .comment("De quanto em quanto tempo o servidor tenta jogar uma roupa de clima perto de um jogador, em segundos.")
                .defineInRange("roupas.intervaloSegundos", 90, 5, 86400);
        CLOTHES_MAX_PER_PLAYER = b
                .comment("Máximo de roupas de clima já jogadas no chão num raio de 128 blocos do jogador sorteado.",
                        "Elas não somem sozinhas; quando o limite é atingido, para de jogar novas ali.")
                .defineInRange("roupas.maxPorJogador", 6, 0, 200);
        CLOTHES_MIN_DISTANCE = b
                .comment("Distância mínima do jogador para a roupa aparecer, em blocos.")
                .defineInRange("roupas.distanciaMin", 24, 8, 512);
        CLOTHES_MAX_DISTANCE = b
                .comment("Distância máxima do jogador para a roupa aparecer, em blocos.")
                .defineInRange("roupas.distanciaMax", 96, 16, 1024);

        SUPER_ADMINS = b
                .comment("Superadmins: acesso total ao /admin, inclusive criar grupos e dar cargos",
                        "(como o superadmins.txt do VPP). Nome do jogador ou UUID, ex.: [\"Fulano\", \"0f1e...\"].",
                        "OP nível 4 também conta como superadmin. Os demais cargos ficam em /admin permissoes.")
                .defineListAllowEmpty("admin.superAdmins", List.of(), o -> o instanceof String);

        SPEC = b.build();
    }

    private ServerConfig() {}
}
