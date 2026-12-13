package com.survivorauth.vip;

import java.util.Collection;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.survivorauth.admin.AdminAccess;
import com.survivorauth.admin.AdminPerm;
import com.survivorauth.config.ServerConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Jogador: /vip (mostra o seu VIP) e /vip kit (resgata os itens).
 * Admin:   /vip dar <jogador> <nível> [dias] e /vip remover <jogador>.
 */
public final class VipCommands {
    private static final int BANDAGES = 2;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("vip")
                .executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    VipRank rank = VipData.get(p.server).rankOf(p.getUUID());
                    p.sendSystemMessage(rank == null
                            ? Component.literal("Você não tem VIP.")
                            : Component.literal("Seu VIP: " + rank.label + ". Use /vip kit.").withStyle(rank.color));
                    return 1;
                })
                .then(Commands.literal("kit").executes(ctx -> kit(ctx.getSource().getPlayerOrException())))
                .then(Commands.literal("dar")
                        .requires(src -> AdminAccess.can(src, AdminPerm.VIP))
                        .then(Commands.argument("jogador", GameProfileArgument.gameProfile())
                                .then(Commands.argument("nivel", StringArgumentType.word())
                                        .suggests((c, b) -> {
                                            for (VipRank r : VipRank.values()) b.suggest(r.id);
                                            return b.buildFuture();
                                        })
                                        .executes(ctx -> give(ctx, 0))
                                        .then(Commands.argument("dias", IntegerArgumentType.integer(1, 3650))
                                                .executes(ctx -> give(ctx, IntegerArgumentType.getInteger(ctx, "dias")))))))
                .then(Commands.literal("remover")
                        .requires(src -> AdminAccess.can(src, AdminPerm.VIP))
                        .then(Commands.argument("jogador", GameProfileArgument.gameProfile())
                                .executes(ctx -> {
                                    VipData data = VipData.get(ctx.getSource().getServer());
                                    for (GameProfile profile : GameProfileArgument.getGameProfiles(ctx, "jogador")) {
                                        data.remove(profile.getId());
                                        ctx.getSource().sendSuccess(() ->
                                                Component.literal("VIP removido de " + profile.getName() + "."), true);
                                    }
                                    return 1;
                                }))));
    }

    private static int give(CommandContext<CommandSourceStack> ctx, int days) throws CommandSyntaxException {
        VipRank rank = VipRank.byId(StringArgumentType.getString(ctx, "nivel"));
        if (rank == null) {
            ctx.getSource().sendFailure(Component.literal("Nível inválido: bronze, prata, ouro, platina ou diamante."));
            return 0;
        }
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(ctx, "jogador");
        VipData data = VipData.get(ctx.getSource().getServer());
        for (GameProfile profile : profiles) {
            data.set(profile.getId(), rank, days);
            ctx.getSource().sendSuccess(() -> Component.literal(profile.getName() + " agora é VIP " + rank.label
                    + (days > 0 ? " por " + days + " dias." : ".")), true);
        }
        return profiles.size();
    }

    private static int kit(ServerPlayer player) {
        VipData data = VipData.get(player.server);
        VipRank rank = data.rankOf(player.getUUID());
        if (rank == null) {
            player.sendSystemMessage(Component.literal("O kit é exclusivo para VIPs.").withStyle(ChatFormatting.RED));
            return 0;
        }
        long cooldown = ServerConfig.VIP_KIT_COOLDOWN_HOURS.get() * 3_600_000L;
        long shortestWait = Long.MAX_VALUE;
        int given = 0;
        for (DeferredItem<? extends Item> entry : VipItems.KIT) {
            Item item = entry.get();
            VipExclusive exclusive = (VipExclusive) item;
            if (exclusive.vipRank().compareTo(rank) > 0 || VipEvents.carries(player, item)) continue;

            String key = entry.getId().getPath();
            long wait = data.waitFor(player.getUUID(), key, cooldown);
            if (wait > 0) {
                shortestWait = Math.min(shortestWait, wait);
                continue;
            }
            ItemStack stack = new ItemStack(item);
            if (stack.getItem() instanceof VipCanteen canteen) canteen.set(stack, canteen.capacity()); // vem cheio
            VipEvents.bind(stack, player);
            player.getInventory().add(stack);
            if (!stack.isEmpty()) player.drop(stack, false);
            data.claimed(player.getUUID(), key);
            given++;
        }
        // curativos do Platina: item comum (pode ser usado e repartido), com a mesma espera
        if (rank.compareTo(VipRank.PLATINA) >= 0) {
            long wait = data.waitFor(player.getUUID(), "curativos", cooldown);
            if (wait > 0) {
                shortestWait = Math.min(shortestWait, wait);
            } else {
                for (int i = 0; i < BANDAGES; i++) {
                    ItemStack bandage = new ItemStack(Items.CARROT_ON_A_STICK); // o datapack zs dá nome e efeito
                    player.getInventory().add(bandage);
                    if (!bandage.isEmpty()) player.drop(bandage, false);
                }
                data.claimed(player.getUUID(), "curativos");
                given += BANDAGES;
            }
        }

        if (given > 0) {
            player.sendSystemMessage(Component.literal("Kit VIP entregue: " + given + " item(ns).").withStyle(rank.color));
        } else if (shortestWait != Long.MAX_VALUE) {
            long minutes = shortestWait / 60_000L + 1;
            player.sendSystemMessage(Component.literal(
                    "Já resgatado. Tente de novo em " + minutes / 60 + "h " + minutes % 60 + "min."));
        } else {
            player.sendSystemMessage(Component.literal("Você já está com todos os seus itens VIP."));
        }
        return given;
    }

    private VipCommands() {}
}
