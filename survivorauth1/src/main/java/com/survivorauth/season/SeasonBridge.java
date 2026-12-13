package com.survivorauth.season;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import com.mojang.logging.LogUtils;
import com.survivorauth.SurvivorAuth;
import com.survivorauth.config.SeasonConfig;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Ponte com o Serene Seasons. O mod não depende dele na compilação (mesmo esquema do TaczBridge): tudo é lido por
 * reflexão e, se o Serene Seasons não estiver instalado ou a versão for diferente, nada acontece e o log avisa.
 *
 * Faz duas coisas:
 *  1. Publica a estação do overworld no placar zs_estacao (jogador falso #estacao): 0 primavera, 1 verão,
 *     2 outono, 3 inverno. O datapack lê isso em zs:frio/tick e zs:quente/tick.
 *  2. Se o relógio do dia está parado (doDaylightCycle false), faz a estação andar sozinha, porque o Serene Seasons
 *     só conta tempo quando o relógio do dia anda.
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class SeasonBridge {
    public static final int NONE = -1;
    public static final int SPRING = 0;
    public static final int SUMMER = 1;
    public static final int AUTUMN = 2;
    public static final int WINTER = 3;

    private static final String OBJECTIVE = "zs_estacao";

    private static boolean failed;
    private static boolean ready;

    private static Method getSeasonState;   // SeasonHelper.getSeasonState(Level)
    private static Method getSeason;        // ISeasonState.getSeason()
    private static Method getCycleDuration; // ISeasonState.getCycleDuration()
    private static Method getSavedData;     // SeasonHandler.getSeasonSavedData(Level)
    private static Method sendUpdate;       // SeasonHandler.sendSeasonUpdate(Level)
    private static Field cycleTicks;        // SeasonSavedData.seasonCycleTicks
    private static GameRules.Key<GameRules.BooleanValue> doSeasonCycle;

    /** Estação atual do overworld (SPRING..WINTER), ou NONE se o Serene Seasons não está disponível. */
    public static int current(Level level) {
        if (level == null || level.dimension() != Level.OVERWORLD || !init()) return NONE;
        try {
            Object state = getSeasonState.invoke(null, level);
            Object season = getSeason.invoke(state);
            return ((Enum<?>) season).ordinal();
        } catch (Throwable t) {
            disable(t);
            return NONE;
        }
    }

    /** Multiplicador de crescimento das plantas pela estação (1.0 se não houver estação). */
    public static double gardenFactor(Level level) {
        return switch (current(level)) {
            case SPRING -> SeasonConfig.GROWTH_SPRING.get();
            case SUMMER -> SeasonConfig.GROWTH_SUMMER.get();
            case AUTUMN -> SeasonConfig.GROWTH_AUTUMN.get();
            case WINTER -> SeasonConfig.GROWTH_WINTER.get();
            default -> 1.0;
        };
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!SeasonConfig.ENABLED.get() || !init()) return;
        MinecraftServer server = event.getServer();
        ServerLevel overworld = server.overworld();

        advanceIfTimeFrozen(server, overworld);

        if (server.getTickCount() % 20 == 0) {
            publish(server, overworld);
            refreshClients(overworld);
        }
    }

    /** Escreve a estação em #estacao zs_estacao (o objetivo é criado por zs:load). */
    private static void publish(MinecraftServer server, ServerLevel overworld) {
        int season = current(overworld);
        if (season == NONE || server.getScoreboard().getObjective(OBJECTIVE) == null) return;
        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withPermission(4).withSuppressedOutput(),
                "scoreboard players set #estacao " + OBJECTIVE + " " + season);
    }

    private static void advanceIfTimeFrozen(MinecraftServer server, ServerLevel level) {
        if (!SeasonConfig.ADVANCE_WHEN_TIME_FROZEN.get()) return;
        if (level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) return;          // relógio andando: o mod cuida
        if (doSeasonCycle != null && !level.getGameRules().getBoolean(doSeasonCycle)) return;
        if (server.getPlayerList().getPlayerCount() == 0) return;
        try {
            Object state = getSeasonState.invoke(null, level);
            int cycle = (Integer) getCycleDuration.invoke(state);
            if (cycle <= 0) return;
            Object data = getSavedData.invoke(null, level);
            cycleTicks.setInt(data, Math.floorMod(cycleTicks.getInt(data) + 1, cycle));
            ((SavedData) data).setDirty();
        } catch (Throwable t) {
            disable(t);
        }
    }

    /** Avisa os clientes (cor da grama, neve etc.) a cada segundo, como o Serene Seasons faz quando o relógio anda. */
    private static void refreshClients(ServerLevel level) {
        if (level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) return;
        try {
            sendUpdate.invoke(null, level);
        } catch (Throwable t) {
            disable(t);
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean init() {
        if (ready) return true;
        if (failed) return false;
        if (!ModList.get().isLoaded("sereneseasons")) {
            failed = true;
            return false;
        }
        try {
            Class<?> helper = Class.forName("sereneseasons.api.season.SeasonHelper");
            Class<?> stateClass = Class.forName("sereneseasons.api.season.ISeasonState");
            Class<?> handler = Class.forName("sereneseasons.season.SeasonHandler");
            Class<?> data = Class.forName("sereneseasons.season.SeasonSavedData");

            getSeasonState = helper.getMethod("getSeasonState", Level.class);
            getSeason = stateClass.getMethod("getSeason");
            getCycleDuration = stateClass.getMethod("getCycleDuration");
            getSavedData = handler.getMethod("getSeasonSavedData", Level.class);
            sendUpdate = handler.getMethod("sendSeasonUpdate", Level.class);
            cycleTicks = data.getField("seasonCycleTicks");
            try {
                doSeasonCycle = (GameRules.Key<GameRules.BooleanValue>)
                        Class.forName("sereneseasons.api.SSGameRules").getField("RULE_DOSEASONCYCLE").get(null);
            } catch (Throwable ignored) {
                doSeasonCycle = null; // sem a gamerule: considera sempre ligada
            }
            ready = true;
            LogUtils.getLogger().info("[survivorauth] Serene Seasons encontrado: frio de inverno, calor de verão e plantio por estação ativos.");
            return true;
        } catch (Throwable t) {
            disable(t);
            return false;
        }
    }

    private static void disable(Throwable t) {
        if (!failed) {
            LogUtils.getLogger().warn("[survivorauth] Serene Seasons encontrado, mas a versão dele não tem a API esperada; integração desligada.", t);
        }
        failed = true;
        ready = false;
    }

    private SeasonBridge() {}
}
