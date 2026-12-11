package com.survivorauth.vip;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Quem é VIP, até quando, e quando resgatou cada item. Salvo com o mundo (data/survivorauth_vip.dat). */
public final class VipData extends SavedData {

    private static final class Entry {
        VipRank rank;
        long expiresAt; // 0 = não vence
        final Map<String, Long> claims = new HashMap<>();
    }

    private final Map<UUID, Entry> entries = new HashMap<>();

    public static VipData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(VipData::new, VipData::load), "survivorauth_vip");
    }

    /** VIP válido agora, ou null. */
    public VipRank rankOf(UUID id) {
        Entry e = entries.get(id);
        if (e == null || e.rank == null) return null;
        return e.expiresAt != 0 && System.currentTimeMillis() > e.expiresAt ? null : e.rank;
    }

    /** days = 0: sem vencimento. */
    public void set(UUID id, VipRank rank, int days) {
        Entry e = entries.computeIfAbsent(id, k -> new Entry());
        e.rank = rank;
        e.expiresAt = days <= 0 ? 0 : System.currentTimeMillis() + days * 86_400_000L;
        setDirty();
    }

    public void remove(UUID id) {
        if (entries.remove(id) != null) setDirty();
    }

    /** Milissegundos que faltam para resgatar o item de novo (0 = pode). */
    public long waitFor(UUID id, String item, long cooldownMillis) {
        Entry e = entries.get(id);
        Long last = e == null ? null : e.claims.get(item);
        return last == null ? 0 : Math.max(0, last + cooldownMillis - System.currentTimeMillis());
    }

    public void claimed(UUID id, String item) {
        Entry e = entries.get(id);
        if (e == null) return;
        e.claims.put(item, System.currentTimeMillis());
        setDirty();
    }

    private static VipData load(CompoundTag tag, HolderLookup.Provider provider) {
        VipData data = new VipData();
        for (String key : tag.getAllKeys()) {
            CompoundTag t = tag.getCompound(key);
            Entry e = new Entry();
            e.rank = VipRank.byId(t.getString("rank"));
            e.expiresAt = t.getLong("expires");
            CompoundTag claims = t.getCompound("claims");
            for (String item : claims.getAllKeys()) e.claims.put(item, claims.getLong(item));
            data.entries.put(UUID.fromString(key), e);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        entries.forEach((id, e) -> {
            CompoundTag t = new CompoundTag();
            t.putString("rank", e.rank.id);
            t.putLong("expires", e.expiresAt);
            CompoundTag claims = new CompoundTag();
            e.claims.forEach(claims::putLong);
            t.put("claims", claims);
            tag.put(id.toString(), t);
        });
        return tag;
    }
}
