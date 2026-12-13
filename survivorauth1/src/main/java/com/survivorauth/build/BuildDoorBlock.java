package com.survivorauth.build;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Porta reforçada: painel fino de 3/16 numa borda do bloco. Fechada, fica na borda de {@code facing};
 * aberta, gira para a borda da esquerda. Só abre depois de pronta (stage 3). Não sustenta outras peças.
 */
public class BuildDoorBlock extends BuildPieceBlock {
    public static final MapCodec<BuildDoorBlock> CODEC = simpleCodec(BuildDoorBlock::new);

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    // painel fechado na borda norte; as demais direções são rotações dele
    private static final VoxelShape CLOSED_NORTH = Block.box(0, 0, 0, 16, 16, 3);
    private static final VoxelShape OPEN_NORTH = Block.box(0, 0, 0, 3, 16, 16);

    private static final VoxelShape[] CLOSED = rotations(CLOSED_NORTH);
    private static final VoxelShape[] OPENED = rotations(OPEN_NORTH);

    public BuildDoorBlock(BlockBehaviour.Properties properties) {
        super(properties, PieceType.DOOR);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, OPEN);
    }

    // ------------------------------------------------------------------ formas

    /** Índice 0..3 = NORTH, EAST, SOUTH, WEST (mesma ordem da rotação y do blockstate: 0, 90, 180, 270). */
    private static int index(Direction facing) {
        return switch (facing) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
    }

    private static VoxelShape[] rotations(VoxelShape north) {
        VoxelShape[] all = new VoxelShape[4];
        all[0] = north;
        for (int i = 1; i < 4; i++) all[i] = rotateClockwise(all[i - 1]);
        return all;
    }

    /** Gira 90 graus no sentido horário visto de cima: (x, z) vira (1 - z, x). */
    private static VoxelShape rotateClockwise(VoxelShape shape) {
        VoxelShape[] result = { Shapes.empty() };
        shape.forAllBoxes((x1, y1, z1, x2, y2, z2) ->
                result[0] = Shapes.joinUnoptimized(result[0],
                        Shapes.box(1 - z2, y1, x1, 1 - z1, y2, x2), BooleanOp.OR));
        return result[0].optimize();
    }

    private static VoxelShape shapeOf(BlockState state) {
        int i = index(state.getValue(FACING));
        return state.getValue(OPEN) ? OPENED[i] : CLOSED[i];
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeOf(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeOf(state);
    }

    // ------------------------------------------------------------------ abrir e fechar

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(STAGE) < 3) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("survivorauth.build.door_unfinished"), true);
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        boolean open = !state.getValue(OPEN);
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(OPEN, open), 3);
            boolean metal = state.getValue(TIER) == BuildTier.METAL;
            level.playSound(null, pos,
                    open ? (metal ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.WOODEN_DOOR_OPEN)
                         : (metal ? SoundEvents.IRON_DOOR_CLOSE : SoundEvents.WOODEN_DOOR_CLOSE),
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }
}
