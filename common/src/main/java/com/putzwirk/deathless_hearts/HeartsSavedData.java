package com.putzwirk.deathless_hearts;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HeartsSavedData extends SavedData {
    private static final String NBT_PLAYERS = "players";
    private static final String NBT_ID = "id";
    private static final String NBT_BONUS = "bonus";
    private static final String NBT_TICKS = "ticks";
    private static final String NBT_LAST_WASD = "wasd";
    private static final String NBT_PENDING_BONUS = "pend";
    private static final long LEGACY_WALL_CLOCK_THRESHOLD = 1_000_000_000_000L;

    public static final Codec<HeartsSavedData> CODEC = CompoundTag.CODEC.xmap(
            tag -> load(tag, null),
            data -> data.save(new CompoundTag(), null));
    public static final SavedDataType<HeartsSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "deathless_hearts"),
            HeartsSavedData::new,
            CODEC,
            DataFixTypes.LEVEL);

    private final Map<UUID, Entry> entries = new HashMap<>();

    public static HeartsSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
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
        ListTag list = tag.getListOrEmpty(NBT_PLAYERS);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag row = list.getCompoundOrEmpty(i);
            int[] uuid = row.getIntArray(NBT_ID).orElse(null);
            if (uuid == null || uuid.length != 4) {
                continue;
            }
            Entry entry = new Entry();
            entry.bonus = row.getIntOr(NBT_BONUS, 0);
            entry.ticks = row.getLongOr(NBT_TICKS, 0L);
            entry.lastWasdTick = readTick(row.getLongOr(NBT_LAST_WASD, 0L));
            entry.pendingBonusTick = readTick(row.getLongOr(NBT_PENDING_BONUS, 0L));
            data.entries.put(UUIDUtil.uuidFromIntArray(uuid), entry);
        }
        return data;
    }

    private static long readTick(long value) {
        return value > LEGACY_WALL_CLOCK_THRESHOLD ? 0L : value;
    }

    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Entry> mapEntry : entries.entrySet()) {
            Entry entry = mapEntry.getValue();
            CompoundTag row = new CompoundTag();
            row.putIntArray(NBT_ID, UUIDUtil.uuidToIntArray(mapEntry.getKey()));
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
