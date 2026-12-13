package com.survivorauth.admin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Estados ligados por admin. Ficam só na memória: reiniciar o servidor desliga tudo. */
final class AdminState {
    record Origin(ResourceKey<Level> dimension, Vec3 pos, float yRot, float xRot, GameType mode) {}

    static final Set<UUID> GOD = new HashSet<>();
    static final Set<UUID> INVISIBLE = new HashSet<>();
    /** Congelado e o ponto onde fica preso. Sair e voltar não solta. */
    static final Map<UUID, Vec3> FROZEN = new HashMap<>();
    /** Admin em câmera livre e de onde ele saiu. */
    static final Map<UUID, Origin> SPECTATING = new HashMap<>();

    static void makeInvisible(ServerPlayer p) {
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, MobEffectInstance.INFINITE_DURATION, 0, false, false));
    }

    /** Depois de algo que limpa efeitos (ex.: curar), devolve a invisibilidade de quem está com ela ligada. */
    static void reapply(ServerPlayer p) {
        if (INVISIBLE.contains(p.getUUID())) makeInvisible(p);
    }

    static void startSpectating(ServerPlayer p) {
        if (SPECTATING.containsKey(p.getUUID())) return;
        SPECTATING.put(p.getUUID(), new Origin(p.level().dimension(), p.position(), p.getYRot(), p.getXRot(),
                p.gameMode.getGameModeForPlayer()));
        p.setGameMode(GameType.SPECTATOR);
    }

    /** Volta para onde estava e no modo de jogo de antes. false se não estava espectando. */
    static boolean stopSpectating(ServerPlayer p) {
        Origin o = SPECTATING.remove(p.getUUID());
        if (o == null) return false;
        p.setCamera(p);
        ServerLevel level = p.server.getLevel(o.dimension());
        if (level == null) level = p.server.overworld();
        p.teleportTo(level, o.pos().x, o.pos().y, o.pos().z, o.yRot(), o.xRot());
        p.setGameMode(o.mode());
        return true;
    }

    private AdminState() {}
}
