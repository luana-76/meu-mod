package com.survivorauth.item;

import java.util.List;
import java.util.Set;

import com.survivorauth.SurvivorAuth;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;

/**
 * Ids das roupas de clima. As de FROIO esquentam o jogador e as de CALOR refrescam; quem faz esse efeito
 * é o datapack (data/zs/function/clima/roupas.mcfunction), que lê estes mesmos ids.
 *
 * Esta classe não toca em ModItems de propósito (ModItems é que usa estas constantes ao registrar).
 */
public final class ClimateClothes {
    public static final String COLD_HAT = "frio_gorro_la";
    public static final String COLD_COAT = "frio_casaco_pele";
    public static final String COLD_PANTS = "frio_calca_forrada";
    public static final String COLD_BOOTS = "frio_botas_neve";

    public static final String HOT_HAT = "calor_chapeu_leve";
    public static final String HOT_TUNIC = "calor_tunica_fresca";
    public static final String HOT_PANTS = "calor_calca_leve";
    public static final String HOT_SANDALS = "calor_sandalias";

    public static final List<String> COLD = List.of(COLD_HAT, COLD_COAT, COLD_PANTS, COLD_BOOTS);
    public static final List<String> HOT = List.of(HOT_HAT, HOT_TUNIC, HOT_PANTS, HOT_SANDALS);

    private static final Set<String> ALL = Set.copyOf(java.util.stream.Stream.concat(COLD.stream(), HOT.stream()).toList());

    /** Mesmas tags de bioma que o datapack usa para o frio e o calor (data/zs/tags/worldgen/biome). */
    public static final TagKey<Biome> COLD_BIOMES =
            TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("zs", "frio"));
    public static final TagKey<Biome> HOT_BIOMES =
            TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("zs", "quente"));

    /** true se o item é uma das 8 roupas de clima. */
    public static boolean is(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return SurvivorAuth.MODID.equals(key.getNamespace()) && ALL.contains(key.getPath());
    }

    private ClimateClothes() {}
}
