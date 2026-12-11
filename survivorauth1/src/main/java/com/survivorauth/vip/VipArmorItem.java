package com.survivorauth.vip;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Peça de visual exclusiva. */
public class VipArmorItem extends ArmorItem implements VipExclusive {
    private final VipRank rank;

    public VipArmorItem(VipRank rank, Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
        this.rank = rank;
    }

    @Override
    public VipRank vipRank() { return rank; }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        VipExclusive.addTooltip(rank, tooltip);
    }
}
