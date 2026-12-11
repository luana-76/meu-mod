package com.survivorauth.vip;

import net.minecraft.ChatFormatting;

/** Níveis de VIP, do menor para o maior. Quem tem um nível também ganha os itens dos níveis abaixo. */
public enum VipRank {
    BRONZE("bronze", "Bronze", ChatFormatting.GOLD),
    PRATA("prata", "Prata", ChatFormatting.GRAY),
    OURO("ouro", "Ouro", ChatFormatting.YELLOW),
    PLATINA("platina", "Platina", ChatFormatting.AQUA),
    DIAMANTE("diamante", "Diamante", ChatFormatting.BLUE);

    public final String id;
    public final String label;
    public final ChatFormatting color;

    VipRank(String id, String label, ChatFormatting color) {
        this.id = id;
        this.label = label;
        this.color = color;
    }

    public static VipRank byId(String id) {
        for (VipRank rank : values()) {
            if (rank.id.equalsIgnoreCase(id)) return rank;
        }
        return null;
    }
}
