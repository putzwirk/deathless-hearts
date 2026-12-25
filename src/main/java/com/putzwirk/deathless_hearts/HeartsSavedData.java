package com.putzwirk.deathless_hearts;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HeartsSavedData extends WorldSavedData {
    private static final String DATA_NAME = "deathless_hearts";
    private static final String NBT_PLAYERS = "players";
    private static final String NBT_ID = "id";
    private static final String NBT_BONUS = "bonus";
    private static final String NBT_TICKS = "ticks";
    private static final String NBT_LAST_WASD = "wasd";
    private static final String NBT_PENDING_BONUS = "pend";
    private static final long LEGACY_WALL_CLOCK_THRESHOLD = 1_000_000_000_000L;

    private final Map<UUID, Entry> entries = new HashMap<UUID, Entry>();

    public HeartsSavedData() {
        super(DATA_NAME);
    }

    public static HeartsSavedData get(MinecraftServer server) {
        WorldServer overworld = server.getWorld(0);
        MapStorage storage = overworld.getPerWorldStorage();
        WorldSavedData existing = storage.getOrLoadData(HeartsSavedData.class, DATA_NAME);
        if (existing instanceof HeartsSavedData) {
            return (HeartsSavedData) existing;
        }
        HeartsSavedData created = new HeartsSavedData();
        storage.setData(DATA_NAME, created);
        return created;
    }

    public Entry get(UUID id) {
        Entry entry = entries.get(id);
        if (entry == null) {
            entry = new Entry();
            entries.put(id, entry);
        }
        return entry;
    }

    public void clear(UUID id) {
        if (entries.remove(id) != null) {
            markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        entries.clear();
        NBTTagList list = tag.getTagList(NBT_PLAYERS, 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound row = list.getCompoundTagAt(i);
            if (!row.hasUniqueId(NBT_ID)) {
                continue;
            }
            Entry entry = new Entry();
            entry.bonus = row.getInteger(NBT_BONUS);
            entry.ticks = row.getLong(NBT_TICKS);
            entry.lastWasdTick = readTick(row.getLong(NBT_LAST_WASD));
            entry.pendingBonusTick = readTick(row.getLong(NBT_PENDING_BONUS));
            entries.put(row.getUniqueId(NBT_ID), entry);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<UUID, Entry> item : entries.entrySet()) {
            NBTTagCompound row = new NBTTagCompound();
            row.setUniqueId(NBT_ID, item.getKey());
            row.setInteger(NBT_BONUS, item.getValue().bonus);
            row.setLong(NBT_TICKS, item.getValue().ticks);
            row.setLong(NBT_LAST_WASD, item.getValue().lastWasdTick);
            row.setLong(NBT_PENDING_BONUS, item.getValue().pendingBonusTick);
            list.appendTag(row);
        }
        tag.setTag(NBT_PLAYERS, list);
        return tag;
    }

    private static long readTick(long value) {
        return value > LEGACY_WALL_CLOCK_THRESHOLD ? 0L : value;
    }

    public static class Entry {
        public int bonus;
        public long ticks;
        public long lastWasdTick;
        public long pendingBonusTick;
    }
}
