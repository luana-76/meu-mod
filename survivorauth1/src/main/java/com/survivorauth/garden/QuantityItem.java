package com.survivorauth.garden;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Item com uma quantidade guardada no próprio stack (componente "quantity"):
 * recipientes de água (mL), saco de cal (% do saco) e spray desinfetante (doses).
 */
public class QuantityItem extends Item {
    public enum Kind { WATER, LIME, SPRAY }

    private final Kind kind;
    private final int capacity;
    private final int defaultQuantity;

    public QuantityItem(Properties properties, Kind kind, int capacity, int defaultQuantity) {
        super(properties);
        this.kind = kind;
        this.capacity = capacity;
        this.defaultQuantity = defaultQuantity;
    }

    public Kind kind() { return kind; }
    public int capacity() { return capacity; }

    public int get(ItemStack stack) {
        return Math.max(0, Math.min(capacity, stack.getOrDefault(GardenRegistry.QUANTITY.get(), defaultQuantity)));
    }

    public void set(ItemStack stack, int quantity) {
        stack.set(GardenRegistry.QUANTITY.get(), Math.max(0, Math.min(capacity, quantity)));
    }

    public ItemStack stackWith(int quantity) {
        ItemStack stack = new ItemStack(this);
        set(stack, quantity);
        return stack;
    }

    // ------------------------------------------------------------------ barra e dica

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return kind == Kind.WATER || get(stack) < capacity;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * get(stack) / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return switch (kind) {
            case WATER -> 0x3F76E4;
            case LIME -> 0xE8E8E8;
            case SPRAY -> 0x6FD6C2;
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int qty = get(stack);
        switch (kind) {
            case WATER -> tooltip.add(Component.translatable("survivorauth.garden.tooltip.water", qty, capacity));
            case LIME -> tooltip.add(Component.translatable("survivorauth.garden.tooltip.lime", qty));
            case SPRAY -> tooltip.add(Component.translatable("survivorauth.garden.tooltip.spray", qty, capacity));
        }
    }

    // ------------------------------------------------------------------ encher em água

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (kind != Kind.WATER) return InteractionResultHolder.pass(stack);

        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(stack);

        BlockPos pos = hit.getBlockPos();
        if (!level.mayInteract(player, pos)) return InteractionResultHolder.pass(stack);
        if (!level.getFluidState(pos).is(FluidTags.WATER) || get(stack) >= capacity) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide) {
            set(stack, capacity);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
