package com.survivorauth.build;

import com.mojang.serialization.Codec;
import com.survivorauth.SurvivorAuth;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registro do sistema de construção estilo Rust/DayZ: quatro peças (fundação, parede, porta, teto),
 * o martelo, as plantas de madeira e de metal e a aba do criativo.
 *
 * Para mudar um item: o id é o nome do arquivo em textures/item/ e models/item/, e o nome fica em lang/*.json
 * (item.survivorauth.<id>). As peças usam textures/block/build/<peça>_<material>_<estágio>.png.
 */
public final class BuildRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SurvivorAuth.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SurvivorAuth.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, SurvivorAuth.MODID);
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, SurvivorAuth.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SurvivorAuth.MODID);

    // ------------------------------------------------------------------ componente

    /** Seleção guardada no item: modo do martelo (0 construir/reparar, 1 melhorar, 2 demolir) ou peça da planta. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SELECTION =
            COMPONENTS.register("build_selection", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    // ------------------------------------------------------------------ peças

    /**
     * Dureza alta (não quebra na mão) e resistência a explosão baixa de propósito: assim a explosão enxerga a peça
     * e o BuildDamage converte o estrago em dano na vida dela, em vez de explodir o bloco inteiro.
     */
    private static BlockBehaviour.Properties base() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(10.0F, 6.0F)
                .sound(SoundType.WOOD)
                .pushReaction(PushReaction.BLOCK);
    }

    public static final DeferredBlock<BuildPieceBlock> FOUNDATION = BLOCKS.registerBlock("build_fundacao",
            p -> new BuildPieceBlock(p, PieceType.FOUNDATION), base());
    public static final DeferredBlock<BuildPieceBlock> WALL = BLOCKS.registerBlock("build_parede",
            p -> new BuildPieceBlock(p, PieceType.WALL), base());
    public static final DeferredBlock<BuildDoorBlock> DOOR = BLOCKS.registerBlock("build_porta",
            BuildDoorBlock::new, base().noOcclusion());
    public static final DeferredBlock<BuildPieceBlock> ROOF = BLOCKS.registerBlock("build_teto",
            p -> new BuildPieceBlock(p, PieceType.ROOF), base());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuildPieceBlockEntity>> PIECE_BE =
            BLOCK_ENTITIES.register("build_piece", () ->
                    BlockEntityType.Builder.of(BuildPieceBlockEntity::new,
                            FOUNDATION.get(), WALL.get(), DOOR.get(), ROOF.get()).build(null));

    public static Block block(PieceType type) {
        return switch (type) {
            case FOUNDATION -> FOUNDATION.get();
            case WALL -> WALL.get();
            case DOOR -> DOOR.get();
            case ROOF -> ROOF.get();
        };
    }

    // ------------------------------------------------------------------ itens

    public static final DeferredItem<HammerItem> HAMMER = ITEMS.registerItem("martelo_construcao",
            HammerItem::new, new Item.Properties().stacksTo(1).durability(500));
    public static final DeferredItem<BlueprintItem> BLUEPRINT_WOOD = ITEMS.registerItem("planta_madeira",
            p -> new BlueprintItem(p, BuildTier.WOOD), new Item.Properties().stacksTo(1));
    public static final DeferredItem<BlueprintItem> BLUEPRINT_METAL = ITEMS.registerItem("planta_metal",
            p -> new BlueprintItem(p, BuildTier.METAL), new Item.Properties().stacksTo(1));

    // ------------------------------------------------------------------ aba do criativo

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("build", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.survivorauth.build"))
                    .icon(() -> new ItemStack(HAMMER.get()))
                    .displayItems((params, output) -> {
                        output.accept(HAMMER.get());
                        output.accept(BLUEPRINT_WOOD.get());
                        output.accept(BLUEPRINT_METAL.get());
                    })
                    .build());

    private BuildRegistry() {}
}
