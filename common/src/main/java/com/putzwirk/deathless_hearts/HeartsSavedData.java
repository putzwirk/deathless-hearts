package com.putzwirk.deathless_hearts;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HeartsSavedData extends SavedData {
    private static final String DATA_NAME = "deathless_hearts";
    private static final String NBT_PLAYERS = "players";
    private static final String NBT_ID = "id";
    private static final String NBT_BONUS = "bonus";
    private static final String NBT_TICKS = "ticks";
    private static final String NBT_LAST_WASD = "wasd";
    private static final String NBT_PENDING_BONUS = "pend";
    private static final long LEGACY_WALL_CLOCK_THRESHOLD = 1_000_000_000_000L;

    private final Map<UUID, Entry> entries = new HashMap<>();

    public static HeartsSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new Factory<>(HeartsSavedData::new, HeartsSavedData::load, DataFixTypes.LEVEL), DATA_NAME);
    }

    public Entry get(UUID id) {
        return entries.computeIfAbsent(id, key -> new Entry());
    }

    public void clear(UUID id) {
        if (entries.remove(id) != null) {
            setDirty();
        }
    }

    private static HeartsSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        HeartsSavedData data = new HeartsSavedData();
        ListTag list = tag.getList(NBT_PLAYERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag row = list.getCompound(i);
            if (!row.hasUUID(NBT_ID)) {
                continue;
            }
            Entry entry = new Entry();
            entry.bonus = row.getInt(NBT_BONUS);
            entry.ticks = row.getLong(NBT_TICKS);
            entry.lastWasdTick = readTick(row.getLong(NBT_LAST_WASD));
            entry.pendingBonusTick = readTick(row.getLong(NBT_PENDING_BONUS));
            data.entries.put(row.getUUID(NBT_ID), entry);
        }
        return data;
    }

    private static long readTick(long value) {
        return value > LEGACY_WALL_CLOCK_THRESHOLD ? 0L : value;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Entry> mapEntry : entries.entrySet()) {
            Entry entry = mapEntry.getValue();
            CompoundTag row = new CompoundTag();
            row.putUUID(NBT_ID, mapEntry.getKey());
            row.putInt(NBT_BONUS, entry.bonus);
            row.putLong(NBT_TICKS, entry.ticks);
            row.putLong(NBT_LAST_WASD, entry.lastWasdTick);
            row.putLong(NBT_PENDING_BONUS, entry.pendingBonusTick);
            list.add(row);
        }
        tag.put(NBT_PLAYERS, list);
        return tag;
    }

    public static class Entry {
        public int bonus;
        public long ticks;
        public long lastWasdTick;
        public long pendingBonusTick;
    }
}
