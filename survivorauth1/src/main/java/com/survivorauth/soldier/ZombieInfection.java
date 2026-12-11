package com.survivorauth.soldier;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.config.ServerConfig;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Aldeões e soldados atacados por zumbi ficam infectados e viram zumbis depois de alguns segundos
 * (na hora, se o ataque matar). Jogadores não entram aqui: a infecção deles é do datapack zs.
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class ZombieInfection {
    private static final String TURN_IN = "zs_vira_em"; // ticks até virar

    private static boolean canTurn(Entity entity) {
        return entity instanceof Villager || entity instanceof SoldierEntity;
    }

    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide || !canTurn(victim) || event.getNewDamage() <= 0) return;
        if (!(event.getSource().getEntity() instanceof Zombie)) return;
        if (victim.getPersistentData().contains(TURN_IN)) return;
        if (victim.getRandom().nextInt(100) >= ServerConfig.TURN_CHANCE.get()) return;
        victim.getPersistentData().putInt(TURN_IN, ServerConfig.TURN_DELAY_SECONDS.get() * 20);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide || !canTurn(victim)) return;
        boolean byZombie = event.getSource().getEntity() instanceof Zombie;
        if (!byZombie && !victim.getPersistentData().contains(TURN_IN)) return;
        if (turn(victim)) event.setCanceled(true); // não morre: levanta zumbi
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide || !canTurn(entity) || !entity.isAlive()) return;
        if (!entity.getPersistentData().contains(TURN_IN)) return;

        int left = entity.getPersistentData().getInt(TURN_IN) - 1;
        if (left > 0) {
            entity.getPersistentData().putInt(TURN_IN, left);
        } else {
            turn((LivingEntity) entity);
        }
    }

    /** Troca a entidade pela versão zumbi. false: não deu (ex.: dificuldade pacífica). */
    private static boolean turn(LivingEntity victim) {
        if (!(victim.level() instanceof ServerLevel level) || level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        Entity zombie = null;
        if (victim instanceof Villager villager) {
            ZombieVillager turned = villager.convertTo(EntityType.ZOMBIE_VILLAGER, false);
            if (turned != null) {
                turned.finalizeSpawn(level, level.getCurrentDifficultyAt(turned.blockPosition()),
                        MobSpawnType.CONVERSION, new Zombie.ZombieGroupData(false, true));
                // mantém profissão e trocas: dá para curar e ter o mesmo aldeão de volta
                turned.setVillagerData(villager.getVillagerData());
                turned.setTradeOffers(villager.getOffers().copy());
                turned.setVillagerXp(villager.getVillagerXp());
                turned.setBaby(villager.isBaby());
                zombie = turned;
            }
        } else if (victim instanceof SoldierEntity soldier) {
            ZombieSoldierEntity turned = soldier.convertTo(SoldierRegistry.ZOMBIE_SOLDIER.get(), false);
            if (turned != null) turned.setBaby(false);
            zombie = turned;
        }
        if (zombie == null) return false;
        level.levelEvent(null, 1026, zombie.blockPosition(), 0); // som de infecção
        return true;
    }

    private ZombieInfection() {}
}
