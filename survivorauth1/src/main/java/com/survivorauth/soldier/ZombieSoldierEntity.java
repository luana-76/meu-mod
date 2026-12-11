package com.survivorauth.soldier;

import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** Soldado que virou zumbi. Age como zumbi (o datapack zs trata igual), com a farda de soldado. */
public class ZombieSoldierEntity extends Zombie {
    public ZombieSoldierEntity(EntityType<? extends ZombieSoldierEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    protected boolean convertsInWater() {
        return false; // não vira afogado
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        // sem equipamento sorteado
    }
}
