package com.survivorauth.craft;

import java.util.function.Predicate;
import java.util.function.Supplier;

import com.survivorauth.garden.QuantityItem;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * O que precisa estar em UMA das mãos.
 *
 * @param matches que itens servem
 * @param count   quantos são gastos (0 = é ferramenta: não é gasta, só perde 1 de durabilidade)
 * @param waterMl água tirada do recipiente (o recipiente não é gasto)
 */
public record CraftIngredient(Predicate<ItemStack> matches, int count, int waterMl) {

    public static CraftIngredient of(Supplier<? extends Item> item, int count) {
        return new CraftIngredient(s -> s.is(item.get()), count, 0);
    }

    public static CraftIngredient of(Item item, int count) {
        return new CraftIngredient(s -> s.is(item), count, 0);
    }

    public static CraftIngredient any(Predicate<ItemStack> matches, int count) {
        return new CraftIngredient(matches, count, 0);
    }

    public static CraftIngredient blade() {
        return new CraftIngredient(CraftIngredient::isBlade, 0, 0);
    }

    public static CraftIngredient water(int ml) {
        return new CraftIngredient(
                s -> s.getItem() instanceof QuantityItem q && q.kind() == QuantityItem.Kind.WATER, 0, ml);
    }

    public static boolean isBlade(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(Items.SHEARS)
                || stack.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "tools/knives")))
                || stack.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath("farmersdelight", "tools/knives")));
    }

    public boolean fits(ItemStack stack) {
        return !stack.isEmpty() && matches.test(stack);
    }

    public boolean enough(ItemStack stack) {
        if (stack.getCount() < count) return false;
        if (waterMl > 0) return stack.getItem() instanceof QuantityItem q && q.get(stack) >= waterMl;
        return true;
    }

    public boolean isTool() {
        return count == 0 && waterMl == 0;
    }
}
