package com.survivorauth.garden;

import java.util.List;

import com.mojang.serialization.Codec;
import com.survivorauth.SurvivorAuth;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registro do plantio estilo DayZ: bloco do canteiro, sementes, frutos, adubos, recipientes de água e spray.
 *
 * Para mudar um item: o id é o nome do arquivo em textures/item/ e models/item/, e o nome fica em lang/*.json
 * (item.survivorauth.<id>).
 */
public final class GardenRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SurvivorAuth.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SurvivorAuth.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, SurvivorAuth.MODID);
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, SurvivorAuth.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SurvivorAuth.MODID);

    // ------------------------------------------------------------------ componente

    /** Quantidade guardada no item (mL de água, % de cal, doses de spray). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> QUANTITY =
            COMPONENTS.register("quantity", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    // ------------------------------------------------------------------ bloco

    public static final DeferredBlock<GardenSlotBlock> GARDEN_SLOT = BLOCKS.registerBlock("garden_slot",
            GardenSlotBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6F).sound(SoundType.GRAVEL));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GardenSlotBlockEntity>> GARDEN_SLOT_BE =
            BLOCK_ENTITIES.register("garden_slot", () ->
                    BlockEntityType.Builder.of(GardenSlotBlockEntity::new, GARDEN_SLOT.get()).build(null));

    public static final DeferredItem<BlockItem> GARDEN_SLOT_ITEM = ITEMS.registerSimpleBlockItem("garden_slot", GARDEN_SLOT);

    // ------------------------------------------------------------------ sementes (a batata é plantada inteira)

    public static final DeferredItem<Item> SEED_TOMATO = ITEMS.registerSimpleItem("semente_tomate", new Item.Properties());
    public static final DeferredItem<Item> SEED_ZUCCHINI = ITEMS.registerSimpleItem("semente_abobrinha", new Item.Properties());
    public static final DeferredItem<Item> SEED_PEPPER = ITEMS.registerSimpleItem("semente_pimentao", new Item.Properties());
    public static final DeferredItem<Item> SEED_PUMPKIN = ITEMS.registerSimpleItem("semente_abobora", new Item.Properties());

    // ------------------------------------------------------------------ frutos

    public static final DeferredItem<Item> TOMATO = ITEMS.registerSimpleItem("tomate", new Item.Properties().food(food(2, 0.3F)));
    public static final DeferredItem<Item> ZUCCHINI = ITEMS.registerSimpleItem("abobrinha", new Item.Properties().food(food(3, 0.3F)));
    public static final DeferredItem<Item> PEPPER = ITEMS.registerSimpleItem("pimentao_verde", new Item.Properties().food(food(2, 0.3F)));
    /** A abóbora inteira não se come: tem que ser fatiada (regra do DayZ). */
    public static final DeferredItem<Item> PUMPKIN = ITEMS.registerSimpleItem("abobora", new Item.Properties());
    public static final DeferredItem<Item> PUMPKIN_SLICE = ITEMS.registerSimpleItem("fatia_abobora", new Item.Properties().food(food(3, 0.4F)));

    // ------------------------------------------------------------------ adubo, água e spray

    public static final DeferredItem<Item> PLANT_MATERIAL = ITEMS.registerSimpleItem("materia_vegetal", new Item.Properties());

    /** Saco de cal: 100%, cada canteiro gasta 5% (um saco aduba 20 canteiros). */
    public static final DeferredItem<QuantityItem> LIME = ITEMS.registerItem("cal_jardim",
            p -> new QuantityItem(p, QuantityItem.Kind.LIME, 100, 100), new Item.Properties().stacksTo(1));

    /** Capacidades da wiki do DayZ: garrafa PET 5 usos, cantil 4, panela 10, galão 100 (1 uso = 200 mL). */
    public static final DeferredItem<QuantityItem> PET_BOTTLE = ITEMS.registerItem("garrafa_pet",
            p -> new QuantityItem(p, QuantityItem.Kind.WATER, 1000, 0), new Item.Properties().stacksTo(1));
    public static final DeferredItem<QuantityItem> CANTEEN = ITEMS.registerItem("cantil",
            p -> new QuantityItem(p, QuantityItem.Kind.WATER, 800, 0), new Item.Properties().stacksTo(1));
    public static final DeferredItem<QuantityItem> POT = ITEMS.registerItem("panela",
            p -> new QuantityItem(p, QuantityItem.Kind.WATER, 2000, 0), new Item.Properties().stacksTo(1));
    public static final DeferredItem<QuantityItem> JERRYCAN = ITEMS.registerItem("galao",
            p -> new QuantityItem(p, QuantityItem.Kind.WATER, 20000, 0), new Item.Properties().stacksTo(1));

    /** Spray desinfetante diluído: 1 dose por canteiro. */
    public static final int SPRAY_DOSES = 20;
    public static final DeferredItem<QuantityItem> SPRAY = ITEMS.registerItem("spray_desinfetante",
            p -> new QuantityItem(p, QuantityItem.Kind.SPRAY, SPRAY_DOSES, SPRAY_DOSES), new Item.Properties().stacksTo(1));

    // ------------------------------------------------------------------ aba do criativo

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("garden", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.survivorauth.garden"))
                    .icon(() -> new ItemStack(TOMATO.get()))
                    .displayItems((params, output) -> {
                        output.accept(GARDEN_SLOT_ITEM.get());
                        output.accept(SEED_TOMATO.get());
                        output.accept(SEED_ZUCCHINI.get());
                        output.accept(SEED_PEPPER.get());
                        output.accept(SEED_PUMPKIN.get());
                        output.accept(Items.POTATO);
                        output.accept(TOMATO.get());
                        output.accept(ZUCCHINI.get());
                        output.accept(PEPPER.get());
                        output.accept(PUMPKIN.get());
                        output.accept(PUMPKIN_SLICE.get());
                        output.accept(PLANT_MATERIAL.get());
                        output.accept(LIME.get().stackWith(100));
                        for (DeferredItem<QuantityItem> water : List.of(PET_BOTTLE, CANTEEN, POT, JERRYCAN)) {
                            QuantityItem item = water.get();
                            output.accept(item.stackWith(0));
                            output.accept(item.stackWith(item.capacity()));
                        }
                        output.accept(SPRAY.get().stackWith(SPRAY_DOSES));
                    })
                    .build());

    // ------------------------------------------------------------------ ajudantes

    private static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }

    /** Cultura que esta semente planta, ou null se o item não é semente. A batata é a "semente" dela mesma. */
    public static Crop cropOfSeed(ItemStack stack) {
        if (stack.is(SEED_TOMATO.get())) return Crop.TOMATO;
        if (stack.is(SEED_ZUCCHINI.get())) return Crop.ZUCCHINI;
        if (stack.is(SEED_PEPPER.get())) return Crop.PEPPER;
        if (stack.is(SEED_PUMPKIN.get())) return Crop.PUMPKIN;
        if (stack.is(Items.POTATO)) return Crop.POTATO;
        return null;
    }

    public static Item seedOf(Crop crop) {
        return switch (crop) {
            case TOMATO -> SEED_TOMATO.get();
            case ZUCCHINI -> SEED_ZUCCHINI.get();
            case PEPPER -> SEED_PEPPER.get();
            case PUMPKIN -> SEED_PUMPKIN.get();
            case POTATO, NONE -> Items.POTATO;
        };
    }

    public static Item fruitOf(Crop crop) {
        return switch (crop) {
            case TOMATO -> TOMATO.get();
            case ZUCCHINI -> ZUCCHINI.get();
            case PEPPER -> PEPPER.get();
            case PUMPKIN -> PUMPKIN.get();
            case POTATO, NONE -> Items.POTATO;
        };
    }

    /** Cultura que este fruto cortado com lâmina dá sementes, ou null. */
    public static Crop cropOfCuttable(ItemStack stack) {
        if (stack.is(TOMATO.get())) return Crop.TOMATO;
        if (stack.is(ZUCCHINI.get())) return Crop.ZUCCHINI;
        if (stack.is(PEPPER.get())) return Crop.PEPPER;
        if (stack.is(PUMPKIN.get())) return Crop.PUMPKIN;
        return null;
    }

    private GardenRegistry() {}
}
