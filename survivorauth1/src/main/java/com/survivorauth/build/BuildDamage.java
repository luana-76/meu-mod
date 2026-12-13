package com.survivorauth.build;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.config.BuildConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Dano nas peças: zumbis travados numa peça fechada, projéteis, explosões e (opcional) tiros do TaCZ.
 * A vida fica no BuildPieceBlockEntity; ao chegar em zero a peça se destrói e o que dependia dela é reconferido
 * pelo BuildStability. Peças rachadas mostram a animação de rachadura do Minecraft.
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class BuildDamage {
    private static final TagKey<EntityType<?>> ZOMBIES =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("zs", "zumbis"));

    // ------------------------------------------------------------------ aplicar dano

    /** Tira vida da peça em {@code pos} (se houver peça lá). Destrói quando chega a zero. */
    public static void damage(ServerLevel level, BlockPos pos, double amount) {
        if (amount <= 0) return;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BuildPieceBlock block)) return;
        if (!(level.getBlockEntity(pos) instanceof BuildPieceBlockEntity be)) return;

        BuildTier tier = state.getValue(BuildPieceBlock.TIER);
        int maxHp = be.progress() >= block.type().steps(tier) ? block.type().maxHp(tier) : block.type().frameHp(tier);
        int hp = be.hp() - (int) Math.max(1, Math.round(amount));

        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.05);
        level.playSound(null, pos, state.getSoundType().getHitSound(), SoundSource.BLOCKS, 0.7F, 0.8F);

        if (hp > 0) {
            be.setHp(hp);
            level.destroyBlockProgress(pos.hashCode(), pos, BuildActions.crackLevel(hp, maxHp));
            return;
        }

        int give = BuildActions.spent(block.type(), tier, be) * BuildConfig.DESTROY_DROP_PERCENT.get() / 100;
        level.destroyBlock(pos, false);
        if (give > 0) Block.popResource(level, pos, new ItemStack(BuildMaterials.dropItem(tier), give));
    }

    // ------------------------------------------------------------------ tick: fila de estabilidade e zumbis

    private static int tickCounter;

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        BuildStability.processQueue(event.getServer());

        if (++tickCounter < 20) return;
        tickCounter = 0;
        if (!BuildConfig.ZOMBIES_ATTACK.get()) return;
        for (ServerLevel level : event.getServer().getAllLevels()) {
            zombiesAttack(level);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        tickCounter = 0;
        BuildStability.clearQueue();
    }

    /**
     * Zumbi perseguindo alguém que esbarra (ou não acha caminho) numa peça fechada à frente bate nela.
     * A peça é procurada na direção do alvo, à altura dos pés e da cabeça.
     */
    private static void zombiesAttack(ServerLevel level) {
        double damage = BuildConfig.ZOMBIE_DAMAGE_PER_SECOND.get();
        if (damage <= 0) return;
        List<Mob> zombies = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof Mob mob && mob.isAlive() && mob.getType().is(ZOMBIES)) zombies.add(mob);
        }
        for (Mob zombie : zombies) {
            LivingEntity target = zombie.getTarget();
            if (target == null || !target.isAlive()) continue;
            if (!zombie.horizontalCollision && !zombie.getNavigation().isDone()) continue;

            Vec3 toTarget = new Vec3(target.getX() - zombie.getX(), 0, target.getZ() - zombie.getZ());
            if (toTarget.lengthSqr() < 1.0E-4) continue;
            Vec3 dir = toTarget.normalize();

            for (double height : new double[] { 0.5, 1.5 }) {
                BlockPos front = BlockPos.containing(zombie.getX() + dir.x * 0.9, zombie.getY() + height, zombie.getZ() + dir.z * 0.9);
                BlockState state = level.getBlockState(front);
                if (!(state.getBlock() instanceof BuildPieceBlock)) continue;
                if (state.hasProperty(BuildDoorBlock.OPEN) && state.getValue(BuildDoorBlock.OPEN)) continue;
                zombie.swing(InteractionHand.MAIN_HAND);
                damage(level, front, damage);
                break;
            }
        }
    }

    // ------------------------------------------------------------------ projéteis e explosões

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile().level() instanceof ServerLevel level)) return;
        if (event.getRayTraceResult() instanceof BlockHitResult hit) {
            damage(level, hit.getBlockPos(), BuildConfig.ARROW_DAMAGE.get());
        }
    }

    /** A explosão não destrói a peça: tira as peças da lista de blocos destruídos e converte em dano de vida. */
    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        List<BlockPos> hit = new ArrayList<>();
        Iterator<BlockPos> it = event.getAffectedBlocks().iterator();
        while (it.hasNext()) {
            BlockPos pos = it.next();
            if (level.getBlockState(pos).getBlock() instanceof BuildPieceBlock) {
                hit.add(pos.immutable());
                it.remove();
            }
        }
        for (BlockPos pos : hit) damage(level, pos, BuildConfig.EXPLOSION_DAMAGE.get());
    }

    // ------------------------------------------------------------------ quebrar na mão

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!BuildConfig.BLOCK_VANILLA_BREAKING.get()) return;
        if (event.getState().getBlock() instanceof BuildPieceBlock && !event.getEntity().getAbilities().instabuild) {
            event.setNewSpeed(0.0F);
        }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!BuildConfig.BLOCK_VANILLA_BREAKING.get()) return;
        if (!(event.getState().getBlock() instanceof BuildPieceBlock)) return;
        if (event.getPlayer().getAbilities().instabuild) return;
        event.setCanceled(true);
        if (event.getPlayer() instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("survivorauth.build.use_hammer"), true);
        }
    }

    private BuildDamage() {}
}
