package com.survivorauth.build;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import com.survivorauth.config.BuildConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Estabilidade estilo Rust.
 *
 * Origem: fundação PRONTA sobre chão firme = 100. Cada peça pronta (menos a porta) passa o apoio para as vizinhas
 * perdendo um pouco (PieceType.decay: pouco por baixo, mais pelos lados, mais ainda por cima; metal perde 30% menos).
 * Peça que fica com estabilidade 0 desaba. Peça ainda só em estrutura recebe apoio mas não passa adiante.
 *
 * O cálculo é refeito (a) ao posicionar, (b) quando uma peça some. Como uma peça pode sumir no meio de uma troca
 * de bloco, a conferência entra numa fila e roda no tick seguinte (BuildDamage.onServerTick).
 */
public final class BuildStability {
    /** Estabilidade mínima para posicionar uma peça nova. */
    public static final int MIN_TO_PLACE = 10;
    private static final int MAX_NODES = 800;

    private record Recheck(ResourceKey<Level> dimension, BlockPos pos) {}

    private static final ArrayDeque<Recheck> QUEUE = new ArrayDeque<>();

    // ------------------------------------------------------------------ cálculo

    private static boolean isPiece(BlockState state) {
        return state.getBlock() instanceof BuildPieceBlock;
    }

    /** Fundação em cima de terreno (qualquer bloco firme que não seja peça). */
    private static boolean onTerrain(Level level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState state = level.getBlockState(below);
        return !isPiece(state) && !state.isAir() && state.isFaceSturdy(level, below, Direction.UP);
    }

    /** Peça que passa apoio adiante: precisa já ter ficado pronta alguma vez e não ser porta. */
    private static boolean passesSupport(Level level, BlockPos pos, BlockState state) {
        if (!((BuildPieceBlock) state.getBlock()).type().passesSupport()) return false;
        return !(level.getBlockEntity(pos) instanceof BuildPieceBlockEntity be) || be.isBuilt();
    }

    /**
     * Todas as peças ligadas a {@code start} (por face) e a estabilidade de cada uma (0 = sem apoio).
     * Devolve null quando o resultado não é confiável: a estrutura chega a um chunk não carregado ou passa do limite
     * de peças. Nesses casos ninguém desaba (melhor não derrubar do que derrubar por engano) e nenhum chunk é forçado a carregar.
     */
    private static Map<BlockPos, Integer> compute(Level level, BlockPos start) {
        // 1) componente conectado
        Map<BlockPos, BlockState> nodes = new HashMap<>();
        ArrayDeque<BlockPos> open = new ArrayDeque<>();
        BlockPos first = start.immutable();
        nodes.put(first, level.getBlockState(first));
        open.add(first);
        boolean reliable = true;
        while (!open.isEmpty()) {
            if (nodes.size() >= MAX_NODES) {
                reliable = false;
                break;
            }
            BlockPos p = open.poll();
            for (Direction dir : Direction.values()) {
                BlockPos n = p.relative(dir);
                if (nodes.containsKey(n)) continue;
                if (!level.isLoaded(n)) {
                    reliable = false;
                    continue;
                }
                BlockState ns = level.getBlockState(n);
                if (!isPiece(ns)) continue;
                BlockPos key = n.immutable();
                nodes.put(key, ns);
                open.add(key);
            }
        }

        if (!reliable) return null;

        // 2) apoio: do maior valor para o menor (Dijkstra pelo máximo)
        Map<BlockPos, Integer> stability = new HashMap<>();
        PriorityQueue<Map.Entry<BlockPos, Integer>> queue =
                new PriorityQueue<>((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        for (Map.Entry<BlockPos, BlockState> e : nodes.entrySet()) {
            BuildPieceBlock block = (BuildPieceBlock) e.getValue().getBlock();
            if (block.type() == PieceType.FOUNDATION && onTerrain(level, e.getKey())) {
                stability.put(e.getKey(), 100);
                queue.add(Map.entry(e.getKey(), 100));
            }
        }
        while (!queue.isEmpty()) {
            Map.Entry<BlockPos, Integer> top = queue.poll();
            BlockPos p = top.getKey();
            int value = top.getValue();
            if (value < stability.getOrDefault(p, 0)) continue; // entrada velha
            if (!passesSupport(level, p, nodes.get(p))) continue;
            for (Direction dir : Direction.values()) {
                BlockPos n = p.relative(dir);
                BlockState ns = nodes.get(n);
                if (ns == null) continue;
                BuildPieceBlock nb = (BuildPieceBlock) ns.getBlock();
                int candidate = value - nb.type().decay(ns.getValue(BuildPieceBlock.TIER), dir);
                if (candidate > stability.getOrDefault(n, 0)) {
                    stability.put(n, candidate);
                    queue.add(Map.entry(n, candidate));
                }
            }
        }

        // 3) toda peça do componente aparece no resultado (0 = sem apoio)
        Map<BlockPos, Integer> result = new HashMap<>();
        for (BlockPos p : nodes.keySet()) result.put(p, Math.max(0, stability.getOrDefault(p, 0)));
        return result;
    }

    /** Estabilidade (0 a 100) da peça em {@code pos}. Com a regra desligada, sempre 100. */
    public static int stabilityAt(Level level, BlockPos pos) {
        if (!BuildConfig.STABILITY_ENABLED.get()) return 100;
        if (!isPiece(level.getBlockState(pos))) return 0;
        Map<BlockPos, Integer> component = compute(level, pos);
        return component == null ? 100 : component.getOrDefault(pos, 0);
    }

    // ------------------------------------------------------------------ desabamento

    public static void clearQueue() {
        QUEUE.clear();
    }

    /** Agenda a conferência das peças vizinhas de uma posição onde uma peça sumiu. */
    public static void queueRecheck(ServerLevel level, BlockPos removedPos) {
        if (!BuildConfig.STABILITY_ENABLED.get()) return;
        QUEUE.add(new Recheck(level.dimension(), removedPos.immutable()));
    }

    /** Chamado todo tick de servidor: processa a fila de conferências. */
    public static void processQueue(MinecraftServer server) {
        int budget = 32;
        while (budget-- > 0 && !QUEUE.isEmpty()) {
            Recheck job = QUEUE.poll();
            ServerLevel level = server.getLevel(job.dimension());
            if (level != null && level.isLoaded(job.pos())) recheck(level, job.pos());
        }
    }

    private static void recheck(ServerLevel level, BlockPos removedPos) {
        Set<BlockPos> seen = new HashSet<>();
        List<BlockPos> falling = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            BlockPos n = removedPos.relative(dir);
            if (seen.contains(n) || !isPiece(level.getBlockState(n))) continue;
            Map<BlockPos, Integer> component = compute(level, n);
            if (component == null) continue;
            seen.addAll(component.keySet());
            for (Map.Entry<BlockPos, Integer> e : component.entrySet()) {
                if (e.getValue() <= 0) falling.add(e.getKey());
            }
        }
        for (BlockPos pos : falling) collapse(level, pos);
    }

    private static void collapse(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BuildPieceBlock block)) return;
        BuildTier tier = state.getValue(BuildPieceBlock.TIER);
        int give = 0;
        if (level.getBlockEntity(pos) instanceof BuildPieceBlockEntity be) {
            give = BuildActions.spent(block.type(), tier, be) * BuildConfig.COLLAPSE_DROP_PERCENT.get() / 100;
        }
        level.destroyBlock(pos, false);
        if (give > 0) Block.popResource(level, pos, new ItemStack(BuildMaterials.dropItem(tier), give));
    }

    private BuildStability() {}
}
