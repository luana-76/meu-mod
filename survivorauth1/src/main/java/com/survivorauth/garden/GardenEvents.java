package com.survivorauth.garden;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.config.GardenConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Duas ações do DayZ que acontecem fora do canteiro:
 *  1. Cavar um slot de canteiro: pá, enxada ou picareta na terra (SHIFT + botão direito, configurável).
 *  2. Cortar o fruto com uma lâmina para tirar sementes: fruto numa mão, espada/machado/tesoura/faca na outra,
 *     SHIFT + botão direito. O fruto é consumido; a abóbora vira fatias (só se come fatiada).
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class GardenEvents {
    /** Fatias por abóbora cortada (a wiki não diz o número; estimado). */
    private static final int PUMPKIN_SLICES = 4;

    // ------------------------------------------------------------------ cavar

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (event.getFace() != Direction.UP) return;

        Player player = event.getEntity();
        ItemStack tool = event.getItemStack();
        if (!isDiggingTool(tool)) return;
        if (GardenConfig.DIG_REQUIRES_SNEAK.get() && !player.isShiftKeyDown()) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState ground = level.getBlockState(pos);
        if (!isSoil(ground)) return;

        // a partir daqui o clique é nosso (impede a trilha/aragem do Minecraft)
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (level.isClientSide) return;
        if (!level.mayInteract(player, pos)) return;

        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        if (!aboveState.getFluidState().isEmpty() || (!aboveState.isAir() && !aboveState.canBeReplaced())) {
            player.displayClientMessage(Component.translatable("survivorauth.garden.dig.no_space"), true);
            return;
        }
        if (flatNeighbors(level, pos) < GardenConfig.MIN_FLAT_NEIGHBORS.get()) {
            player.displayClientMessage(Component.translatable("survivorauth.garden.dig.steep"), true);
            return;
        }

        if (!aboveState.isAir()) level.setBlock(above, Blocks.AIR.defaultBlockState(), 3); // mato/flor no caminho
        level.setBlock(pos, GardenRegistry.GARDEN_SLOT.get().defaultBlockState(), 3);
        level.playSound(null, pos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 0.9F);
        tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    private static boolean isDiggingTool(ItemStack stack) {
        return stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES) || stack.is(ItemTags.PICKAXES);
    }

    private static boolean isSoil(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.FARMLAND);
    }

    /** Vizinhos (dos 4 lados) no mesmo nível: chão firme com espaço livre em cima. Terreno íngreme tem poucos. */
    private static int flatNeighbors(Level level, BlockPos pos) {
        int flat = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos side = pos.relative(dir);
            BlockPos sideAbove = side.above();
            boolean solidGround = !level.getBlockState(side).getCollisionShape(level, side).isEmpty();
            boolean openAbove = level.getBlockState(sideAbove).getCollisionShape(level, sideAbove).isEmpty();
            if (solidGround && openAbove) flat++;
        }
        return flat;
    }

    // ------------------------------------------------------------------ cortar o fruto para tirar sementes

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (!player.isShiftKeyDown()) return;

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        ItemStack produce;
        ItemStack blade;
        InteractionHand bladeHand;
        if (GardenRegistry.cropOfCuttable(main) != null && isBlade(off)) {
            produce = main;
            blade = off;
            bladeHand = InteractionHand.OFF_HAND;
        } else if (GardenRegistry.cropOfCuttable(off) != null && isBlade(main)) {
            produce = off;
            blade = main;
            bladeHand = InteractionHand.MAIN_HAND;
        } else {
            return;
        }

        event.setCanceled(true);                       // não deixa comer o tomate
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (player.level().isClientSide) return;

        Crop crop = GardenRegistry.cropOfCuttable(produce);
        int seeds = crop.seedsMin + player.getRandom().nextInt(crop.seedsMax - crop.seedsMin + 1);

        produce.shrink(1);
        give(player, new ItemStack(GardenRegistry.seedOf(crop), seeds));
        if (crop == Crop.PUMPKIN) give(player, new ItemStack(GardenRegistry.PUMPKIN_SLICE.get(), PUMPKIN_SLICES));
        blade.hurtAndBreak(1, player, bladeHand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.8F, 1.3F);
        player.displayClientMessage(Component.translatable("survivorauth.garden.cut", seeds), true);
    }

    private static boolean isBlade(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(Items.SHEARS)
                || stack.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "tools/knives")))
                || stack.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath("farmersdelight", "tools/knives")));
    }

    private static void give(Player player, ItemStack stack) {
        player.getInventory().add(stack);
        if (!stack.isEmpty()) player.drop(stack, false);
    }

    private GardenEvents() {}
}
