package com.survivorauth.vip;

import java.util.List;

import com.survivorauth.garden.QuantityItem;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Cantil de platina: mesma capacidade do comum, vem cheio no kit. */
public class VipCanteen extends QuantityItem implements VipExclusive {
    private final VipRank rank;

    public VipCanteen(VipRank rank, Properties properties, int capacity) {
        super(properties, Kind.WATER, capacity, 0);
        this.rank = rank;
    }

    @Override
    public VipRank vipRank() { return rank; }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        VipExclusive.addTooltip(rank, tooltip);
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
