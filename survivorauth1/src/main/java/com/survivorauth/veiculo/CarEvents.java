package com.survivorauth.veiculo;

import java.util.Comparator;
import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.survivorauth.SurvivorAuth;
import com.survivorauth.admin.AdminAccess;
import com.survivorauth.admin.AdminPerm;

import de.maxhenkel.car.entity.car.base.EntityGenericCar;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Camada estilo DayZ por cima dos carros do Ultimate Car Mod:
 * vela (sem ela o motor não pega), bateria removível, radiador com água (sem refrigeração o motor
 * superaquece e se destrói), tanque que vaza, e batidas que machucam quem está dentro e estragam as peças.
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class CarEvents {
    private static final float OVERHEAT_START = 110F;
    private static final SuggestionProvider<CommandSourceStack> PARTS = (c, b) ->
            SharedSuggestionProvider.suggest(List.of("vela", "bateria", "radiador"), b);

    // ================================================================== mecânica por tick

    @SubscribeEvent
    public static void onCarTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof EntityGenericCar car) || car.level().isClientSide) return;

        CarState st = CarState.of(car);
        boolean dirty = false;

        // Sem bateria instalada o carro não tem carga nenhuma.
        if (!st.battery && car.getBatteryLevel() > 0) car.setBatteryLevel(0);

        // Sem vela: a partida não pega e, se o motor estava ligado, morre.
        if (!st.sparkPlug) {
            if (car.isStarting()) {
                car.setStarting(false, true);
                notifyDriver(car, Component.literal("Sem vela de ignição: o motor não pega.").withStyle(ChatFormatting.RED));
            }
            if (car.isStarted()) car.setStarted(false);
        }

        // Batida: o dano do UCM subiu de repente.
        float damage = car.getDamage();
        if (damage > st.lastDamage + 1F && !car.isInWater() && !car.isInLava()) {
            onCrash(car, st, damage - st.lastDamage);
            dirty = true;
        }
        if (damage != st.lastDamage) {
            st.lastDamage = damage;
            dirty = true;
        }

        if (car.tickCount % 20 == 0) {
            dirty |= everySecond(car, st);
            st.lastDamage = car.getDamage(); // o dano do superaquecimento não conta como batida
        }

        if (dirty) st.save(car);
    }

    private static boolean everySecond(EntityGenericCar car, CarState st) {
        boolean changed = false;

        // Radiador furado vaza água.
        if (st.radiator && st.radiatorHealth > 0 && st.radiatorHealth < 50 && st.water > 0
                && car.getRandom().nextInt(50) < 50 - st.radiatorHealth) {
            st.water--;
            changed = true;
        }

        // Tanque furado vaza combustível, mesmo com o carro desligado.
        if (st.tankHealth < 50 && car.getFuelAmount() > 0) {
            int leak = 1 + (50 - st.tankHealth) / 10;
            car.setFuelAmount(Math.max(0, car.getFuelAmount() - leak));
        }

        // Sem refrigeração, motor ligado esquenta.
        if (car.isStarted() && !st.cooling()) {
            car.setTemperature(car.getTemperature() + 4F);
            if (car.getTemperature() > OVERHEAT_START) {
                car.addDamage(1.5F);
                notifyDriver(car, Component.literal(st.radiator && st.radiatorHealth > 0
                        ? "Sem água no radiador! O motor está superaquecendo."
                        : "Sem radiador! O motor está superaquecendo.").withStyle(ChatFormatting.RED));
            }
        }
        return changed;
    }

    private static void onCrash(EntityGenericCar car, CarState st, float delta) {
        st.radiatorHealth -= Math.round(delta * 3F);
        st.tankHealth -= Math.round(delta * 2F);
        st.radiatorHealth = Math.max(0, st.radiatorHealth);
        st.tankHealth = Math.max(0, st.tankHealth);

        // Dano de 6 ou mais já aciona sangramento e, a partir de 8, perna quebrada, pelos advancements do datapack zs.
        float hurt = delta * 1.6F;
        for (Entity passenger : car.getPassengers()) {
            if (passenger instanceof LivingEntity living) {
                living.hurt(car.level().damageSources().flyIntoWall(), hurt);
            }
        }
    }

    private static void notifyDriver(EntityGenericCar car, Component message) {
        if (car.getDriver() instanceof ServerPlayer sp) sp.displayClientMessage(message, true);
    }

    // ================================================================== encaixar peças

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide() || !(event.getTarget() instanceof EntityGenericCar car)
                || !(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        CarState st = CarState.of(car);
        String done = null; // mensagem de sucesso; null = este item não se aplica aqui, deixa o UCM tratar (entrar no carro)

        if (stack.is(VeiculoRegistry.SPARK_PLUG.get()) && !st.sparkPlug) {
            st.sparkPlug = true;
            consume(player, stack);
            done = "Vela instalada.";
        } else if (stack.is(VeiculoRegistry.BATTERY.get()) && !st.battery) {
            st.battery = true;
            car.setBatteryLevel(VeiculoRegistry.charge(stack) * car.getMaxBatteryLevel() / VeiculoRegistry.BATTERY_MAX);
            consume(player, stack);
            done = "Bateria instalada (" + percent(VeiculoRegistry.charge(stack), VeiculoRegistry.BATTERY_MAX) + "% de carga).";
        } else if (stack.is(VeiculoRegistry.RADIATOR.get()) && !st.radiator) {
            st.radiator = true;
            st.radiatorHealth = VeiculoRegistry.RADIATOR_MAX - stack.getDamageValue();
            consume(player, stack);
            done = "Radiador instalado.";
        } else if (st.radiator && st.water < 100 && isWaterBottle(stack)) {
            st.water = Math.min(100, st.water + 25);
            swap(player, event.getHand(), stack, new ItemStack(Items.GLASS_BOTTLE));
            done = "Água do radiador: " + st.water + "%.";
        } else if (st.radiator && st.water < 100 && stack.is(Items.WATER_BUCKET)) {
            st.water = 100;
            swap(player, event.getHand(), stack, new ItemStack(Items.BUCKET));
            done = "Radiador cheio de água.";
        } else if (stack.is(Items.IRON_INGOT) && st.tankHealth < 100) {
            st.tankHealth = Math.min(100, st.tankHealth + 25);
            consume(player, stack);
            done = "Tanque remendado: " + st.tankHealth + "%.";
        }

        if (done == null) return;
        st.save(car);
        player.displayClientMessage(Component.literal(done).withStyle(ChatFormatting.GREEN), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static boolean isWaterBottle(ItemStack stack) {
        if (!stack.is(Items.POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.is(Potions.WATER);
    }

    private static void consume(ServerPlayer player, ItemStack stack) {
        if (!player.getAbilities().instabuild) stack.shrink(1);
    }

    private static void swap(ServerPlayer player, InteractionHand hand, ItemStack stack, ItemStack replacement) {
        if (player.getAbilities().instabuild) return;
        stack.shrink(1);
        if (stack.isEmpty()) {
            player.setItemInHand(hand, replacement);
        } else if (!player.getInventory().add(replacement)) {
            player.drop(replacement, false);
        }
    }

    private static int percent(int value, int max) {
        return Math.round(value * 100F / max);
    }

    // ================================================================== contagem global

    @SubscribeEvent
    public static void onCarRemoved(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof EntityGenericCar car)) return;
        Entity.RemovalReason reason = car.getRemovalReason();
        if (reason == null || !reason.shouldDestroy()) return; // só descarregar do chunk não conta
        if (CarState.of(car).wreck && event.getLevel().getServer() != null) {
            CarSpawnData.get(event.getLevel().getServer()).add(-1);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        CarSpawner.tick(event.getServer());
    }

    // ================================================================== comandos

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("carro")
                .executes(ctx -> status(ctx.getSource().getPlayerOrException()))
                .then(Commands.literal("retirar")
                        .then(Commands.argument("peca", StringArgumentType.word()).suggests(PARTS)
                                .executes(ctx -> remove(ctx.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(ctx, "peca")))))
                .then(Commands.literal("spawnar")
                        .requires(src -> AdminAccess.can(src, AdminPerm.VEICULOS))
                        .executes(ctx -> {
                            boolean ok = CarSpawner.trySpawn(ctx.getSource().getServer());
                            if (ok) ctx.getSource().sendSuccess(() -> Component.literal("Carro abandonado criado perto de um jogador."), false);
                            else ctx.getSource().sendFailure(Component.literal("Não achei lugar ou o limite global foi atingido."));
                            return ok ? 1 : 0;
                        }))
                .then(Commands.literal("contagem")
                        .requires(src -> AdminAccess.can(src, AdminPerm.VEICULOS))
                        .executes(ctx -> {
                            int n = CarSpawnData.get(ctx.getSource().getServer()).count();
                            ctx.getSource().sendSuccess(() -> Component.literal("Carros abandonados no mundo: " + n), false);
                            return n;
                        })
                        .then(Commands.argument("valor", IntegerArgumentType.integer(0, 10_000))
                                .executes(ctx -> {
                                    int v = IntegerArgumentType.getInteger(ctx, "valor");
                                    CarSpawnData.get(ctx.getSource().getServer()).set(v);
                                    ctx.getSource().sendSuccess(() -> Component.literal("Contagem ajustada para " + v + "."), false);
                                    return v;
                                }))));
    }

    /** O carro em que o jogador está, ou o mais próximo em até 5 blocos. */
    private static EntityGenericCar findCar(ServerPlayer player) {
        if (player.getVehicle() instanceof EntityGenericCar car) return car;
        return player.level().getEntitiesOfClass(EntityGenericCar.class, player.getBoundingBox().inflate(5))
                .stream().min(Comparator.comparingDouble(c -> c.distanceToSqr(player))).orElse(null);
    }

    private static int status(ServerPlayer player) {
        EntityGenericCar car = findCar(player);
        if (car == null) {
            player.sendSystemMessage(Component.literal("Chegue perto de um carro (até 5 blocos) ou entre nele.").withStyle(ChatFormatting.GRAY));
            return 0;
        }
        CarState st = CarState.of(car);
        int engine = Math.max(0, 100 - Math.round(car.getDamage()));

        player.sendSystemMessage(Component.literal("— Estado do carro —").withStyle(ChatFormatting.GOLD));
        line(player, "Motor", engine + "%", engine < 40 ? ChatFormatting.RED : ChatFormatting.GREEN, null);
        line(player, "Temperatura", Math.round(car.getTemperature()) + "°C",
                car.getTemperature() > OVERHEAT_START ? ChatFormatting.RED : ChatFormatting.GREEN, null);
        line(player, "Vela", st.sparkPlug ? "instalada" : "FALTANDO",
                st.sparkPlug ? ChatFormatting.GREEN : ChatFormatting.RED, st.sparkPlug ? "vela" : null);
        line(player, "Bateria", st.battery
                        ? percent(car.getBatteryLevel(), car.getMaxBatteryLevel()) + "%" : "FALTANDO",
                st.battery ? ChatFormatting.GREEN : ChatFormatting.RED, st.battery ? "bateria" : null);
        line(player, "Radiador", st.radiator
                        ? "integridade " + st.radiatorHealth + "%, água " + st.water + "%" : "FALTANDO",
                st.cooling() ? ChatFormatting.GREEN : ChatFormatting.RED, st.radiator ? "radiador" : null);
        line(player, "Tanque", "integridade " + st.tankHealth + "%, combustível " + car.getFuelAmount()
                        + "/" + car.getMaxFuel() + " mB",
                st.tankHealth < 50 ? ChatFormatting.RED : ChatFormatting.GREEN, null);
        return 1;
    }

    private static void line(ServerPlayer player, String label, String value, ChatFormatting color, String removable) {
        MutableComponent c = Component.literal(" " + label + ": ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(value).withStyle(color));
        if (removable != null) {
            c.append(Component.literal("  [retirar]").withStyle(Style.EMPTY
                    .withColor(ChatFormatting.AQUA)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/carro retirar " + removable))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Tira a peça e devolve para você")))));
        }
        player.sendSystemMessage(c);
    }

    private static int remove(ServerPlayer player, String part) {
        EntityGenericCar car = findCar(player);
        if (car == null) {
            player.sendSystemMessage(Component.literal("Chegue perto de um carro.").withStyle(ChatFormatting.RED));
            return 0;
        }
        if (car.isStarted()) {
            player.sendSystemMessage(Component.literal("Desligue o motor antes de mexer nas peças.").withStyle(ChatFormatting.RED));
            return 0;
        }
        CarState st = CarState.of(car);
        ItemStack out;
        switch (part) {
            case "vela" -> {
                if (!st.sparkPlug) return notThere(player);
                st.sparkPlug = false;
                out = new ItemStack(VeiculoRegistry.SPARK_PLUG.get());
            }
            case "bateria" -> {
                if (!st.battery) return notThere(player);
                int charge = car.getBatteryLevel() * VeiculoRegistry.BATTERY_MAX / Math.max(1, car.getMaxBatteryLevel());
                st.battery = false;
                car.setBatteryLevel(0);
                out = VeiculoRegistry.batteryWithCharge(charge);
            }
            case "radiador" -> {
                if (!st.radiator) return notThere(player);
                st.radiator = false;
                out = VeiculoRegistry.radiatorWithHealth(st.radiatorHealth);
                st.radiatorHealth = 0;
                st.water = 0; // a água sai junto
            }
            default -> {
                player.sendSystemMessage(Component.literal("Peças: vela, bateria, radiador.").withStyle(ChatFormatting.GRAY));
                return 0;
            }
        }
        st.save(car);
        if (!player.getInventory().add(out)) player.drop(out, false);
        player.displayClientMessage(Component.literal("Peça retirada.").withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int notThere(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("Essa peça já não está no carro.").withStyle(ChatFormatting.RED));
        return 0;
    }

    private CarEvents() {}
}
