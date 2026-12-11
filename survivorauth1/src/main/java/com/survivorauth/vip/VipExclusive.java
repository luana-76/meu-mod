package com.survivorauth.vip;

import java.util.List;

import net.minecraft.network.chat.Component;

/** Marca um item que só pode ser usado por quem tem pelo menos este VIP. */
public interface VipExclusive {
    VipRank vipRank();

    static void addTooltip(VipRank rank, List<Component> tooltip) {
        tooltip.add(Component.literal("Exclusivo VIP " + rank.label).withStyle(rank.color));
    }
}
