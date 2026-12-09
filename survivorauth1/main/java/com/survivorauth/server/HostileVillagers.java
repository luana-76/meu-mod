package com.survivorauth.server;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.config.ServerConfig;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Aldeões hostis: perseguem e batem em jogadores.
 *
 * O aldeão vanilla não tem ataque nem alvo, então aqui ele ganha (1) o atributo de dano,
 * (2) um objetivo de escolher o jogador mais próximo e (3) um objetivo de ir bater nele.
 * Tudo é ligado/desligado e ajustado em world/serverconfig/survivorauth-server.toml.
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class HostileVillagers {

    /** Só para o atributo existir. O dano de verdade vem da config e é aplicado quando o aldeão aparece. */
    private static final double DEFAULT_DAMAGE = 3.0;

    /** Registrado no mod bus em {@link SurvivorAuth}. A config do servidor ainda não está carregada aqui. */
    public static void onAttributes(EntityAttributeModificationEvent event) {
        if (!event.has(EntityType.VILLAGER, Attributes.ATTACK_DAMAGE)) {
            event.add(EntityType.VILLAGER, Attributes.ATTACK_DAMAGE, DEFAULT_DAMAGE);
        }
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Villager villager)) return;
        if (!ServerConfig.HOSTILE_VILLAGERS.get()) return;

        // O evento dispara de novo ao trocar de dimensão, e os objetivos não são salvos no mundo:
        // por isso confere se o aldeão já tem os objetivos em vez de usar uma tag.
        boolean jaTem = villager.goalSelector.getAvailableGoals().stream()
                .anyMatch(w -> w.getGoal() instanceof Chase);
        if (jaTem) return;

        AttributeInstance dano = villager.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dano != null) dano.setBaseValue(ServerConfig.VILLAGER_DAMAGE.get());

        villager.targetSelector.addGoal(1, new TargetPlayers(villager, ServerConfig.VILLAGER_AGGRO_RANGE.get()));
        villager.goalSelector.addGoal(1, new Chase(villager, ServerConfig.VILLAGER_CHASE_SPEED.get()));
    }

    /**
     * Escolhe o jogador mais próximo (criativo/espectador já ficam de fora) dentro do alcance da config.
     * O alcance entra como filtro e não como override de getFollowDistance(), porque o construtor da
     * classe-mãe chama esse método antes de qualquer campo nosso estar preenchido.
     * Depois de escolhido, o aldeão só larga o alvo se ele passar do alcance de visão normal do aldeão (48).
     */
    private static final class TargetPlayers extends NearestAttackableTargetGoal<Player> {
        TargetPlayers(Villager villager, double range) {
            super(villager, Player.class, 10, true, false,
                    alvo -> villager.distanceToSqr(alvo) <= range * range
                            && !(alvo instanceof Player p && AuthService.isPending(p))); // login pendente não é alvo
        }
    }

    /** Persegue o alvo e bate nele. Refaz o caminho quando a IA normal do aldeão o cancela. */
    private static final class Chase extends MeleeAttackGoal {
        private final Villager villager;
        private final double speed;
        private int repath;

        Chase(Villager villager, double speed) {
            super(villager, speed, true);
            this.villager = villager;
            this.speed = speed;
        }

        @Override
        public void tick() {
            super.tick();

            // Sem isso o aldeão entra em pânico e foge de quem acabou de apanhar dele.
            villager.getBrain().eraseMemory(MemoryModuleType.HURT_BY);
            villager.getBrain().eraseMemory(MemoryModuleType.HURT_BY_ENTITY);

            // O cérebro do aldeão (passeio, cama, trabalho) para a navegação de vez em quando.
            // Se parou e o alvo ainda está longe, manda andar de novo (no máximo a cada 5 ticks).
            if (repath > 0) repath--;
            LivingEntity alvo = villager.getTarget();
            if (alvo != null && repath == 0
                    && villager.getNavigation().isDone()
                    && villager.distanceToSqr(alvo) > 2.5) {
                villager.getNavigation().moveTo(alvo, speed);
                repath = 5;
            }
        }
    }

    private HostileVillagers() {}
}
