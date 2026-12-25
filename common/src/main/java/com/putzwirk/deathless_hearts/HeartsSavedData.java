package com.putzwirk.deathless_hearts;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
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

    private static final Codec<Row> ROW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.optionalFieldOf(NBT_ID).forGetter(Row::id),
            Codec.INT.optionalFieldOf(NBT_BONUS, 0).forGetter(Row::bonus),
            Codec.LONG.optionalFieldOf(NBT_TICKS, 0L).forGetter(Row::ticks),
            Codec.LONG.optionalFieldOf(NBT_LAST_WASD, 0L).forGetter(Row::wasd),
            Codec.LONG.optionalFieldOf(NBT_PENDING_BONUS, 0L).forGetter(Row::pend)
    ).apply(instance, Row::new));

    public static final Codec<HeartsSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ROW_CODEC.listOf().optionalFieldOf(NBT_PLAYERS, List.of()).forGetter(HeartsSavedData::rows)
    ).apply(instance, HeartsSavedData::fromRows));

    public static final SavedDataType<HeartsSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, DATA_NAME), HeartsSavedData::new, CODEC, DataFixTypes.LEVEL);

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

    private List<Row> rows() {
        List<Row> rows = new ArrayList<>(entries.size());
        for (Map.Entry<UUID, Entry> mapEntry : entries.entrySet()) {
            Entry entry = mapEntry.getValue();
            rows.add(new Row(Optional.of(mapEntry.getKey()), entry.bonus, entry.ticks, entry.lastWasdTick, entry.pendingBonusTick));
        }
        return rows;
    }

    private static HeartsSavedData fromRows(List<Row> rows) {
        HeartsSavedData data = new HeartsSavedData();
        for (Row row : rows) {
            if (row.id().isEmpty()) {
                continue;
            }
            Entry entry = new Entry();
            entry.bonus = row.bonus();
            entry.ticks = row.ticks();
            entry.lastWasdTick = readTick(row.wasd());
            entry.pendingBonusTick = readTick(row.pend());
            data.entries.put(row.id().get(), entry);
        }
        return data;
    }

    private static long readTick(long value) {
        return value > LEGACY_WALL_CLOCK_THRESHOLD ? 0L : value;
    }

    private record Row(Optional<UUID> id, int bonus, long ticks, long wasd, long pend) {
    }

    public static class Entry {
        public int bonus;
        public long ticks;
        public long lastWasdTick;
        public long pendingBonusTick;
    }
}
