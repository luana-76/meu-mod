package com.survivorauth.craft;

import java.util.List;

import com.survivorauth.SurvivorAuth;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Materiais e armas improvisadas do craft evolutivo estilo DayZ.
 *
 * Para criar um item novo: registre aqui, adicione textures/item/<id>.png, models/item/<id>.json,
 * o nome (item.survivorauth.<id>) e a dica (survivorauth.craft.tip.<id>) em lang/*.json.
 */
public final class CraftRegistry {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SurvivorAuth.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SurvivorAuth.MODID);

    // ------------------------------------------------------------------ materiais

    public static final DeferredItem<MaterialItem> STONE = material("pedra");
    public static final DeferredItem<MaterialItem> LONG_STICK = material("graveto_longo");
    public static final DeferredItem<MaterialItem> SHARP_STICK = material("graveto_afiado");
    public static final DeferredItem<MaterialItem> RAGS = material("trapos");
    public static final DeferredItem<MaterialItem> ROPE = material("corda");
    public static final DeferredItem<MaterialItem> TIED_HANDLE = material("cabo_amarrado");

    // peças RARAS de arma (só saem de loot) e a peça montada. Craft difícil da AK-47 e da M4A1 (TaCZ).
    public static final DeferredItem<MaterialItem> GUN_BARREL = material("cano_arma");
    public static final DeferredItem<MaterialItem> GUN_MECHANISM = material("mecanismo_arma");
    public static final DeferredItem<MaterialItem> STOCK_WOOD = material("coronha_madeira");
    public static final DeferredItem<MaterialItem> STOCK_TACTICAL = material("coronha_tatica");
    public static final DeferredItem<MaterialItem> GUN_FRAME = material("conjunto_arma");

    // ------------------------------------------------------------------ armas improvisadas

    public static final DeferredItem<ImprovisedWeapon> STONE_KNIFE = weapon("faca_pedra", 40, 2, -2.0F);
    public static final DeferredItem<ImprovisedWeapon> WOOD_SPEAR = weapon("lanca_madeira", 50, 3, -2.8F);
    public static final DeferredItem<ImprovisedWeapon> KNIFE_SPEAR = weapon("lanca_faca", 90, 5, -2.8F);

    // ------------------------------------------------------------------ aba do criativo

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("craft", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.survivorauth.craft"))
                    .icon(() -> new ItemStack(STONE_KNIFE.get()))
                    .displayItems((params, output) -> {
                        for (DeferredItem<? extends Item> item : List.of(STONE, LONG_STICK, SHARP_STICK, RAGS, ROPE,
                                TIED_HANDLE, GUN_BARREL, GUN_MECHANISM, STOCK_WOOD, STOCK_TACTICAL, GUN_FRAME,
                                STONE_KNIFE, WOOD_SPEAR, KNIFE_SPEAR)) {
                            output.accept(item.get());
                        }
                    })
                    .build());

    private static DeferredItem<MaterialItem> material(String id) {
        return ITEMS.registerItem(id, p -> new MaterialItem(p, id), new Item.Properties());
    }

    private static DeferredItem<ImprovisedWeapon> weapon(String id, int durability, int damage, float speed) {
        return ITEMS.registerItem(id, p -> new ImprovisedWeapon(p, id), new Item.Properties()
                .durability(durability)
                .attributes(SwordItem.createAttributes(Tiers.WOOD, damage, speed)));
    }

    private CraftRegistry() {}
}
