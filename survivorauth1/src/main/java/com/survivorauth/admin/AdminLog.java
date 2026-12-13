package com.survivorauth.admin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Registro de tudo que os admins fazem (como os Admin Logs do VPP):
 * arquivo logs/survivorauth-admin.log, as últimas 200 linhas em memória para o /admin logs,
 * e um aviso no chat para quem tem a permissão servidor.logs.
 */
public final class AdminLog {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Path FILE = Path.of("logs", "survivorauth-admin.log");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int KEEP = 200;
    private static final Deque<String> RECENT = new ArrayDeque<>();

    public static void log(MinecraftServer server, String who, String action) {
        String line = LocalDateTime.now().format(TIME) + " " + who + ": " + action;
        LOGGER.info("[Admin] {}: {}", who, action);

        synchronized (RECENT) {
            RECENT.addLast(line);
            while (RECENT.size() > KEEP) RECENT.removeFirst();
        }
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            LOGGER.warn("[Admin] Não deu para gravar {}", FILE, e);
        }

        Component notice = Component.literal("[Admin] " + who + ": " + action)
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!p.getGameProfile().getName().equals(who) && AdminAccess.can(p, AdminPerm.LOGS)) {
                p.sendSystemMessage(notice);
            }
        }
    }

    /** As últimas n linhas, da mais antiga para a mais nova. */
    public static List<String> recent(int n) {
        synchronized (RECENT) {
            List<String> all = new ArrayList<>(RECENT);
            return all.subList(Math.max(0, all.size() - n), all.size());
        }
    }

    private AdminLog() {}
}
