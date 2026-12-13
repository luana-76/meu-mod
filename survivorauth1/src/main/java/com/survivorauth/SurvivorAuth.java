package com.survivorauth;

import com.survivorauth.build.BuildRegistry;
import com.survivorauth.build.TaczBridge;
import com.survivorauth.config.BuildConfig;
import com.survivorauth.config.ClientConfig;
import com.survivorauth.config.GardenConfig;
import com.survivorauth.config.SeasonConfig;
import com.survivorauth.config.ServerConfig;
import com.survivorauth.craft.CraftRegistry;
import com.survivorauth.garden.GardenRegistry;
import com.survivorauth.item.ModArmorMaterials;
import com.survivorauth.item.ModItems;
import com.survivorauth.net.NetworkSetup;
import com.survivorauth.soldier.SoldierRegistry;
import com.survivorauth.veiculo.VeiculoRegistry;
import com.survivorauth.vip.VipItems;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(SurvivorAuth.MODID)
public class SurvivorAuth {
    public static final String MODID = "survivorauth";

    public SurvivorAuth(IEventBus modBus, ModContainer container) {
        // world/serverconfig/survivorauth-server.toml
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        // config/survivorauth-client.toml (cores e efeitos da tela)
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        // world/serverconfig/survivorauth-garden.toml (regras do plantio estilo DayZ)
        container.registerConfig(ModConfig.Type.SERVER, GardenConfig.SPEC, "survivorauth-garden.toml");
        // world/serverconfig/survivorauth-build.toml (regras da construção estilo Rust/DayZ)
        container.registerConfig(ModConfig.Type.SERVER, BuildConfig.SPEC, "survivorauth-build.toml");
        // world/serverconfig/survivorauth-seasons.toml (integração opcional com o Serene Seasons)
        container.registerConfig(ModConfig.Type.SERVER, SeasonConfig.SPEC, "survivorauth-seasons.toml");

        // roupas VIP vestíveis (capacete, colete, calça, máscara, manto)
        ModArmorMaterials.MATERIALS.register(modBus);
        ModItems.ITEMS.register(modBus);
        modBus.addListener(ModItems::addToCreativeTab);

        // plantio e colheita estilo DayZ (canteiro, sementes, frutos, adubo, água, spray)
        GardenRegistry.COMPONENTS.register(modBus);
        GardenRegistry.BLOCKS.register(modBus);
        GardenRegistry.ITEMS.register(modBus);
        GardenRegistry.BLOCK_ENTITIES.register(modBus);
        GardenRegistry.TABS.register(modBus);

        // construção estilo Rust/DayZ (fundação, parede, porta, teto; martelo, plantas, estabilidade e dano)
        BuildRegistry.COMPONENTS.register(modBus);
        BuildRegistry.BLOCKS.register(modBus);
        BuildRegistry.ITEMS.register(modBus);
        BuildRegistry.BLOCK_ENTITIES.register(modBus);
        BuildRegistry.TABS.register(modBus);
        TaczBridge.init();

        // craft evolutivo estilo DayZ (combinar os itens das duas mãos)
        CraftRegistry.ITEMS.register(modBus);
        CraftRegistry.TABS.register(modBus);

        // itens exclusivos de VIP (/vip kit)
        VipItems.ITEMS.register(modBus);
        VipItems.TABS.register(modBus);

        // peças de carro estilo DayZ (vela, bateria, radiador) para o Ultimate Car Mod
        VeiculoRegistry.ITEMS.register(modBus);
        VeiculoRegistry.TABS.register(modBus);

        // aldeões soldados
        SoldierRegistry.ENTITIES.register(modBus);
        SoldierRegistry.ITEMS.register(modBus);
        modBus.addListener(SoldierRegistry::addAttributes);
        modBus.addListener(SoldierRegistry::addToCreativeTab);

        modBus.addListener(NetworkSetup::register);
    }
}
