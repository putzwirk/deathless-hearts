package com.putzwirk.deathless_hearts;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HeartsSavedData extends SavedData {
    private static final String KEY = "deathless_hearts";
    private final Map<UUID, Entry> entries = new HashMap<>();

    public static HeartsSavedData get(net.minecraft.server.MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new Factory<>(HeartsSavedData::new, HeartsSavedData::load, DataFixTypes.LEVEL), KEY);
    }

    public Entry get(UUID id) {
        return entries.computeIfAbsent(id, key -> new Entry());
    }

    public void clear(UUID id) {
        if (entries.remove(id) != null) {
            setDirty();
        }
    }

    public static HeartsSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        HeartsSavedData data = new HeartsSavedData();
        ListTag list = tag.getList("players", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag row = list.getCompound(i);
            if (row.hasUUID("id")) {
                Entry entry = new Entry();
                entry.bonus = row.getInt("bonus");
                entry.ticks = row.getLong("ticks");
                entry.lastWasdMs = row.getLong("wasd");
                entry.pendingBonusAt = row.getLong("pend");
                data.entries.put(row.getUUID("id"), entry);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Entry> e : entries.entrySet()) {
            CompoundTag row = new CompoundTag();
            row.putUUID("id", e.getKey());
            row.putInt("bonus", e.getValue().bonus);
            row.putLong("ticks", e.getValue().ticks);
            row.putLong("wasd", e.getValue().lastWasdMs);
            row.putLong("pend", e.getValue().pendingBonusAt);
            list.add(row);
        }
        tag.put("players", list);
        return tag;
    }

    public static class Entry {
        public int bonus;
        public long ticks;
        public long lastWasdMs;
        public long pendingBonusAt;
    }
}
