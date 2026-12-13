package com.survivorauth.build;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Materiais das peças: qualquer tábua (madeira) ou barra de ferro (metal). */
public final class BuildMaterials {
    public static final TagKey<Item> WOOD = ItemTags.PLANKS;
    public static final TagKey<Item> METAL = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/iron"));

    public static TagKey<Item> tag(BuildTier tier) {
        return tier == BuildTier.METAL ? METAL : WOOD;
    }

    /** Item que cai ao demolir/destruir (o material "padrão" do nível). */
    public static Item dropItem(BuildTier tier) {
        return tier == BuildTier.METAL ? Items.IRON_INGOT : Items.OAK_PLANKS;
    }

    public static Component name(BuildTier tier) {
        return Component.translatable("survivorauth.build.material." + tier.getSerializedName());
    }

    public static int count(Player player, BuildTier tier) {
        Inventory inv = player.getInventory();
        TagKey<Item> tag = tag(tier);
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.is(tag)) total += stack.getCount();
        }
        return total;
    }

    /** Tira {@code amount} materiais do inventário. Chame count() antes. */
    public static void consume(Player player, BuildTier tier, int amount) {
        Inventory inv = player.getInventory();
        TagKey<Item> tag = tag(tier);
        int left = amount;
        for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty() || !stack.is(tag)) continue;
            int take = Math.min(left, stack.getCount());
            stack.shrink(take);
            left -= take;
        }
        inv.setChanged();
    }

    private BuildMaterials() {}
}
