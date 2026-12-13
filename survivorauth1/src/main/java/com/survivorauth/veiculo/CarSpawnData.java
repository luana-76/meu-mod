package com.survivorauth.veiculo;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Quantos carros abandonados existem no mundo, para respeitar o limite global
 * (como o "nominal" do types.xml do DayZ). Conta inclusive os que estão em chunks descarregados.
 */
final class CarSpawnData extends SavedData {
    private int count;

    static CarSpawnData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(CarSpawnData::new, CarSpawnData::load), "survivorauth_carros");
    }

    int count() {
        return count;
    }

    void add(int delta) {
        count = Math.max(0, count + delta);
        setDirty();
    }

    void set(int value) {
        count = Math.max(0, value);
        setDirty();
    }

    private static CarSpawnData load(CompoundTag tag, HolderLookup.Provider provider) {
        CarSpawnData data = new CarSpawnData();
        data.count = tag.getInt("count");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putInt("count", count);
        return tag;
    }
}
