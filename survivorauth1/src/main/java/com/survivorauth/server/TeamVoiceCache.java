package com.survivorauth.server;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.survivorauth.net.Team;

/**
 * Quem está em qual time, para a thread de voz consultar sem mexer no jogo.
 * Atualizado pelo TeamNametags (entrar, escolher time, sair). Sem time = ninguém ouve o jogador.
 */
public final class TeamVoiceCache {
    private static final Map<UUID, Team> TEAMS = new ConcurrentHashMap<>();

    public static void set(UUID player, Team team) {
        if (team == null) TEAMS.remove(player);
        else TEAMS.put(player, team);
    }

    public static void remove(UUID player) {
        TEAMS.remove(player);
    }

    public static Team get(UUID player) {
        return TEAMS.get(player);
    }

    public static Map<UUID, Team> all() {
        return TEAMS;
    }

    private TeamVoiceCache() {}
}
