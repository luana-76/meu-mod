package com.survivorauth;

import com.survivorauth.config.ClientConfig;
import com.survivorauth.config.GardenConfig;
import com.survivorauth.config.ServerConfig;
import com.survivorauth.craft.CraftRegistry;
import com.survivorauth.garden.GardenRegistry;
import com.survivorauth.item.ModArmorMaterials;
import com.survivorauth.item.ModItems;
import com.survivorauth.net.NetworkSetup;
import com.survivorauth.soldier.SoldierRegistry;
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

        // craft evolutivo estilo DayZ (combinar os itens das duas mãos)
        CraftRegistry.ITEMS.register(modBus);
        CraftRegistry.TABS.register(modBus);

        // itens exclusivos de VIP (/vip kit)
        VipItems.ITEMS.register(modBus);
        VipItems.TABS.register(modBus);

        // aldeões soldados
        SoldierRegistry.ENTITIES.register(modBus);
        SoldierRegistry.ITEMS.register(modBus);
        modBus.addListener(SoldierRegistry::addAttributes);
        modBus.addListener(SoldierRegistry::addToCreativeTab);

        modBus.addListener(NetworkSetup::register);
    }
}
