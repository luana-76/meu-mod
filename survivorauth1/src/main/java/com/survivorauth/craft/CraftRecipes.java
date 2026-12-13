package com.survivorauth.craft;

import static com.survivorauth.craft.CraftIngredient.any;
import static com.survivorauth.craft.CraftIngredient.blade;
import static com.survivorauth.craft.CraftIngredient.of;
import static com.survivorauth.craft.CraftIngredient.water;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;

/**
 * TODAS as receitas ficam aqui. Para criar ou mudar uma, é uma linha:
 *   new CraftRecipe(id, ingrediente de uma mão, ingrediente da outra, resultado, segundos)
 * e o nome em lang/*.json (survivorauth.craft.recipe.<id>). A ordem das mãos não importa.
 * Não repita a mesma dupla de ingredientes em duas receitas: só a primeira funcionaria.
 */
public final class CraftRecipes {

    public static final List<CraftRecipe> ALL = List.of(
            // nível 1: do que se acha no chão
            new CraftRecipe("faca_pedra", of(CraftRegistry.STONE, 1), of(CraftRegistry.STONE, 1),
                    () -> new ItemStack(CraftRegistry.STONE_KNIFE.get()), 5),
            new CraftRecipe("trapos", blade(), any(s -> s.is(ItemTags.WOOL), 1),
                    () -> new ItemStack(CraftRegistry.RAGS.get(), 4), 4),
            new CraftRecipe("trapos_couro", blade(), any(s -> s.is(Items.LEATHER_HELMET)
                    || s.is(Items.LEATHER_CHESTPLATE) || s.is(Items.LEATHER_LEGGINGS) || s.is(Items.LEATHER_BOOTS), 1),
                    () -> new ItemStack(CraftRegistry.RAGS.get(), 3), 4),
            new CraftRecipe("graveto_afiado", blade(), of(Items.STICK, 1),
                    () -> new ItemStack(CraftRegistry.SHARP_STICK.get()), 3),

            // nível 2: trapos, água e gravetos
            new CraftRecipe("corda", of(CraftRegistry.RAGS, 3), of(CraftRegistry.RAGS, 3),
                    () -> new ItemStack(CraftRegistry.ROPE.get()), 8),
            new CraftRecipe("curativo", of(CraftRegistry.RAGS, 2), water(200),
                    () -> new ItemStack(Items.CARROT_ON_A_STICK), 6), // o datapack zs dá o nome e o efeito
            new CraftRecipe("tala", of(CraftRegistry.RAGS, 2), of(Items.STICK, 3),
                    CraftRecipes::splint, 6),
            new CraftRecipe("fogueira", of(Items.PAPER, 2), of(Items.STICK, 4),
                    () -> new ItemStack(Items.CAMPFIRE), 8),
            new CraftRecipe("flecha", of(CraftRegistry.SHARP_STICK, 1), of(Items.FEATHER, 1),
                    () -> new ItemStack(Items.ARROW, 2), 3),

            // nível 3: graveto longo
            new CraftRecipe("lanca_madeira", blade(), of(CraftRegistry.LONG_STICK, 1),
                    () -> new ItemStack(CraftRegistry.WOOD_SPEAR.get()), 6),
            new CraftRecipe("cabo_amarrado", of(CraftRegistry.LONG_STICK, 1), of(CraftRegistry.ROPE, 1),
                    () -> new ItemStack(CraftRegistry.TIED_HANDLE.get()), 6),

            // nível 4: evolução do que já foi feito
            new CraftRecipe("machado", of(CraftRegistry.TIED_HANDLE, 1), of(CraftRegistry.STONE, 2),
                    () -> new ItemStack(Items.STONE_AXE), 10),
            new CraftRecipe("arco", of(CraftRegistry.TIED_HANDLE, 1), of(CraftRegistry.ROPE, 1),
                    CraftRecipes::improvisedBow, 12),
            new CraftRecipe("lanca_faca", of(CraftRegistry.WOOD_SPEAR, 1), of(CraftRegistry.STONE_KNIFE, 1),
                    () -> new ItemStack(CraftRegistry.KNIFE_SPEAR.get()), 8),

            // nível 5 (difícil): armas TaCZ. Cada arma gasta 3 peças raras, que só saem de loot:
            // cano + mecanismo = conjunto; conjunto + coronha = arma (vazia, sem munição).
            new CraftRecipe("conjunto_arma", of(CraftRegistry.GUN_BARREL, 1), of(CraftRegistry.GUN_MECHANISM, 1),
                    () -> new ItemStack(CraftRegistry.GUN_FRAME.get()), 20),
            new CraftRecipe("ak47", of(CraftRegistry.GUN_FRAME, 1), of(CraftRegistry.STOCK_WOOD, 1),
                    () -> taczGun("tacz:ak47"), 40),
            new CraftRecipe("m4a1", of(CraftRegistry.GUN_FRAME, 1), of(CraftRegistry.STOCK_TACTICAL, 1),
                    () -> taczGun("tacz:m4a1"), 40));

    /**
     * Arma do TaCZ sem munição (mesmo formato do kit inicial do datapack). Se o TaCZ não estiver instalado
     * devolve um item vazio, e o craft não é feito (ver CraftEvents.craft).
     */
    private static ItemStack taczGun(String gunId) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse("tacz:modern_kinetic_gun"));
        if (item == Items.AIR) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(item);
        CompoundTag tag = new CompoundTag();
        tag.putString("GunId", gunId);
        tag.putString("GunFireMode", "AUTO");
        tag.putInt("GunCurrentAmmoCount", 0);
        tag.putByte("HasBulletInBarrel", (byte) 0);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    /** A mesma tala que o datapack zs faz na mesa (data/zs/recipe/tala.json). */
    private static ItemStack splint() {
        ItemStack stack = new ItemStack(Items.WARPED_FUNGUS_ON_A_STICK);
        stack.set(DataComponents.CUSTOM_NAME, plain("Tala", ChatFormatting.WHITE));
        stack.set(DataComponents.LORE,
                new ItemLore(List.of(plain("Clique direito para imobilizar a perna ou o braço", ChatFormatting.GRAY))));
        CompoundTag tag = new CompoundTag();
        tag.putString("zs_item", "tala");
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(2));
        return stack;
    }

    private static ItemStack improvisedBow() {
        ItemStack stack = new ItemStack(Items.BOW);
        stack.set(DataComponents.MAX_DAMAGE, 96); // quebra bem antes de um arco normal
        stack.set(DataComponents.CUSTOM_NAME, plain("Arco Improvisado", ChatFormatting.WHITE));
        return stack;
    }

    private static Component plain(String text, ChatFormatting color) {
        return Component.literal(text).withStyle(style -> style.withColor(color).withItalic(false));
    }

    public record CraftRecipe(String id, CraftIngredient first, CraftIngredient second,
                              Supplier<ItemStack> result, int seconds) {

        /** Os itens das mãos são os desta receita (a quantidade pode ainda não bastar). */
        public boolean fits(ItemStack main, ItemStack off) {
            return first.fits(main) && second.fits(off) || second.fits(main) && first.fits(off);
        }

        /** true: o primeiro ingrediente está na mão principal e o segundo na outra, em quantidade suficiente. */
        public boolean readyDirect(ItemStack main, ItemStack off) {
            return first.fits(main) && second.fits(off) && first.enough(main) && second.enough(off);
        }

        /** O mesmo, com as mãos trocadas. */
        public boolean readySwapped(ItemStack main, ItemStack off) {
            return second.fits(main) && first.fits(off) && second.enough(main) && first.enough(off);
        }

        public boolean ready(ItemStack main, ItemStack off) {
            return readyDirect(main, off) || readySwapped(main, off);
        }

        public Component displayName() {
            return Component.translatable("survivorauth.craft.recipe." + id);
        }
    }

    /** Receita das duas mãos, ou null. */
    public static CraftRecipe find(ItemStack main, ItemStack off) {
        for (CraftRecipe recipe : ALL) {
            if (recipe.fits(main, off)) return recipe;
        }
        return null;
    }

    private CraftRecipes() {}
}
