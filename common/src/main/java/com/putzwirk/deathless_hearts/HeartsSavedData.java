package com.putzwirk.deathless_hearts;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

    private static final Codec<PackedEntry> ENTRY_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.optionalFieldOf(NBT_ID).forGetter(entry -> Optional.ofNullable(entry.id())),
            Codec.INT.optionalFieldOf(NBT_BONUS, 0).forGetter(PackedEntry::bonus),
            Codec.LONG.optionalFieldOf(NBT_TICKS, 0L).forGetter(PackedEntry::ticks),
            Codec.LONG.optionalFieldOf(NBT_LAST_WASD, 0L).forGetter(PackedEntry::lastWasdTick),
            Codec.LONG.optionalFieldOf(NBT_PENDING_BONUS, 0L).forGetter(PackedEntry::pendingBonusTick)
    ).apply(instance, (id, bonus, ticks, lastWasdTick, pendingBonusTick) ->
            new PackedEntry(id.orElse(null), bonus, ticks, lastWasdTick, pendingBonusTick)));

    static final Codec<HeartsSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ENTRY_CODEC.listOf().optionalFieldOf(NBT_PLAYERS, List.of()).forGetter(HeartsSavedData::packedEntries)
    ).apply(instance, HeartsSavedData::fromPacked));

    private static final SavedDataType<HeartsSavedData> TYPE = new SavedDataType<>(
            DATA_NAME, HeartsSavedData::new, CODEC, DataFixTypes.LEVEL);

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

    private static HeartsSavedData fromPacked(List<PackedEntry> packed) {
        HeartsSavedData data = new HeartsSavedData();
        for (PackedEntry row : packed) {
            if (row.id() == null) {
                continue;
            }
            Entry entry = new Entry();
            entry.bonus = row.bonus();
            entry.ticks = row.ticks();
            entry.lastWasdTick = readTick(row.lastWasdTick());
            entry.pendingBonusTick = readTick(row.pendingBonusTick());
            data.entries.put(row.id(), entry);
        }
        return data;
    }

    private List<PackedEntry> packedEntries() {
        List<PackedEntry> packed = new ArrayList<>(entries.size());
        for (Map.Entry<UUID, Entry> mapEntry : entries.entrySet()) {
            Entry entry = mapEntry.getValue();
            packed.add(new PackedEntry(mapEntry.getKey(), entry.bonus, entry.ticks, entry.lastWasdTick, entry.pendingBonusTick));
        }
        return packed;
    }

    private static long readTick(long value) {
        return value > LEGACY_WALL_CLOCK_THRESHOLD ? 0L : value;
    }

    private record PackedEntry(UUID id, int bonus, long ticks, long lastWasdTick, long pendingBonusTick) {
    }

    public static class Entry {
        public int bonus;
        public long ticks;
        public long lastWasdTick;
        public long pendingBonusTick;
    }
}
