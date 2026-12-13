package com.survivorauth.build;

import java.util.List;

import net.minecraft.ChatFormatting;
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

/**
 * Martelo de construção. Botão direito (segurar repete) numa peça faz a ação do modo atual:
 *  0 = construir / reparar, 1 = melhorar para metal, 2 = demolir. Agachar + botão direito troca o modo.
 * A ação em si está em BuildActions (chamada pelo BuildPieceBlock).
 */
public class HammerItem extends Item {
    public static final int MODES = 3;

    public HammerItem(Properties properties) {
        super(properties);
    }

    public static int mode(ItemStack stack) {
        return Math.floorMod(stack.getOrDefault(BuildRegistry.SELECTION.get(), 0), MODES);
    }

    public static Component modeName(int mode) {
        return Component.translatable("survivorauth.build.mode." + switch (mode) {
            case 1 -> "upgrade";
            case 2 -> "demolish";
            default -> "build";
        });
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy()
                .append(Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY))
                .append(modeName(mode(stack)).copy().withStyle(ChatFormatting.YELLOW));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("survivorauth.build.tooltip.hammer1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("survivorauth.build.tooltip.hammer2").withStyle(ChatFormatting.GRAY));
    }

    private static void cycle(Player player, ItemStack stack) {
        int next = (mode(stack) + 1) % MODES;
        stack.set(BuildRegistry.SELECTION.get(), next);
        player.displayClientMessage(Component.translatable("survivorauth.build.mode_changed", modeName(next)), true);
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
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!context.getLevel().isClientSide) cycle(player, context.getItemInHand());
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
