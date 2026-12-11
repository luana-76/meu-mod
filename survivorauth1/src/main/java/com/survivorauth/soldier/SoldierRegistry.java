package com.survivorauth.soldier;

import com.survivorauth.SurvivorAuth;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registro do aldeão soldado e do ovo dele. */
public final class SoldierRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, SurvivorAuth.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SurvivorAuth.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<SoldierEntity>> SOLDIER =
            ENTITIES.register("soldado", () -> EntityType.Builder.<SoldierEntity>of(SoldierEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build("soldado"));

    public static final DeferredHolder<EntityType<?>, EntityType<ZombieSoldierEntity>> ZOMBIE_SOLDIER =
            ENTITIES.register("soldado_zumbi", () -> EntityType.Builder
                    .<ZombieSoldierEntity>of(ZombieSoldierEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build("soldado_zumbi"));

    public static final DeferredItem<DeferredSpawnEggItem> SPAWN_EGG = ITEMS.registerItem("soldado_spawn_egg",
            p -> new DeferredSpawnEggItem(SOLDIER, 0x4A5A32, 0xBD8B72, p), new Item.Properties());

    public static final DeferredItem<DeferredSpawnEggItem> ZOMBIE_SPAWN_EGG = ITEMS.registerItem(
            "soldado_zumbi_spawn_egg",
            p -> new DeferredSpawnEggItem(ZOMBIE_SOLDIER, 0x4A5A32, 0x6E8B5A, p), new Item.Properties());

    public static void addAttributes(EntityAttributeCreationEvent event) {
        event.put(SOLDIER.get(), SoldierEntity.createAttributes().build());
        event.put(ZOMBIE_SOLDIER.get(), Zombie.createAttributes().build());
    }

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SPAWN_EGG.get());
            event.accept(ZOMBIE_SPAWN_EGG.get());
        }
    }

    private SoldierRegistry() {}
}
