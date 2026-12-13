package com.survivorauth.build;

import com.survivorauth.config.BuildConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Tudo que o jogador faz com as peças: posicionar a estrutura (planta) e construir, reparar, melhorar e demolir (martelo).
 * Só roda no servidor.
 */
public final class BuildActions {

    // ------------------------------------------------------------------ planta: posicionar a estrutura

    public static InteractionResult placeFrame(Player player, Level level, BlockPos pos, Direction facing,
                                               PieceType type, BuildTier tier) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

        BlockState existing = level.getBlockState(pos);
        if (!existing.canBeReplaced() || !existing.getFluidState().isEmpty() || !level.mayInteract(player, pos)) {
            say(player, "survivorauth.build.no_space");
            return InteractionResult.FAIL;
        }

        BlockState state = BuildRegistry.block(type).defaultBlockState()
                .setValue(BuildPieceBlock.TIER, tier)
                .setValue(BuildPieceBlock.STAGE, 0);
        if (type == PieceType.DOOR) state = state.setValue(BuildDoorBlock.FACING, facing);

        if (!level.isUnobstructed(state, pos, CollisionContext.empty())) {
            say(player, "survivorauth.build.no_space");
            return InteractionResult.FAIL;
        }

        level.setBlock(pos, state, 3);
        if (level.getBlockEntity(pos) instanceof BuildPieceBlockEntity be) {
            be.initFrame(player.getUUID(), type.frameHp(tier));
        }

        if (BuildConfig.STABILITY_ENABLED.get() && BuildStability.stabilityAt(server, pos) < BuildStability.MIN_TO_PLACE) {
            level.removeBlock(pos, false);
            say(player, type == PieceType.FOUNDATION ? "survivorauth.build.foundation_ground" : "survivorauth.build.no_support");
            return InteractionResult.FAIL;
        }

        level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
        player.displayClientMessage(Component.translatable("survivorauth.build.placed", pieceName(type), tierName(tier)), true);
        return InteractionResult.CONSUME;
    }

    // ------------------------------------------------------------------ martelo

    public static void hammer(Player player, ServerLevel level, BlockPos pos, BlockState state,
                              ItemStack hammer, InteractionHand hand) {
        if (player.getCooldowns().isOnCooldown(hammer.getItem())) return;
        if (!(level.getBlockEntity(pos) instanceof BuildPieceBlockEntity be)) return;
        if (!(state.getBlock() instanceof BuildPieceBlock block)) return;

        int mode = HammerItem.mode(hammer);
        boolean acted = mode == 2
                ? demolish(player, level, pos, state, block.type(), be)
                : buildOrRepair(player, level, pos, state, block.type(), be, mode == 1);

        if (acted) {
            player.getCooldowns().addCooldown(hammer.getItem(), BuildConfig.STEP_COOLDOWN_TICKS.get());
            hammer.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
    }

    /** Visual do estágio: 0 = estrutura, 1 e 2 = em construção, 3 = pronta. */
    private static int stageOf(int progress, int required) {
        if (progress >= required) return 3;
        return Math.min(2, progress * 3 / required);
    }

    private static boolean buildOrRepair(Player player, ServerLevel level, BlockPos pos, BlockState state,
                                         PieceType type, BuildPieceBlockEntity be, boolean allowUpgrade) {
        BuildTier tier = state.getValue(BuildPieceBlock.TIER);
        int required = type.steps(tier);
        boolean creative = player.getAbilities().instabuild;

        // melhorar para metal: só peça pronta e inteira; vira estrutura de metal e é terminada com as marteladas seguintes
        if (allowUpgrade && be.progress() >= required) {
            if (tier == BuildTier.METAL) {
                say(player, "survivorauth.build.already_metal");
                return false;
            }
            if (be.hp() < type.maxHp(tier)) {
                say(player, "survivorauth.build.repair_first");
                return false;
            }
            tier = BuildTier.METAL;
            state = state.setValue(BuildPieceBlock.TIER, tier).setValue(BuildPieceBlock.STAGE, 0);
            be.startUpgrade(type.frameHp(tier));
            level.setBlock(pos, state, 3); // mesmo bloco: o BlockEntity continua
            required = type.steps(tier);
            player.displayClientMessage(Component.translatable("survivorauth.build.upgrade_started", pieceName(type)), true);
        }

        int cost = type.cost(tier);

        // construir (ou terminar a melhoria)
        if (be.progress() < required) {
            int done = be.progress();
            int need = cost * (done + 1) / required - cost * done / required;
            if (!creative && BuildMaterials.count(player, tier) < need) {
                player.displayClientMessage(Component.translatable("survivorauth.build.missing",
                        Math.max(1, need), BuildMaterials.name(tier)), true);
                return false;
            }
            if (!creative) BuildMaterials.consume(player, tier, need);

            be.setProgress(done + 1);
            boolean finished = be.progress() >= required;
            if (finished) be.finish(type.maxHp(tier));
            BlockState next = state.setValue(BuildPieceBlock.STAGE, stageOf(be.progress(), required));
            if (next != state) level.setBlock(pos, next, 3);

            hitSound(level, pos, tier, finished);
            if (finished) {
                player.displayClientMessage(Component.translatable("survivorauth.build.complete", pieceName(type)), true);
            } else {
                player.displayClientMessage(Component.translatable("survivorauth.build.progress",
                        pieceName(type), be.progress() * 100 / required), true);
            }
            return true;
        }

        // reparar
        int maxHp = type.maxHp(tier);
        if (be.hp() < maxHp) {
            int need = Math.max(1, (int) Math.round(cost * BuildConfig.REPAIR_COST_PERCENT.get() / 100.0));
            if (!creative && BuildMaterials.count(player, tier) < need) {
                player.displayClientMessage(Component.translatable("survivorauth.build.missing",
                        need, BuildMaterials.name(tier)), true);
                return false;
            }
            if (!creative) BuildMaterials.consume(player, tier, need);
            int heal = Math.max(1, maxHp * BuildConfig.REPAIR_HP_PERCENT.get() / 100);
            be.setHp(Math.min(maxHp, be.hp() + heal));
            level.destroyBlockProgress(pos.hashCode(), pos, crackLevel(be.hp(), maxHp));
            hitSound(level, pos, tier, false);
            player.displayClientMessage(Component.translatable("survivorauth.build.repaired",
                    pieceName(type), be.hp(), maxHp), true);
            return true;
        }

        player.displayClientMessage(info(level, pos, state), true);
        return false;
    }

    private static boolean demolish(Player player, ServerLevel level, BlockPos pos, BlockState state,
                                    PieceType type, BuildPieceBlockEntity be) {
        boolean allowed = player.getAbilities().instabuild || player.hasPermissions(2) || be.isOwner(player);
        if (BuildConfig.OWNER_ONLY_DEMOLISH.get() && !allowed) {
            say(player, "survivorauth.build.not_owner");
            return false;
        }
        BuildTier tier = state.getValue(BuildPieceBlock.TIER);
        int give = spent(type, tier, be) * BuildConfig.DEMOLISH_REFUND_PERCENT.get() / 100;
        level.destroyBlock(pos, false);
        if (give > 0) Block.popResource(level, pos, new ItemStack(BuildMaterials.dropItem(tier), give));
        player.displayClientMessage(Component.translatable("survivorauth.build.demolished", give, BuildMaterials.name(tier)), true);
        return true;
    }

    // ------------------------------------------------------------------ ajudantes

    /** Materiais já gastos na peça (na melhoria em andamento, só conta a parte de metal). */
    public static int spent(PieceType type, BuildTier tier, BuildPieceBlockEntity be) {
        int required = type.steps(tier);
        return type.cost(tier) * Math.min(be.progress(), required) / required;
    }

    public static int crackLevel(int hp, int maxHp) {
        return Math.max(0, Math.min(9, Math.round((1.0F - (float) hp / maxHp) * 9.0F)));
    }

    /** Mensagem de status da peça: vida, estabilidade e se está em construção. */
    public static Component info(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof BuildPieceBlock block) || !(level.getBlockEntity(pos) instanceof BuildPieceBlockEntity be)) {
            return Component.empty();
        }
        BuildTier tier = state.getValue(BuildPieceBlock.TIER);
        int required = block.type().steps(tier);
        int stability = BuildStability.stabilityAt(level, pos);
        if (be.progress() < required) {
            return Component.translatable("survivorauth.build.info_unfinished", pieceName(block.type()), tierName(tier),
                    be.progress() * 100 / required, stability);
        }
        return Component.translatable("survivorauth.build.info", pieceName(block.type()), tierName(tier),
                be.hp(), block.type().maxHp(tier), stability);
    }

    private static void hitSound(ServerLevel level, BlockPos pos, BuildTier tier, boolean finished) {
        level.playSound(null, pos,
                tier == BuildTier.METAL ? SoundEvents.ANVIL_PLACE : SoundEvents.WOOD_PLACE,
                SoundSource.BLOCKS, finished ? 0.9F : 0.5F, finished ? 1.0F : 1.4F);
    }

    private static Component pieceName(PieceType type) {
        return Component.translatable("survivorauth.build.piece." + type.id());
    }

    private static Component tierName(BuildTier tier) {
        return Component.translatable("survivorauth.build.tier." + tier.getSerializedName());
    }

    private static void say(Player player, String key) {
        player.displayClientMessage(Component.translatable(key), true);
    }

    private BuildActions() {}
}
