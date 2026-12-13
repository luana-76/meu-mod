package com.survivorauth.admin;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Grupos de admin (cada um com suas permissões) e quem está em cada grupo.
 * Salvo com o mundo em data/survivorauth_admin.dat. Cada jogador fica em no máximo um grupo.
 */
public final class AdminData extends SavedData {

    public record Member(String group, String name) {}

    private final Map<String, EnumSet<AdminPerm>> groups = new TreeMap<>();
    private final Map<UUID, Member> members = new HashMap<>();

    public static AdminData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(AdminData::withDefaults, AdminData::load), "survivorauth_admin");
    }

    /** Mundo novo: já vem com "moderador" e "admin", que o superadmin pode mudar ou apagar. */
    private static AdminData withDefaults() {
        AdminData data = new AdminData();
        data.groups.put("moderador", EnumSet.of(
                AdminPerm.CURAR, AdminPerm.CONGELAR, AdminPerm.INVENTARIO, AdminPerm.EXPULSAR,
                AdminPerm.IR, AdminPerm.TRAZER, AdminPerm.ESPECTAR, AdminPerm.ANUNCIAR, AdminPerm.LOGS));
        data.groups.put("admin", EnumSet.allOf(AdminPerm.class));
        data.setDirty();
        return data;
    }

    public static boolean validName(String name) {
        return name.matches("[a-z0-9_-]{1,24}");
    }

    // ------------------------------------------------------------------ grupos

    public Set<String> groupNames() {
        return Collections.unmodifiableSet(groups.keySet());
    }

    /** null se o grupo não existe. */
    public Set<AdminPerm> permsOf(String group) {
        EnumSet<AdminPerm> perms = groups.get(group);
        return perms == null ? null : Collections.unmodifiableSet(perms);
    }

    public boolean createGroup(String group) {
        if (groups.containsKey(group)) return false;
        groups.put(group, EnumSet.noneOf(AdminPerm.class));
        setDirty();
        return true;
    }

    /** Apaga o grupo e tira os membros dele. Devolve quantos membros saíram, ou -1 se não existe. */
    public int deleteGroup(String group) {
        if (groups.remove(group) == null) return -1;
        int before = members.size();
        members.values().removeIf(m -> m.group().equals(group));
        setDirty();
        return before - members.size();
    }

    /** perm = null: todas. Devolve false se o grupo não existe. */
    public boolean setPerm(String group, AdminPerm perm, boolean allow) {
        EnumSet<AdminPerm> perms = groups.get(group);
        if (perms == null) return false;
        if (perm == null) {
            if (allow) perms.addAll(EnumSet.allOf(AdminPerm.class));
            else perms.clear();
        } else if (allow) {
            perms.add(perm);
        } else {
            perms.remove(perm);
        }
        setDirty();
        return true;
    }

    // ------------------------------------------------------------------ membros

    public Map<UUID, Member> members() {
        return Collections.unmodifiableMap(members);
    }

    public Member memberOf(UUID id) {
        return members.get(id);
    }

    public boolean setMember(UUID id, String name, String group) {
        if (!groups.containsKey(group)) return false;
        members.put(id, new Member(group, name));
        setDirty();
        return true;
    }

    public boolean removeMember(UUID id) {
        if (members.remove(id) == null) return false;
        setDirty();
        return true;
    }

    public boolean has(UUID id, AdminPerm perm) {
        Member m = members.get(id);
        if (m == null) return false;
        EnumSet<AdminPerm> perms = groups.get(m.group());
        return perms != null && perms.contains(perm);
    }

    public boolean hasAny(UUID id) {
        Member m = members.get(id);
        if (m == null) return false;
        EnumSet<AdminPerm> perms = groups.get(m.group());
        return perms != null && !perms.isEmpty();
    }

    // ------------------------------------------------------------------ disco

    private static AdminData load(CompoundTag tag, HolderLookup.Provider provider) {
        AdminData data = new AdminData();
        CompoundTag groups = tag.getCompound("groups");
        for (String name : groups.getAllKeys()) {
            EnumSet<AdminPerm> perms = EnumSet.noneOf(AdminPerm.class);
            ListTag list = groups.getList(name, Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                AdminPerm perm = AdminPerm.byId(list.getString(i));
                if (perm != null) perms.add(perm); // permissão que deixou de existir é ignorada
            }
            data.groups.put(name, perms);
        }
        CompoundTag members = tag.getCompound("members");
        for (String key : members.getAllKeys()) {
            CompoundTag m = members.getCompound(key);
            data.members.put(UUID.fromString(key), new Member(m.getString("group"), m.getString("name")));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CompoundTag groupsTag = new CompoundTag();
        groups.forEach((name, perms) -> {
            ListTag list = new ListTag();
            for (AdminPerm perm : perms) list.add(StringTag.valueOf(perm.id));
            groupsTag.put(name, list);
        });
        tag.put("groups", groupsTag);

        CompoundTag membersTag = new CompoundTag();
        members.forEach((id, m) -> {
            CompoundTag t = new CompoundTag();
            t.putString("group", m.group());
            t.putString("name", m.name());
            membersTag.put(id.toString(), t);
        });
        tag.put("members", membersTag);
        return tag;
    }
}
