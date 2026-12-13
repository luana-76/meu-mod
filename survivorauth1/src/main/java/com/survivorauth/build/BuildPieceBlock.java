package com.survivorauth.build;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Peça de construção (fundação, parede ou teto; a porta é a subclasse BuildDoorBlock).
 *
 *  - tier:  madeira ou metal
 *  - stage: 0 = só a estrutura, 1 e 2 = em construção, 3 = pronta (o modelo mostra o progresso)
 *
 * Martelo na mão: constrói / repara / melhora / demole (veja BuildActions). Mão vazia: mostra vida e estabilidade.
 * Quando uma peça some, BuildStability confere se o que dependia dela ainda tem apoio.
 */
public class BuildPieceBlock extends Block implements EntityBlock {
    public static final MapCodec<BuildPieceBlock> CODEC = simpleCodec(p -> new BuildPieceBlock(p, PieceType.WALL));

    public static final EnumProperty<BuildTier> TIER = EnumProperty.create("tier", BuildTier.class);
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);

    private final PieceType type;

    public BuildPieceBlock(BlockBehaviour.Properties properties, PieceType type) {
        super(properties);
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(TIER, BuildTier.WOOD).setValue(STAGE, 0));
    }

    public PieceType type() {
        return type;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIER, STAGE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BuildPieceBlockEntity(pos, state);
    }

    // ------------------------------------------------------------------ interação

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof HammerItem) {
            if (level instanceof ServerLevel serverLevel) {
                BuildActions.hammer(player, serverLevel, pos, state, stack, hand);
            }
            return level.isClientSide ? ItemInteractionResult.SUCCESS : ItemInteractionResult.CONSUME;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            player.displayClientMessage(BuildActions.info(serverLevel, pos, state), true);
        }
        return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    // ------------------------------------------------------------------ remoção

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            serverLevel.destroyBlockProgress(pos.hashCode(), pos, -1);
            BuildStability.queueRecheck(serverLevel, pos);
        }
    }

    /** Texto curto para mensagens: "Parede". */
    public Component displayName() {
        return Component.translatable("survivorauth.build.piece." + type.id());
    }
}
