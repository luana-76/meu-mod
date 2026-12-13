package com.survivorauth.veiculo;

import java.util.List;

import com.survivorauth.config.ServerConfig;
import com.survivorauth.server.AuthService;

import de.maxhenkel.car.entity.car.base.EntityGenericCar;
import de.maxhenkel.car.fluids.ModFluids;
import de.maxhenkel.car.items.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Carros abandonados pelo mapa, estilo DayZ: aparecem longe de jogadores, inteiros no visual
 * mas quebrados por dentro (sem vela, sem bateria, sem radiador, sem combustível, com dano).
 * O jogador precisa caçar as peças no loot. O limite é global (vide veiculos.maxCarros).
 */
final class CarSpawner {
    private static final int MIN_PLAYER_DISTANCE = 32;

    private static final List<DeferredHolder<Item, ? extends Item>> WOOD_BODIES = List.of(
            ModItems.OAK_BODY, ModItems.SPRUCE_BODY, ModItems.BIRCH_BODY, ModItems.JUNGLE_BODY,
            ModItems.ACACIA_BODY, ModItems.DARK_OAK_BODY);
    private static final List<DeferredHolder<Item, ? extends Item>> SUV_BODIES = List.of(
            ModItems.BLACK_SUV_BODY, ModItems.BLUE_SUV_BODY, ModItems.BROWN_SUV_BODY, ModItems.GRAY_SUV_BODY,
            ModItems.GREEN_SUV_BODY, ModItems.RED_SUV_BODY, ModItems.WHITE_SUV_BODY);
    private static final List<DeferredHolder<Item, ? extends Item>> SPORT_BODIES = List.of(
            ModItems.BLACK_SPORT_BODY, ModItems.BLUE_SPORT_BODY, ModItems.BROWN_SPORT_BODY, ModItems.GRAY_SPORT_BODY,
            ModItems.GREEN_SPORT_BODY, ModItems.RED_SPORT_BODY, ModItems.WHITE_SPORT_BODY);
    private static final List<DeferredHolder<Item, ? extends Item>> TRANSPORTER_BODIES = List.of(
            ModItems.BLACK_TRANSPORTER_BODY, ModItems.BLUE_TRANSPORTER_BODY, ModItems.BROWN_TRANSPORTER_BODY,
            ModItems.GRAY_TRANSPORTER_BODY, ModItems.GREEN_TRANSPORTER_BODY, ModItems.RED_TRANSPORTER_BODY,
            ModItems.WHITE_TRANSPORTER_BODY);

    private static int ticks;

    /** Chamado todo tick do servidor. */
    static void tick(MinecraftServer server) {
        if (!ServerConfig.CARS_ENABLED.get()) return;
        if (++ticks < ServerConfig.CARS_INTERVAL_SECONDS.get() * 20) return;
        ticks = 0;
        trySpawn(server);
    }

    /** Tenta criar um carro abandonado. false se não achou lugar ou o limite foi atingido. */
    static boolean trySpawn(MinecraftServer server) {
        CarSpawnData data = CarSpawnData.get(server);
        if (data.count() >= ServerConfig.CARS_MAX.get()) return false;

        ServerLevel level = server.overworld();
        List<ServerPlayer> players = level.players().stream()
                .filter(p -> !p.isSpectator() && !AuthService.isPending(p))
                .toList();
        if (players.isEmpty()) return false;

        RandomSource random = level.random;
        int min = ServerConfig.CARS_MIN_DISTANCE.get();
        int max = Math.max(min, ServerConfig.CARS_MAX_DISTANCE.get());

        for (int attempt = 0; attempt < 12; attempt++) {
            ServerPlayer anchor = players.get(random.nextInt(players.size()));
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = min + random.nextInt(max - min + 1);
            int x = (int) Math.floor(anchor.getX() + Math.cos(angle) * distance);
            int z = (int) Math.floor(anchor.getZ() + Math.sin(angle) * distance);

            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue; // só em chunk já carregado
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            BlockPos ground = pos.below();
            BlockState groundState = level.getBlockState(ground);
            if (!level.getFluidState(ground).isEmpty() || !groundState.isFaceSturdy(level, ground, Direction.UP)) continue;
            if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) continue;
            if (level.getNearestPlayer(x + 0.5, y, z + 0.5, MIN_PLAYER_DISTANCE, false) != null) continue;

            spawnWreck(level, x + 0.5, y + 0.1, z + 0.5, random);
            data.add(1);
            return true;
        }
        return false;
    }

    private static void spawnWreck(ServerLevel level, double x, double y, double z, RandomSource random) {
        ItemStack wheel = new ItemStack(ModItems.WHEEL.get());
        ItemStack bigWheel = new ItemStack(ModItems.BIG_WHEEL.get());
        ItemStack engine = new ItemStack(ModItems.ENGINE_6_CYLINDER.get());
        ItemStack tank = new ItemStack(ModItems.LARGE_TANK.get());

        ItemStack[] parts;
        int kind = random.nextInt(10);
        if (kind < 5) { // 50% carro de madeira
            parts = new ItemStack[] {pick(WOOD_BODIES, random), wheel, wheel.copy(), wheel.copy(), wheel.copy(), engine, tank};
        } else if (kind < 7) { // 20% SUV
            parts = new ItemStack[] {pick(SUV_BODIES, random), bigWheel, bigWheel.copy(), bigWheel.copy(), bigWheel.copy(), engine, tank};
        } else if (kind < 8) { // 10% esportivo
            parts = new ItemStack[] {pick(SPORT_BODIES, random), bigWheel, bigWheel.copy(), bigWheel.copy(), bigWheel.copy(), engine, tank};
        } else { // 20% caminhonete
            parts = new ItemStack[] {pick(TRANSPORTER_BODIES, random), wheel, wheel.copy(), wheel.copy(), wheel.copy(),
                    wheel.copy(), wheel.copy(), engine, tank};
        }

        EntityGenericCar car = new EntityGenericCar(level);
        car.absMoveTo(x, y, z, random.nextFloat() * 360F, 0F);
        for (int i = 0; i < parts.length; i++) {
            car.getPartInventory().setItem(i, parts[i]);
        }
        car.setPartSerializer();
        car.tryInitPartsAndModel();
        car.initTemperature();

        float damage = 30 + random.nextInt(41); // motor judiado: 30 a 70
        car.setDamage(damage);

        CarState state = new CarState();
        state.wreck = true;
        state.sparkPlug = random.nextInt(10) < 3;
        state.battery = random.nextInt(10) < 3;
        state.radiator = random.nextBoolean();
        state.radiatorHealth = state.radiator ? 20 + random.nextInt(41) : 0;
        state.water = 0;
        state.tankHealth = 40 + random.nextInt(61);
        state.lastDamage = damage;

        car.setBatteryLevel(state.battery ? 50 + random.nextInt(250) : 0);
        if (random.nextInt(4) == 0) { // 1 em 4 ainda tem um restinho de combustível
            car.setFuelType(ModFluids.BIO_DIESEL.get());
            car.setFuelAmount(20 + random.nextInt(80));
        } else {
            car.setFuelAmount(0);
        }

        state.save(car);
        level.addFreshEntity(car);
    }

    private static ItemStack pick(List<DeferredHolder<Item, ? extends Item>> bodies, RandomSource random) {
        return new ItemStack(bodies.get(random.nextInt(bodies.size())).get());
    }

    private CarSpawner() {}
}
