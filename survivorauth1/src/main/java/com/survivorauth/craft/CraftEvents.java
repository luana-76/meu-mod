package com.survivorauth.craft;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.craft.CraftRecipes.CraftRecipe;
import com.survivorauth.garden.QuantityItem;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Craft estilo DayZ, sem mesa:
 *  - um item em cada mão (F troca de mão) e SHIFT + botão direito: começa a criar;
 *  - continue agachado e parado até a barra encher (andar, soltar o SHIFT, trocar item ou tomar dano cancela);
 *  - coleta: SHIFT + botão direito de mãos vazias em folhas (graveto) ou pedra/cascalho (pedra);
 *    com lâmina num tronco (graveto longo).
 *
 * O progresso e os avisos aparecem numa barra no topo da tela: a barra de ação já é do HUD do datapack zs,
 * que a redesenha a cada segundo.
 *
 * Prioridade LOW: quem ainda não fez login tem o clique cancelado antes (ServerEvents) e não chega aqui.
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class CraftEvents {
    private static final int GATHER_SECONDS = 3;
    /** Quanto o jogador pode se mexer (blocos) sem cancelar. */
    private static final double MAX_MOVE = 0.35;

    /** Ação em andamento. recipe == null: coleta, e "gathered" é o que se ganha. */
    private static final class Action {
        CraftRecipe recipe;
        ItemStack gathered = ItemStack.EMPTY;
        ItemStack main;
        ItemStack off;
        Vec3 start;
        int total;
        int ticks;
    }

    private static final Map<UUID, Action> ACTIONS = new HashMap<>();
    /** Última receita avisada na tela, para não repetir o aviso. */
    private static final Map<UUID, String> HINTS = new HashMap<>();

    /** Barra no topo da tela e quantos ticks ela ainda fica. */
    private static final class Bar {
        final ServerBossEvent event = new ServerBossEvent(Component.empty(),
                BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
        int ticksLeft;
        /** true: é a dica da receita (some quando os itens saem das mãos). */
        boolean hint;
    }

    private static final Map<UUID, Bar> BARS = new HashMap<>();

    // ------------------------------------------------------------------ começar

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) return;
        if (!tryCraft(player)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) return;
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!tryCraft(player) && !tryGather(player, state)) return;
        event.setCanceled(true); // não coloca o bloco (lã), não descasca o tronco etc.
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** true se as mãos formam uma receita (o clique passa a ser nosso). */
    private static boolean tryCraft(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        CraftRecipe recipe = CraftRecipes.find(main, off);
        if (recipe == null) return false;
        if (!(player instanceof ServerPlayer) || ACTIONS.containsKey(player.getUUID())) return true;

        if (!recipe.ready(main, off)) {
            show((ServerPlayer) player, missing(recipe), 0, 60);
            return true;
        }
        Action action = newAction(player, recipe.seconds());
        action.recipe = recipe;
        ACTIONS.put(player.getUUID(), action);
        return true;
    }

    private static boolean tryGather(Player player, BlockState state) {
        ItemStack main = player.getMainHandItem();
        if (!player.getOffhandItem().isEmpty()) return false;

        ItemStack gathered = ItemStack.EMPTY;
        if (main.isEmpty() && state.is(BlockTags.LEAVES)) {
            gathered = new ItemStack(Items.STICK);
        } else if (main.isEmpty() && (state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.COBBLESTONE))) {
            gathered = new ItemStack(CraftRegistry.STONE.get());
        } else if (CraftIngredient.isBlade(main) && state.is(BlockTags.LOGS)) {
            gathered = new ItemStack(CraftRegistry.LONG_STICK.get());
        }
        if (gathered.isEmpty()) return false;
        if (!(player instanceof ServerPlayer) || ACTIONS.containsKey(player.getUUID())) return true;

        Action action = newAction(player, GATHER_SECONDS);
        action.gathered = gathered;
        ACTIONS.put(player.getUUID(), action);
        return true;
    }

    private static Action newAction(Player player, int seconds) {
        Action action = new Action();
        action.main = player.getMainHandItem().copy();
        action.off = player.getOffhandItem().copy();
        action.start = player.position();
        action.total = seconds * 20;
        return action;
    }

    // ------------------------------------------------------------------ andamento

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        fadeBar(player.getUUID());
        Action action = ACTIONS.get(player.getUUID());
        if (action == null) {
            if (player.tickCount % 10 == 0) hint(player);
            return;
        }

        if (interrupted(player, action)) {
            ACTIONS.remove(player.getUUID());
            show(player, Component.translatable("survivorauth.craft.cancelled"), 0, 30);
            return;
        }

        action.ticks++;
        if (action.ticks % 20 == 1) {
            play(player, action.recipe == null ? SoundEvents.GRASS_BREAK : SoundEvents.ARMOR_EQUIP_LEATHER.value());
        }
        if (action.ticks < action.total) {
            if (action.ticks % 4 == 1) progress(player, action);
            return;
        }

        ACTIONS.remove(player.getUUID());
        ItemStack result = action.recipe == null ? action.gathered : craft(player, action.recipe);
        if (result.isEmpty()) return;
        Component name = result.getHoverName().copy();
        int count = result.getCount();
        give(player, result);
        play(player, SoundEvents.ITEM_PICKUP);
        show(player, Component.translatable("survivorauth.craft.done", count, name), 1, 40);
    }

    private static boolean interrupted(ServerPlayer player, Action action) {
        return !player.isShiftKeyDown() || !player.isAlive() || player.hurtTime > 0
                || player.position().distanceTo(action.start) > MAX_MOVE
                || !ItemStack.matches(player.getMainHandItem(), action.main)
                || !ItemStack.matches(player.getOffhandItem(), action.off);
    }

    private static void progress(ServerPlayer player, Action action) {
        int percent = action.ticks * 100 / action.total;
        Component name = action.recipe == null ? action.gathered.getHoverName() : action.recipe.displayName();
        show(player, Component.translatable("survivorauth.craft.progress", name, percent), percent / 100.0F, 20);
    }

    private static void show(ServerPlayer player, Component text, float progress, int ticks) {
        Bar bar = BARS.computeIfAbsent(player.getUUID(), id -> new Bar());
        bar.event.setName(text);
        bar.event.setProgress(progress);
        bar.event.addPlayer(player); // não repete se já estiver vendo
        bar.ticksLeft = ticks;
        bar.hint = false;
    }

    private static void fadeBar(UUID id) {
        Bar bar = BARS.get(id);
        if (bar != null && --bar.ticksLeft <= 0) removeBar(id);
    }

    private static void removeBar(UUID id) {
        Bar bar = BARS.remove(id);
        if (bar != null) bar.event.removeAllPlayers();
    }

    // ------------------------------------------------------------------ terminar

    /** Gasta os ingredientes e devolve o resultado. O desgaste do material passa para o item criado. */
    private static ItemStack craft(ServerPlayer player, CraftRecipe recipe) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        boolean direct = recipe.readyDirect(main, off);
        if (!direct && !recipe.readySwapped(main, off)) return ItemStack.EMPTY;

        CraftIngredient mainNeed = direct ? recipe.first() : recipe.second();
        CraftIngredient offNeed = direct ? recipe.second() : recipe.first();
        float wear = Math.max(wearOf(mainNeed, main), wearOf(offNeed, off));

        ItemStack result = recipe.result().get();
        if (result.isEmpty()) return ItemStack.EMPTY; // ex.: arma TaCZ sem o TaCZ instalado: não gasta nada
        consume(player, mainNeed, main, EquipmentSlot.MAINHAND);
        consume(player, offNeed, off, EquipmentSlot.OFFHAND);

        if (result.isDamageableItem() && wear > 0) {
            result.setDamageValue(Math.min(result.getMaxDamage() - 1, (int) (result.getMaxDamage() * wear)));
        }
        return result;
    }

    private static float wearOf(CraftIngredient need, ItemStack stack) {
        if (need.count() == 0 || !stack.isDamageableItem()) return 0;
        return (float) stack.getDamageValue() / stack.getMaxDamage();
    }

    private static void consume(ServerPlayer player, CraftIngredient need, ItemStack stack, EquipmentSlot slot) {
        if (need.waterMl() > 0) {
            if (stack.getItem() instanceof QuantityItem container) {
                container.set(stack, container.get(stack) - need.waterMl());
            }
        } else if (need.isTool()) {
            stack.hurtAndBreak(1, player, slot);
        } else {
            stack.shrink(need.count());
        }
    }

    // ------------------------------------------------------------------ avisos

    /** Como no DayZ: com os dois itens nas mãos, a tela mostra o que dá para fazer. */
    private static void hint(ServerPlayer player) {
        CraftRecipe recipe = CraftRecipes.find(player.getMainHandItem(), player.getOffhandItem());
        if (recipe == null) {
            HINTS.remove(player.getUUID());
            Bar bar = BARS.get(player.getUUID());
            if (bar != null && bar.hint) removeBar(player.getUUID()); // não apaga o "Você obteve..."
            return;
        }
        boolean ready = recipe.ready(player.getMainHandItem(), player.getOffhandItem());
        String key = recipe.id() + ready;
        if (key.equals(HINTS.put(player.getUUID(), key))) return;
        show(player, ready ? Component.translatable("survivorauth.craft.hint", recipe.displayName()) : missing(recipe),
                0, 80);
        BARS.get(player.getUUID()).hint = true;
    }

    private static Component missing(CraftRecipe recipe) {
        return Component.translatable("survivorauth.craft.missing." + recipe.id(), recipe.displayName());
    }

    // ------------------------------------------------------------------ ajudantes

    @SubscribeEvent
    public static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIONS.remove(event.getEntity().getUUID());
        HINTS.remove(event.getEntity().getUUID());
        removeBar(event.getEntity().getUUID());
    }

    private static void play(ServerPlayer player, SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 0.6F, 1.0F);
    }

    private static void give(Player player, ItemStack stack) {
        player.getInventory().add(stack);
        if (!stack.isEmpty()) player.drop(stack, false);
    }

    private CraftEvents() {}
}
