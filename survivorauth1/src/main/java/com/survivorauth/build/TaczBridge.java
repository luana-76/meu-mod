package com.survivorauth.build;

import java.util.function.Consumer;

import com.mojang.logging.LogUtils;
import com.survivorauth.config.BuildConfig;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Tiros do TaCZ nas peças. O mod não depende do TaCZ na compilação, então esta ponte escuta o evento de impacto
 * de projétil dele por reflexão (com.tacz.guns.api.event.common.AmmoHitBlockEvent) e lê só o nível e o bloco atingido.
 * Se o TaCZ não estiver instalado, ou a versão dele não tiver esse evento, nada acontece (e o log avisa).
 */
public final class TaczBridge {
    private static final String EVENT_CLASS = "com.tacz.guns.api.event.common.AmmoHitBlockEvent";

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void init() {
        if (!ModList.get().isLoaded("tacz")) return;
        try {
            Class<?> eventClass = Class.forName(EVENT_CLASS);
            Consumer<Object> handler = TaczBridge::onHit;
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.NORMAL, false, (Class) eventClass, (Consumer) handler);
            LogUtils.getLogger().info("[survivorauth] Tiros do TaCZ agora danificam as peças de construção.");
        } catch (Throwable t) {
            LogUtils.getLogger().warn("[survivorauth] TaCZ encontrado, mas o evento {} não está disponível; tiros não danificam peças.", EVENT_CLASS);
        }
    }

    private static void onHit(Object event) {
        try {
            Object level = event.getClass().getMethod("getLevel").invoke(event);
            Object hit = event.getClass().getMethod("getHitResult").invoke(event);
            if (level instanceof ServerLevel serverLevel && hit instanceof BlockHitResult blockHit) {
                BuildDamage.damage(serverLevel, blockHit.getBlockPos(), BuildConfig.BULLET_DAMAGE.get());
            }
        } catch (Throwable ignored) {
            // versão do evento diferente da esperada: ignora este tiro
        }
    }

    private TaczBridge() {}
}
