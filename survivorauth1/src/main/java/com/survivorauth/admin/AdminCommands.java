package com.survivorauth.admin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanList;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * /admin: as ferramentas do VPP Admin Tools em forma de comando. Cada ferramenta só aparece
 * (e só funciona) para quem tem a permissão dela. /admin permissoes é só para superadmin.
 */
public final class AdminCommands {

    private static final SimpleCommandExceptionType PROTECTED =
            new SimpleCommandExceptionType(Component.literal("Só um superadmin pode fazer isso com outro superadmin."));
    private static final SimpleCommandExceptionType NOT_SELF =
            new SimpleCommandExceptionType(Component.literal("Escolha outro jogador."));

    private static final SuggestionProvider<CommandSourceStack> GROUPS = (c, b) ->
            SharedSuggestionProvider.suggest(AdminData.get(c.getSource().getServer()).groupNames(), b);

    private static final SuggestionProvider<CommandSourceStack> PERMS = (c, b) -> {
        List<String> ids = new ArrayList<>();
        ids.add("todas");
        for (AdminPerm p : AdminPerm.values()) ids.add(p.id);
        return SharedSuggestionProvider.suggest(ids, b);
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext build) {
        dispatcher.register(Commands.literal("admin")
                .requires(AdminAccess::any)
                .executes(ctx -> help(ctx.getSource()))
                .then(Commands.literal("eu").executes(ctx -> me(ctx.getSource())))
                .then(Commands.literal("quem").executes(ctx -> who(ctx.getSource())))

                // ---------------------------------------------------------- jogadores
                .then(tool(AdminPerm.CURAR, "curar")
                        .executes(ctx -> heal(ctx.getSource(), List.of(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("jogadores", EntityArgument.players())
                                .executes(ctx -> heal(ctx.getSource(), EntityArgument.getPlayers(ctx, "jogadores")))))
                .then(tool(AdminPerm.MATAR, "matar")
                        .then(Commands.argument("jogadores", EntityArgument.players())
                                .executes(ctx -> kill(ctx.getSource(), EntityArgument.getPlayers(ctx, "jogadores")))))
                .then(tool(AdminPerm.CONGELAR, "congelar")
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .executes(ctx -> freeze(ctx.getSource(), EntityArgument.getPlayer(ctx, "jogador")))))
                .then(tool(AdminPerm.INVENTARIO, "inventario")
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .executes(ctx -> inventory(ctx.getSource(), EntityArgument.getPlayer(ctx, "jogador")))))
                .then(tool(AdminPerm.EXPULSAR, "expulsar")
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .executes(ctx -> kick(ctx.getSource(), EntityArgument.getPlayer(ctx, "jogador"), null))
                                .then(Commands.argument("motivo", StringArgumentType.greedyString())
                                        .executes(ctx -> kick(ctx.getSource(), EntityArgument.getPlayer(ctx, "jogador"),
                                                StringArgumentType.getString(ctx, "motivo"))))))
                .then(tool(AdminPerm.BANIR, "banir")
                        .then(Commands.argument("jogador", GameProfileArgument.gameProfile())
                                .executes(ctx -> ban(ctx, 0, null))
                                .then(Commands.argument("horas", IntegerArgumentType.integer(0, 87_600))
                                        .executes(ctx -> ban(ctx, IntegerArgumentType.getInteger(ctx, "horas"), null))
                                        .then(Commands.argument("motivo", StringArgumentType.greedyString())
                                                .executes(ctx -> ban(ctx, IntegerArgumentType.getInteger(ctx, "horas"),
                                                        StringArgumentType.getString(ctx, "motivo")))))))
                .then(tool(AdminPerm.BANIR, "desbanir")
                        .then(Commands.argument("jogador", GameProfileArgument.gameProfile())
                                .executes(AdminCommands::unban)))

                // ---------------------------------------------------------- teleporte
                .then(tool(AdminPerm.IR, "ir")
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .executes(ctx -> goTo(ctx.getSource(), EntityArgument.getPlayer(ctx, "jogador")))))
                .then(tool(AdminPerm.IR, "tp")
                        .then(Commands.argument("pos", Vec3Argument.vec3())
                                .executes(ctx -> goTo(ctx.getSource(), Vec3Argument.getVec3(ctx, "pos")))))
                .then(tool(AdminPerm.TRAZER, "trazer")
                        .then(Commands.argument("jogadores", EntityArgument.players())
                                .executes(ctx -> bring(ctx.getSource(), EntityArgument.getPlayers(ctx, "jogadores")))))

                // ---------------------------------------------------------- o próprio admin
                .then(tool(AdminPerm.DEUS, "deus").executes(ctx -> god(ctx.getSource())))
                .then(tool(AdminPerm.INVISIVEL, "invisivel").executes(ctx -> invisible(ctx.getSource())))
                .then(tool(AdminPerm.ESPECTAR, "espectar")
                        .executes(ctx -> spectate(ctx.getSource(), null))
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .executes(ctx -> spectate(ctx.getSource(), EntityArgument.getPlayer(ctx, "jogador")))))

                // ---------------------------------------------------------- itens e servidor
                .then(tool(AdminPerm.DAR_ITEM, "dar")
                        .then(Commands.argument("item", ItemArgument.item(build))
                                .executes(ctx -> give(ctx, 1, null))
                                .then(Commands.argument("quantidade", IntegerArgumentType.integer(1, 999))
                                        .executes(ctx -> give(ctx, IntegerArgumentType.getInteger(ctx, "quantidade"), null))
                                        .then(Commands.argument("jogadores", EntityArgument.players())
                                                .executes(ctx -> give(ctx, IntegerArgumentType.getInteger(ctx, "quantidade"),
                                                        EntityArgument.getPlayers(ctx, "jogadores")))))))
                .then(tool(AdminPerm.CLIMA, "clima")
                        .then(Commands.literal("sol").executes(ctx -> weather(ctx.getSource(), "sol")))
                        .then(Commands.literal("chuva").executes(ctx -> weather(ctx.getSource(), "chuva")))
                        .then(Commands.literal("tempestade").executes(ctx -> weather(ctx.getSource(), "tempestade"))))
                .then(tool(AdminPerm.CLIMA, "hora")
                        .then(Commands.literal("dia").executes(ctx -> time(ctx.getSource(), 1_000)))
                        .then(Commands.literal("meiodia").executes(ctx -> time(ctx.getSource(), 6_000)))
                        .then(Commands.literal("noite").executes(ctx -> time(ctx.getSource(), 13_000)))
                        .then(Commands.literal("meianoite").executes(ctx -> time(ctx.getSource(), 18_000))))
                .then(tool(AdminPerm.ANUNCIAR, "anunciar")
                        .then(Commands.argument("mensagem", StringArgumentType.greedyString())
                                .executes(ctx -> announce(ctx.getSource(), StringArgumentType.getString(ctx, "mensagem")))))
                .then(tool(AdminPerm.LOGS, "logs")
                        .executes(ctx -> logs(ctx.getSource(), 15))
                        .then(Commands.argument("linhas", IntegerArgumentType.integer(1, 200))
                                .executes(ctx -> logs(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "linhas")))))

                // ---------------------------------------------------------- editor de permissões
                .then(Commands.literal("permissoes")
                        .requires(AdminAccess::isSuper)
                        .then(Commands.literal("lista").executes(ctx -> listPerms(ctx.getSource())))
                        .then(Commands.literal("grupos").executes(ctx -> listGroups(ctx.getSource())))
                        .then(Commands.literal("grupo")
                                .then(Commands.argument("grupo", StringArgumentType.word()).suggests(GROUPS)
                                        .executes(ctx -> showGroup(ctx.getSource(), StringArgumentType.getString(ctx, "grupo")))))
                        .then(Commands.literal("criar")
                                .then(Commands.argument("grupo", StringArgumentType.word())
                                        .executes(ctx -> createGroup(ctx.getSource(), StringArgumentType.getString(ctx, "grupo")))))
                        .then(Commands.literal("apagar")
                                .then(Commands.argument("grupo", StringArgumentType.word()).suggests(GROUPS)
                                        .executes(ctx -> deleteGroup(ctx.getSource(), StringArgumentType.getString(ctx, "grupo")))))
                        .then(Commands.literal("permitir")
                                .then(Commands.argument("grupo", StringArgumentType.word()).suggests(GROUPS)
                                        .then(Commands.argument("permissao", StringArgumentType.word()).suggests(PERMS)
                                                .executes(ctx -> setPerm(ctx, true)))))
                        .then(Commands.literal("negar")
                                .then(Commands.argument("grupo", StringArgumentType.word()).suggests(GROUPS)
                                        .then(Commands.argument("permissao", StringArgumentType.word()).suggests(PERMS)
                                                .executes(ctx -> setPerm(ctx, false)))))
                        .then(Commands.literal("membros").executes(ctx -> listMembers(ctx.getSource())))
                        .then(Commands.literal("membro")
                                .then(Commands.argument("jogador", GameProfileArgument.gameProfile())
                                        .then(Commands.argument("grupo", StringArgumentType.word()).suggests(GROUPS)
                                                .executes(AdminCommands::addMember))))
                        .then(Commands.literal("remover")
                                .then(Commands.argument("jogador", GameProfileArgument.gameProfile())
                                        .executes(AdminCommands::removeMember)))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> tool(AdminPerm perm, String name) {
        return Commands.literal(name).requires(src -> AdminAccess.can(src, perm));
    }

    // ================================================================== informações

    private static int help(CommandSourceStack src) {
        src.sendSystemMessage(title("Painel de admin"));
        src.sendSystemMessage(text("Digite /admin e aperte TAB para ver as ferramentas que você tem."));
        src.sendSystemMessage(text("/admin eu: seu grupo e permissões. /admin quem: jogadores online."));
        if (AdminAccess.isSuper(src)) {
            src.sendSystemMessage(text("/admin permissoes: criar grupos, liberar ferramentas e colocar membros."));
        }
        return 1;
    }

    private static int me(CommandSourceStack src) {
        if (!(src.getEntity() instanceof ServerPlayer p)) {
            src.sendSystemMessage(text("Console: acesso total."));
            return 1;
        }
        if (AdminAccess.isSuperAdmin(p)) {
            src.sendSystemMessage(title("Você é superadmin: todas as ferramentas e o editor de permissões."));
            return 1;
        }
        AdminData data = AdminData.get(src.getServer());
        AdminData.Member m = data.memberOf(p.getUUID());
        Set<AdminPerm> perms = m == null ? null : data.permsOf(m.group());
        if (perms == null) {
            src.sendSystemMessage(text("Você não está em nenhum grupo de admin."));
            return 0;
        }
        src.sendSystemMessage(title("Grupo: " + m.group()));
        for (AdminPerm perm : perms) src.sendSystemMessage(text(" • " + perm.id + ": " + perm.description));
        return 1;
    }

    private static int who(CommandSourceStack src) {
        MinecraftServer server = src.getServer();
        AdminData data = AdminData.get(server);
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        src.sendSystemMessage(title("Online: " + players.size()));
        for (ServerPlayer p : players) {
            UUID id = p.getUUID();
            String role = AdminAccess.isSuperAdmin(p) ? "superadmin"
                    : data.memberOf(id) != null ? data.memberOf(id).group() : "jogador";
            List<String> flags = new ArrayList<>();
            if (AdminState.GOD.contains(id)) flags.add("deus");
            if (AdminState.INVISIBLE.contains(id)) flags.add("invisível");
            if (AdminState.SPECTATING.containsKey(id)) flags.add("espectando");
            if (AdminState.FROZEN.containsKey(id)) flags.add("congelado");
            src.sendSystemMessage(Component.literal(" " + p.getGameProfile().getName()).withStyle(ChatFormatting.WHITE)
                    .append(Component.literal(" [" + role + "]").withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(String.format(" ♥%.0f  %s %.0f %.0f %.0f",
                            p.getHealth(), p.level().dimension().location().getPath(), p.getX(), p.getY(), p.getZ()))
                            .withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(flags.isEmpty() ? "" : "  " + String.join(", ", flags))
                            .withStyle(ChatFormatting.YELLOW)));
        }
        return players.size();
    }

    // ================================================================== jogadores

    private static int heal(CommandSourceStack src, Collection<ServerPlayer> targets) {
        for (ServerPlayer t : targets) {
            t.setHealth(t.getMaxHealth());
            t.getFoodData().setFoodLevel(20);
            t.getFoodData().setSaturation(20f);
            t.setAirSupply(t.getMaxAirSupply());
            t.clearFire();
            t.removeAllEffects(); // inclui os ícones de sangramento, perna, infecção e intoxicação
            runAs(t, "function zs:reset"); // zera sede, frio, calor, sangramento, perna, infecção...
            runAs(t, "function zs:hud");
            AdminState.reapply(t);
            if (t != src.getEntity()) t.sendSystemMessage(ok("Um admin curou você."));
        }
        src.sendSuccess(() -> ok("Curado: " + names(targets)), false);
        return targets.size();
    }

    private static int kill(CommandSourceStack src, Collection<ServerPlayer> targets) throws CommandSyntaxException {
        for (ServerPlayer t : targets) guard(src, t);
        for (ServerPlayer t : targets) t.kill();
        src.sendSuccess(() -> ok("Morto: " + names(targets)), false);
        return targets.size();
    }

    private static int freeze(CommandSourceStack src, ServerPlayer t) throws CommandSyntaxException {
        guard(src, t);
        if (AdminState.FROZEN.remove(t.getUUID()) != null) {
            t.sendSystemMessage(ok("Você foi descongelado."));
            src.sendSuccess(() -> ok(name(t) + " descongelado."), false);
        } else {
            AdminState.FROZEN.put(t.getUUID(), t.position());
            t.sendSystemMessage(bad("Um admin congelou você. Aguarde."));
            src.sendSuccess(() -> ok(name(t) + " congelado. Use o mesmo comando para soltar."), false);
        }
        return 1;
    }

    private static int inventory(CommandSourceStack src, ServerPlayer t) throws CommandSyntaxException {
        ServerPlayer viewer = src.getPlayerOrException();
        if (viewer == t) throw NOT_SELF.create();
        guard(src, t);
        viewer.openMenu(new SimpleMenuProvider(
                (id, playerInv, player) -> new ChestMenu(MenuType.GENERIC_9x4, id, playerInv, new TargetInventory(t), 4),
                Component.literal("Inventário de " + name(t))));
        return 1;
    }

    private static int kick(CommandSourceStack src, ServerPlayer t, String reason) throws CommandSyntaxException {
        guard(src, t);
        t.connection.disconnect(Component.literal(reason == null ? "Você foi expulso por um admin." : "Expulso: " + reason));
        src.sendSuccess(() -> ok(name(t) + " expulso."), false);
        return 1;
    }

    private static int ban(CommandContext<CommandSourceStack> ctx, int hours, String reason) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        MinecraftServer server = src.getServer();
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(ctx, "jogador");
        for (GameProfile profile : profiles) {
            if (AdminAccess.isSuperAdmin(server, profile) && !AdminAccess.isSuper(src)) throw PROTECTED.create();
        }
        UserBanList bans = server.getPlayerList().getBans();
        Date expires = hours > 0 ? new Date(System.currentTimeMillis() + hours * 3_600_000L) : null;
        String why = reason == null ? "Banido por um admin" : reason;
        for (GameProfile profile : profiles) {
            bans.add(new UserBanListEntry(profile, null, src.getTextName(), expires, why));
            ServerPlayer online = server.getPlayerList().getPlayer(profile.getId());
            if (online != null) {
                online.connection.disconnect(Component.literal("Banido" + (hours > 0 ? " por " + hours + "h" : "") + ": " + why));
            }
            src.sendSuccess(() -> ok(profile.getName() + " banido" + (hours > 0 ? " por " + hours + "h." : " permanentemente.")), false);
        }
        return profiles.size();
    }

    private static int unban(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        UserBanList bans = src.getServer().getPlayerList().getBans();
        int count = 0;
        for (GameProfile profile : GameProfileArgument.getGameProfiles(ctx, "jogador")) {
            if (bans.isBanned(profile)) {
                bans.remove(profile);
                count++;
                src.sendSuccess(() -> ok(profile.getName() + " desbanido."), false);
            } else {
                src.sendFailure(Component.literal(profile.getName() + " não está banido."));
            }
        }
        return count;
    }

    // ================================================================== teleporte

    private static int goTo(CommandSourceStack src, ServerPlayer t) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        if (p == t) throw NOT_SELF.create();
        p.teleportTo(t.serverLevel(), t.getX(), t.getY(), t.getZ(), p.getYRot(), p.getXRot());
        src.sendSuccess(() -> ok("Você foi até " + name(t) + "."), false);
        return 1;
    }

    private static int goTo(CommandSourceStack src, Vec3 pos) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        p.teleportTo(src.getLevel(), pos.x, pos.y, pos.z, p.getYRot(), p.getXRot());
        src.sendSuccess(() -> ok(String.format("Teleportado para %.0f %.0f %.0f.", pos.x, pos.y, pos.z)), false);
        return 1;
    }

    private static int bring(CommandSourceStack src, Collection<ServerPlayer> targets) throws CommandSyntaxException {
        for (ServerPlayer t : targets) guard(src, t);
        Vec3 pos = src.getPosition();
        ServerLevel level = src.getLevel();
        for (ServerPlayer t : targets) {
            if (t == src.getEntity()) continue;
            AdminState.FROZEN.computeIfPresent(t.getUUID(), (id, old) -> pos); // congelado continua preso, no lugar novo
            t.teleportTo(level, pos.x, pos.y, pos.z, t.getYRot(), t.getXRot());
            t.sendSystemMessage(text("Um admin trouxe você até ele."));
        }
        src.sendSuccess(() -> ok("Trazido: " + names(targets)), false);
        return targets.size();
    }

    // ================================================================== o próprio admin

    private static int god(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        boolean on = AdminState.GOD.add(p.getUUID());
        if (!on) AdminState.GOD.remove(p.getUUID());
        src.sendSuccess(() -> ok("Modo deus " + (on ? "ligado." : "desligado.")), false);
        return 1;
    }

    private static int invisible(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        boolean on = AdminState.INVISIBLE.add(p.getUUID());
        if (on) {
            AdminState.makeInvisible(p);
        } else {
            AdminState.INVISIBLE.remove(p.getUUID());
            p.removeEffect(MobEffects.INVISIBILITY);
        }
        src.sendSuccess(() -> ok(on ? "Invisível. Armadura e item na mão continuam aparecendo: tire para sumir de vez."
                : "Visível de novo."), false);
        return 1;
    }

    /** Sem jogador: liga/desliga a câmera livre. Com jogador: observa pela visão dele. */
    private static int spectate(CommandSourceStack src, ServerPlayer target) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        if (target == null) {
            if (AdminState.stopSpectating(p)) {
                src.sendSuccess(() -> ok("Câmera livre desligada. Você voltou para onde estava."), false);
            } else {
                AdminState.startSpectating(p);
                src.sendSuccess(() -> ok("Câmera livre ligada. Use /admin espectar de novo para voltar."), false);
            }
            return 1;
        }
        if (target == p) throw NOT_SELF.create();
        AdminState.startSpectating(p);
        p.teleportTo(target.serverLevel(), target.getX(), target.getY(), target.getZ(), target.getYRot(), target.getXRot());
        p.setCamera(target);
        src.sendSuccess(() -> ok("Observando " + name(target) + ". Shift sai da visão; /admin espectar volta ao normal."), false);
        return 1;
    }

    // ================================================================== itens e servidor

    private static int give(CommandContext<CommandSourceStack> ctx, int count, Collection<ServerPlayer> targets)
            throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        if (targets == null) targets = List.of(src.getPlayerOrException());
        ItemInput input = ItemArgument.getItem(ctx, "item");
        for (ServerPlayer t : targets) {
            ItemStack stack = input.createItemStack(count, false);
            t.getInventory().add(stack);
            if (!stack.isEmpty()) t.drop(stack, false); // inventário cheio: cai no chão
        }
        String what = count + "x " + input.getItem().getDescription().getString();
        Collection<ServerPlayer> finalTargets = targets;
        src.sendSuccess(() -> ok(what + " para " + names(finalTargets)), false);
        return targets.size();
    }

    private static int weather(CommandSourceStack src, String kind) {
        ServerLevel level = src.getServer().overworld();
        switch (kind) {
            case "sol" -> level.setWeatherParameters(12_000, 0, false, false);
            case "chuva" -> level.setWeatherParameters(0, 12_000, true, false);
            default -> level.setWeatherParameters(0, 12_000, true, true);
        }
        src.sendSuccess(() -> ok("Clima: " + kind + "."), false);
        return 1;
    }

    private static int time(CommandSourceStack src, long dayTime) {
        for (ServerLevel level : src.getServer().getAllLevels()) level.setDayTime(dayTime);
        src.sendSuccess(() -> ok("Hora mudada."), false);
        return 1;
    }

    private static int announce(CommandSourceStack src, String message) {
        src.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("[Anúncio] ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                        .append(Component.literal(message).withStyle(ChatFormatting.WHITE)), false);
        return 1;
    }

    private static int logs(CommandSourceStack src, int lines) {
        List<String> recent = AdminLog.recent(lines);
        if (recent.isEmpty()) {
            src.sendSystemMessage(text("Nenhuma ação registrada desde que o servidor ligou."));
            return 0;
        }
        src.sendSystemMessage(title("Últimas ações (arquivo completo: logs/survivorauth-admin.log)"));
        for (String line : recent) src.sendSystemMessage(text(line));
        return recent.size();
    }

    // ================================================================== editor de permissões

    private static int listPerms(CommandSourceStack src) {
        src.sendSystemMessage(title("Permissões (use 'todas' para liberar ou tirar tudo)"));
        for (AdminPerm p : AdminPerm.values()) src.sendSystemMessage(text(" • " + p.id + ": " + p.description));
        return AdminPerm.values().length;
    }

    private static int listGroups(CommandSourceStack src) {
        AdminData data = AdminData.get(src.getServer());
        if (data.groupNames().isEmpty()) {
            src.sendSystemMessage(text("Nenhum grupo. Crie com /admin permissoes criar <nome>."));
            return 0;
        }
        src.sendSystemMessage(title("Grupos"));
        for (String g : data.groupNames()) {
            long members = data.members().values().stream().filter(m -> m.group().equals(g)).count();
            src.sendSystemMessage(text(" • " + g + ": " + data.permsOf(g).size() + " permissões, " + members + " membros"));
        }
        return data.groupNames().size();
    }

    private static int showGroup(CommandSourceStack src, String group) {
        AdminData data = AdminData.get(src.getServer());
        Set<AdminPerm> perms = data.permsOf(group.toLowerCase());
        if (perms == null) {
            src.sendFailure(Component.literal("Grupo não existe: " + group));
            return 0;
        }
        src.sendSystemMessage(title("Grupo " + group.toLowerCase()));
        for (AdminPerm p : AdminPerm.values()) {
            boolean has = perms.contains(p);
            src.sendSystemMessage(Component.literal(has ? " ✔ " : " ✘ ").withStyle(has ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY)
                    .append(Component.literal(p.id).withStyle(has ? ChatFormatting.WHITE : ChatFormatting.GRAY)));
        }
        String members = data.members().values().stream().filter(m -> m.group().equals(group.toLowerCase()))
                .map(AdminData.Member::name).collect(Collectors.joining(", "));
        src.sendSystemMessage(text("Membros: " + (members.isEmpty() ? "nenhum" : members)));
        return 1;
    }

    private static int createGroup(CommandSourceStack src, String raw) {
        String group = raw.toLowerCase();
        if (!AdminData.validName(group)) {
            src.sendFailure(Component.literal("Nome inválido: use letras minúsculas, números, - ou _ (até 24)."));
            return 0;
        }
        if (!AdminData.get(src.getServer()).createGroup(group)) {
            src.sendFailure(Component.literal("Esse grupo já existe."));
            return 0;
        }
        src.sendSuccess(() -> ok("Grupo " + group + " criado, sem permissões. Libere com /admin permissoes permitir " + group + " <permissao>."), false);
        return 1;
    }

    private static int deleteGroup(CommandSourceStack src, String raw) {
        String group = raw.toLowerCase();
        int removed = AdminData.get(src.getServer()).deleteGroup(group);
        if (removed < 0) {
            src.sendFailure(Component.literal("Grupo não existe: " + group));
            return 0;
        }
        refresh(src.getServer());
        src.sendSuccess(() -> ok("Grupo " + group + " apagado (" + removed + " membros saíram)."), false);
        return 1;
    }

    private static int setPerm(CommandContext<CommandSourceStack> ctx, boolean allow) {
        CommandSourceStack src = ctx.getSource();
        String group = StringArgumentType.getString(ctx, "grupo").toLowerCase();
        String id = StringArgumentType.getString(ctx, "permissao");
        AdminPerm perm = null;
        if (!id.equalsIgnoreCase("todas")) {
            perm = AdminPerm.byId(id);
            if (perm == null) {
                src.sendFailure(Component.literal("Permissão não existe: " + id + ". Veja /admin permissoes lista."));
                return 0;
            }
        }
        if (!AdminData.get(src.getServer()).setPerm(group, perm, allow)) {
            src.sendFailure(Component.literal("Grupo não existe: " + group));
            return 0;
        }
        refresh(src.getServer());
        String what = perm == null ? "todas as permissões" : perm.id;
        src.sendSuccess(() -> ok(group + ": " + what + (allow ? " liberada(s)." : " retirada(s).")), false);
        return 1;
    }

    private static int listMembers(CommandSourceStack src) {
        Map<UUID, AdminData.Member> members = AdminData.get(src.getServer()).members();
        if (members.isEmpty()) {
            src.sendSystemMessage(text("Nenhum membro. Use /admin permissoes membro <jogador> <grupo>."));
            return 0;
        }
        src.sendSystemMessage(title("Membros"));
        members.values().stream()
                .sorted((a, b) -> a.group().equals(b.group()) ? a.name().compareToIgnoreCase(b.name()) : a.group().compareTo(b.group()))
                .forEach(m -> src.sendSystemMessage(text(" • " + m.name() + " [" + m.group() + "]")));
        return members.size();
    }

    private static int addMember(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        String group = StringArgumentType.getString(ctx, "grupo").toLowerCase();
        AdminData data = AdminData.get(src.getServer());
        if (data.permsOf(group) == null) {
            src.sendFailure(Component.literal("Grupo não existe: " + group));
            return 0;
        }
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(ctx, "jogador");
        for (GameProfile profile : profiles) {
            data.setMember(profile.getId(), profile.getName(), group);
            ServerPlayer online = src.getServer().getPlayerList().getPlayer(profile.getId());
            if (online != null) online.sendSystemMessage(ok("Você agora é " + group + ". Use /admin para ver suas ferramentas."));
            src.sendSuccess(() -> ok(profile.getName() + " agora está no grupo " + group + "."), false);
        }
        refresh(src.getServer());
        return profiles.size();
    }

    private static int removeMember(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack src = ctx.getSource();
        AdminData data = AdminData.get(src.getServer());
        int count = 0;
        for (GameProfile profile : GameProfileArgument.getGameProfiles(ctx, "jogador")) {
            if (data.removeMember(profile.getId())) {
                count++;
                ServerPlayer online = src.getServer().getPlayerList().getPlayer(profile.getId());
                if (online != null) AdminEvents.dropPowers(online);
                src.sendSuccess(() -> ok(profile.getName() + " saiu da equipe de admin."), false);
            } else {
                src.sendFailure(Component.literal(profile.getName() + " não está em nenhum grupo."));
            }
        }
        refresh(src.getServer());
        return count;
    }

    // ================================================================== utilitários

    /** Não deixa um admin comum agir contra um superadmin. */
    private static void guard(CommandSourceStack src, ServerPlayer target) throws CommandSyntaxException {
        if (target != src.getEntity() && AdminAccess.isSuperAdmin(target) && !AdminAccess.isSuper(src)) {
            throw PROTECTED.create();
        }
    }

    /** Reenvia a lista de comandos: quem ganhou ou perdeu ferramenta vê a mudança no TAB na hora. */
    private static void refresh(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) server.getCommands().sendCommands(p);
    }

    /** Roda uma função do datapack zs como o jogador, sem mostrar saída. */
    private static void runAs(ServerPlayer player, String command) {
        player.server.getCommands().performPrefixedCommand(
                player.createCommandSourceStack().withPermission(4).withSuppressedOutput(), command);
    }

    private static String name(ServerPlayer p) {
        return p.getGameProfile().getName();
    }

    private static String names(Collection<ServerPlayer> players) {
        return players.stream().map(AdminCommands::name).collect(Collectors.joining(", "));
    }

    private static MutableComponent title(String s) {
        return Component.literal(s).withStyle(ChatFormatting.GOLD);
    }

    private static MutableComponent text(String s) {
        return Component.literal(s).withStyle(ChatFormatting.GRAY);
    }

    private static MutableComponent ok(String s) {
        return Component.literal(s).withStyle(ChatFormatting.GREEN);
    }

    private static MutableComponent bad(String s) {
        return Component.literal(s).withStyle(ChatFormatting.RED);
    }

    private AdminCommands() {}
}
