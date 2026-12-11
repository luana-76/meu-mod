package com.survivorauth.craft;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Material de craft: mostra na dica com o que ele combina. */
public class MaterialItem extends Item {
    private final String id;

    public MaterialItem(Properties properties, String id) {
        super(properties);
        this.id = id;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("survivorauth.craft.tip." + id).withStyle(ChatFormatting.GRAY));
    }
}
