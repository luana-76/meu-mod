package com.survivorauth.soldier;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.config.ServerConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** A cada 30 s, põe um soldado nas vilas que têm jogador por perto, até o limite da config. */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class SoldierSpawner {

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 600 != 0) return;
        int limit = ServerConfig.SOLDIERS_PER_VILLAGE.get();
        if (limit == 0) return;

        ServerLevel level = event.getServer().getLevel(Level.OVERWORLD);
        if (level == null) return;
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator()) trySpawn(level, player, limit);
        }
    }

    private static void trySpawn(ServerLevel level, ServerPlayer player, int limit) {
        BlockPos center = player.blockPosition();
        if (!level.isVillage(center)) return;
        AABB area = new AABB(center).inflate(64.0);
        int soldiers = level.getEntitiesOfClass(SoldierEntity.class, area).size()
                + level.getEntitiesOfClass(ZombieSoldierEntity.class, area).size();
        if (soldiers >= limit) return;

        for (int attempt = 0; attempt < 10; attempt++) {
            BlockPos random = center.offset(level.random.nextInt(33) - 16, 0, level.random.nextInt(33) - 16);
            if (!level.isLoaded(random)) continue;
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, random);
            if (!level.isVillage(pos) || !level.getFluidState(pos.below()).isEmpty()) continue;
            if (pos.closerThan(center, 8.0)) continue; // não aparece em cima do jogador
            if (!level.noCollision(SoldierRegistry.SOLDIER.get()
                    .getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5))) continue;
            SoldierRegistry.SOLDIER.get().spawn(level, pos, MobSpawnType.EVENT);
            return;
        }
    }

    private SoldierSpawner() {}
}
