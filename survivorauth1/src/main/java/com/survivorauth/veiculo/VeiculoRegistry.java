package com.survivorauth.veiculo;

import com.survivorauth.SurvivorAuth;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Peças avulsas estilo DayZ que se encaixam nos carros do Ultimate Car Mod.
 * A barra de durabilidade mostra o estado: carga na bateria, integridade no radiador.
 */
public final class VeiculoRegistry {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SurvivorAuth.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SurvivorAuth.MODID);

    /** Carga máxima, igual à bateria interna do carro do UCM. */
    public static final int BATTERY_MAX = 1000;
    public static final int RADIATOR_MAX = 100;

    public static final DeferredItem<Item> SPARK_PLUG =
            ITEMS.registerSimpleItem("vela_ignicao", new Item.Properties().stacksTo(4));
    public static final DeferredItem<Item> BATTERY =
            ITEMS.registerSimpleItem("bateria_carro", new Item.Properties().stacksTo(1).durability(BATTERY_MAX));
    public static final DeferredItem<Item> RADIATOR =
            ITEMS.registerSimpleItem("radiador", new Item.Properties().stacksTo(1).durability(RADIATOR_MAX));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("veiculos", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.survivorauth.veiculos"))
                    .icon(() -> new ItemStack(SPARK_PLUG.get()))
                    .displayItems((params, output) -> {
                        output.accept(SPARK_PLUG.get());
                        output.accept(BATTERY.get());
                        output.accept(RADIATOR.get());
                    })
                    .build());

    /** Carga guardada no item (a durabilidade restante). */
    public static int charge(ItemStack battery) {
        return battery.getMaxDamage() - battery.getDamageValue();
    }

    public static ItemStack batteryWithCharge(int charge) {
        ItemStack stack = new ItemStack(BATTERY.get());
        stack.setDamageValue(Math.max(0, BATTERY_MAX - charge));
        return stack;
    }

    public static ItemStack radiatorWithHealth(int health) {
        ItemStack stack = new ItemStack(RADIATOR.get());
        stack.setDamageValue(Math.max(0, RADIATOR_MAX - health));
        return stack;
    }

    private VeiculoRegistry() {}
}
