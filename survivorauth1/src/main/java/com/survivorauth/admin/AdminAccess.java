package com.survivorauth.admin;

import java.util.List;

import com.mojang.authlib.GameProfile;
import com.survivorauth.config.ServerConfig;
import com.survivorauth.server.AuthService;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Quem pode o quê.
 * Superadmin (tudo, inclusive editar grupos): nome/UUID em admin.superAdmins no config, ou OP nível 4.
 * Os demais: as permissões do grupo em que estão.
 * Jogador que ainda não fez /login não tem permissão nenhuma, mesmo que o nome esteja na lista.
 * Console tem tudo; bloco de comando e função só o que o nível 2 permite.
 */
public final class AdminAccess {

    public static boolean isSuperAdmin(MinecraftServer server, GameProfile profile) {
        if (server.getProfilePermissions(profile) >= 4) return true;
        for (String entry : superAdmins()) {
            String e = entry.trim();
            if (e.equalsIgnoreCase(profile.getName())) return true;
            if (profile.getId() != null && e.equalsIgnoreCase(profile.getId().toString())) return true;
        }
        return false;
    }

    public static boolean isSuperAdmin(ServerPlayer player) {
        return !AuthService.isPending(player) && isSuperAdmin(player.server, player.getGameProfile());
    }

    /** Pode editar grupos e membros. */
    public static boolean isSuper(CommandSourceStack src) {
        if (!(src.getEntity() instanceof ServerPlayer p)) return src.hasPermission(4);
        return isSuperAdmin(p);
    }

    /** Tem pelo menos uma ferramenta: libera o /admin. */
    public static boolean any(CommandSourceStack src) {
        if (!(src.getEntity() instanceof ServerPlayer p)) return src.hasPermission(2);
        if (AuthService.isPending(p)) return false;
        return isSuperAdmin(p) || AdminData.get(p.server).hasAny(p.getUUID());
    }

    public static boolean can(CommandSourceStack src, AdminPerm perm) {
        if (!(src.getEntity() instanceof ServerPlayer p)) return src.hasPermission(2);
        return can(p, perm);
    }

    public static boolean can(ServerPlayer player, AdminPerm perm) {
        if (AuthService.isPending(player)) return false;
        return isSuperAdmin(player) || AdminData.get(player.server).has(player.getUUID(), perm);
    }

    private static List<? extends String> superAdmins() {
        try {
            return ServerConfig.SUPER_ADMINS.get();
        } catch (IllegalStateException notLoadedYet) {
            return List.of();
        }
    }

    private AdminAccess() {}
}
