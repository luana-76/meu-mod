package com.survivorauth.build;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Planta de construção (madeira ou metal). Botão direito posiciona só a ESTRUTURA da peça escolhida, sem gastar nada;
 * quem gasta material e tempo é o martelo. Agachar + botão direito troca a peça: fundação, parede, porta, teto.
 */
public class BlueprintItem extends Item {
    private final BuildTier tier;

    public BlueprintItem(Properties properties, BuildTier tier) {
        super(properties);
        this.tier = tier;
    }

    public BuildTier tier() {
        return tier;
    }

    public static PieceType piece(ItemStack stack) {
        PieceType[] all = PieceType.values();
        return all[Math.floorMod(stack.getOrDefault(BuildRegistry.SELECTION.get(), 0), all.length)];
    }

    private static Component pieceName(PieceType type) {
        return Component.translatable("survivorauth.build.piece." + type.id());
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy()
                .append(Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY))
                .append(pieceName(piece(stack)).copy().withStyle(ChatFormatting.YELLOW));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("survivorauth.build.tooltip.blueprint1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("survivorauth.build.tooltip.blueprint2").withStyle(ChatFormatting.GRAY));
        PieceType type = piece(stack);
        tooltip.add(Component.translatable("survivorauth.build.tooltip.cost", type.cost(tier), BuildMaterials.name(tier),
                type.steps(tier)).withStyle(ChatFormatting.DARK_AQUA));
    }

    private void cycle(Player player, ItemStack stack) {
        int next = (piece(stack).ordinal() + 1) % PieceType.values().length;
        stack.set(BuildRegistry.SELECTION.get(), next);
        player.displayClientMessage(Component.translatable("survivorauth.build.piece_changed",
                pieceName(PieceType.values()[next])), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) cycle(player, stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level level = context.getLevel();

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) cycle(player, context.getItemInHand());
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        BlockPos clicked = context.getClickedPos();
        BlockState clickedState = level.getBlockState(clicked);
        BlockPos target = clickedState.canBeReplaced() ? clicked : clicked.relative(context.getClickedFace());
        return BuildActions.placeFrame(player, level, target, context.getHorizontalDirection(),
                piece(context.getItemInHand()), tier);
    }
}
