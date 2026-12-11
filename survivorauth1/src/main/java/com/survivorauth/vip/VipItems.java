package com.survivorauth.vip;

import java.util.List;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.item.ModArmorMaterials;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Itens exclusivos de VIP: não são craftados nem vendidos na loja, só saem do /vip kit.
 * Para criar outro: registre aqui, ponha em KIT, e adicione textura, modelo e nome.
 */
public final class VipItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SurvivorAuth.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SurvivorAuth.MODID);

    public static final DeferredItem<VipArmorItem> BANDANA = wearable(
            "vip_bandana_bronze", "vip_bandana_bronze", VipRank.BRONZE, ArmorItem.Type.HELMET);
    public static final DeferredItem<VipArmorItem> BACKPACK = wearable(
            "vip_mochila_prata", "vip_mochila_prata", VipRank.PRATA, ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<VipArmorItem> TACTICAL_HELMET = wearable(
            "vip_capacete_tatico", "vip_tatico", VipRank.OURO, ArmorItem.Type.HELMET);
    public static final DeferredItem<VipArmorItem> TACTICAL_VEST = wearable(
            "vip_colete_tatico", "vip_tatico", VipRank.OURO, ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<VipCanteen> CANTEEN = ITEMS.registerItem("vip_cantil_platina",
            p -> new VipCanteen(VipRank.PLATINA, p, 800),
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<VipArmorItem> CAMO_HELMET = wearable(
            "vip_capacete_camuflado", "vip_camuflado", VipRank.DIAMANTE, ArmorItem.Type.HELMET);
    public static final DeferredItem<VipArmorItem> CAMO_JACKET = wearable(
            "vip_jaqueta_camuflada", "vip_camuflado", VipRank.DIAMANTE, ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<VipArmorItem> CAMO_PANTS = wearable(
            "vip_calca_camuflada", "vip_camuflado", VipRank.DIAMANTE, ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<VipArmorItem> CAMO_BOOTS = wearable(
            "vip_botas_camufladas", "vip_camuflado", VipRank.DIAMANTE, ArmorItem.Type.BOOTS);

    /** O que o /vip kit entrega (filtrado pelo nível do jogador). Os curativos do Platina estão em VipCommands. */
    public static final List<DeferredItem<? extends Item>> KIT = List.of(BANDANA, BACKPACK, TACTICAL_HELMET,
            TACTICAL_VEST, CANTEEN, CAMO_HELMET, CAMO_JACKET, CAMO_PANTS, CAMO_BOOTS);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("vip", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.survivorauth.vip"))
                    .icon(() -> new ItemStack(CAMO_HELMET.get()))
                    .displayItems((params, output) -> {
                        for (DeferredItem<? extends Item> item : KIT) output.accept(item.get());
                    })
                    .build());

    /** Roupa só de visual: não protege (nível -1) e não quebra. */
    private static DeferredItem<VipArmorItem> wearable(String id, String materialName, VipRank rank,
                                                       ArmorItem.Type type) {
        Holder<ArmorMaterial> material = ModArmorMaterials.get(materialName, -1);
        return ITEMS.registerItem(id, p -> new VipArmorItem(rank, material, type, p),
                new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
                        .component(DataComponents.UNBREAKABLE, new Unbreakable(false)));
    }

    private VipItems() {}
}
