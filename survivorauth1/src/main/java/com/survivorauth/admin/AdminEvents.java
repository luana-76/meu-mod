package com.survivorauth.admin;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import com.mojang.brigadier.ParseResults;
import com.survivorauth.SurvivorAuth;
import com.survivorauth.server.AuthService;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class AdminEvents {
    /** Quem ainda está no /login: ao terminar, recebe de novo a lista de comandos (com o /admin). */
    private static final Set<UUID> WAITING_LOGIN = new HashSet<>();

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        AdminCommands.register(event.getDispatcher(), event.getBuildContext());
    }

    // ------------------------------------------------------------------ modo deus

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && AdminState.GOD.contains(p.getUUID())) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------ congelar

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;

        Vec3 frozen = AdminState.FROZEN.get(p.getUUID());
        if (frozen != null && p.position().distanceToSqr(frozen) > 0.01) {
            p.connection.teleport(frozen.x, frozen.y, frozen.z, p.getYRot(), p.getXRot());
        }

        if (p.tickCount % 20 == 0) {
            if (AuthService.isPending(p)) {
                WAITING_LOGIN.add(p.getUUID());
            } else if (WAITING_LOGIN.remove(p.getUUID())) {
                p.server.getCommands().sendCommands(p);
            }
        }
    }

    private static boolean frozen(Object entity) {
        return entity instanceof ServerPlayer p && AdminState.FROZEN.containsKey(p.getUUID());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (frozen(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (frozen(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (frozen(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (frozen(event.getEntity())) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ sair do servidor

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        dropPowers(p); // não salva o admin no modo espectador nem invisível
        WAITING_LOGIN.remove(p.getUUID());
        // FROZEN fica: sair e voltar não solta o congelado.
    }

    /** Desliga deus, invisível e câmera livre (ao sair do servidor ou da equipe). */
    static void dropPowers(ServerPlayer p) {
        AdminState.stopSpectating(p);
        if (AdminState.INVISIBLE.remove(p.getUUID())) p.removeEffect(MobEffects.INVISIBILITY);
        AdminState.GOD.remove(p.getUUID());
    }

    // ------------------------------------------------------------------ registro

    /** Grava todo comando de admin que vai rodar: /admin, /sauth, /vip dar e /vip remover. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCommand(CommandEvent event) {
        if (event.isCanceled()) return;
        ParseResults<CommandSourceStack> parse = event.getParseResults();
        if (!parse.getExceptions().isEmpty() || parse.getContext().getCommand() == null) return;

        String input = parse.getReader().getString().trim();
        if (input.startsWith("/")) input = input.substring(1);
        String[] parts = input.split("\\s+");
        String root = parts[0].toLowerCase(Locale.ROOT);
        String sub = parts.length > 1 ? parts[1].toLowerCase(Locale.ROOT) : "";

        boolean logged = switch (root) {
            case "admin" -> !sub.isEmpty() && !sub.equals("eu") && !sub.equals("quem") && !sub.equals("logs");
            case "sauth" -> true;
            case "vip" -> sub.equals("dar") || sub.equals("remover");
            case "carro" -> sub.equals("spawnar") || sub.equals("contagem");
            default -> false;
        };
        if (!logged) return;

        CommandSourceStack src = parse.getContext().getSource();
        AdminLog.log(src.getServer(), src.getTextName(), "/" + input);
    }

    private AdminEvents() {}
}
