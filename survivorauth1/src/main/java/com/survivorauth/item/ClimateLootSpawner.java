package com.survivorauth.item;

import java.util.List;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.config.ServerConfig;
import com.survivorauth.server.AuthService;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Roupas de frio e calor jogadas pelo mapa (além dos baús e da loja). De tempos em tempos, perto de um jogador
 * (fora da vista dele), cai uma peça no chão: em bioma frio é mais provável uma roupa de frio, em bioma
 * quente uma de calor, nos outros biomas 50/50. A peça não some sozinha; o limite por jogador
 * (roupas.maxPorJogador) evita encher o mapa.
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class ClimateLootSpawner {
    private static final int COUNT_RADIUS = 128;

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ServerConfig.CLOTHES_ENABLED.get()) return;
        MinecraftServer server = event.getServer();
        int interval = ServerConfig.CLOTHES_INTERVAL_SECONDS.get() * 20;
        if (server.getTickCount() % interval != 0) return;
        trySpawn(server);
    }

    private static void trySpawn(MinecraftServer server) {
        ServerLevel level = server.overworld();
        List<ServerPlayer> players = level.players().stream()
                .filter(p -> !p.isSpectator() && !AuthService.isPending(p))
                .toList();
        if (players.isEmpty()) return;

        RandomSource random = level.random;
        ServerPlayer anchor = players.get(random.nextInt(players.size()));

        AABB area = new AABB(anchor.blockPosition()).inflate(COUNT_RADIUS);
        int nearby = level.getEntitiesOfClass(ItemEntity.class, area, e -> ClimateClothes.is(e.getItem())).size();
        if (nearby >= ServerConfig.CLOTHES_MAX_PER_PLAYER.get()) return;

        int min = ServerConfig.CLOTHES_MIN_DISTANCE.get();
        int max = Math.max(min, ServerConfig.CLOTHES_MAX_DISTANCE.get());

        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int distance = min + random.nextInt(max - min + 1);
            int x = (int) Math.floor(anchor.getX() + Math.cos(angle) * distance);
            int z = (int) Math.floor(anchor.getZ() + Math.sin(angle) * distance);

            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue; // só em chunk já carregado
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            BlockPos ground = pos.below();
            if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(ground).isEmpty()) continue;
            if (!level.getBlockState(ground).blocksMotion()) continue;

            Item item = pick(level, pos, random);
            if (item == null) return;
            ItemEntity drop = new ItemEntity(level, x + 0.5, y + 0.2, z + 0.5, new ItemStack(item));
            drop.setUnlimitedLifetime();
            level.addFreshEntity(drop);
            return;
        }
    }

    /** Sorteia a peça conforme o bioma do local. */
    private static Item pick(ServerLevel level, BlockPos pos, RandomSource random) {
        var biome = level.getBiome(pos);
        int coldChance = biome.is(ClimateClothes.COLD_BIOMES) ? 80 : biome.is(ClimateClothes.HOT_BIOMES) ? 20 : 50;
        List<String> set = random.nextInt(100) < coldChance ? ClimateClothes.COLD : ClimateClothes.HOT;
        String id = set.get(random.nextInt(set.size()));
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(SurvivorAuth.MODID, id)).orElse(null);
    }

    private ClimateLootSpawner() {}
}
