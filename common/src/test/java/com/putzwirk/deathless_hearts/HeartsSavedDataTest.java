package com.putzwirk.deathless_hearts;

import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeartsSavedDataTest {
    private static final UUID PLAYER_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @Test
    void saveLoadRoundTripsAllFields() {
        HeartsSavedData data = new HeartsSavedData();
        HeartsSavedData.Entry entry = data.get(PLAYER_ID);
        entry.bonus = 7;
        entry.ticks = 12_345_678_901L;
        entry.lastWasdTick = 123_456_789L;
        entry.pendingBonusTick = 123_456_999L;

        CompoundTag tag = save(data);

        ListTag list = tag.getListOrEmpty("players");
        assertEquals(1, list.size());
        CompoundTag row = list.getCompoundOrEmpty(0);
        assertTrue(row.contains("id"));
        assertEquals(PLAYER_ID, UUIDUtil.CODEC.parse(NbtOps.INSTANCE, row.get("id")).getOrThrow());
        assertEquals(7, row.getIntOr("bonus", -1));
        assertEquals(12_345_678_901L, row.getLongOr("ticks", -1L));
        assertEquals(123_456_789L, row.getLongOr("wasd", -1L));
        assertEquals(123_456_999L, row.getLongOr("pend", -1L));

        HeartsSavedData loaded = load(tag);
        HeartsSavedData.Entry restored = loaded.get(PLAYER_ID);
        assertEquals(7, restored.bonus);
        assertEquals(12_345_678_901L, restored.ticks);
        assertEquals(123_456_789L, restored.lastWasdTick);
        assertEquals(123_456_999L, restored.pendingBonusTick);
    }

    @Test
    void skipsRowsWithoutUuid() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        CompoundTag missingId = new CompoundTag();
        missingId.putInt("bonus", 5);
        missingId.putLong("ticks", 99L);
        list.add(missingId);
        CompoundTag valid = new CompoundTag();
        putUuid(valid, PLAYER_ID);
        valid.putInt("bonus", 3);
        valid.putLong("ticks", 42L);
        valid.putLong("wasd", 1000L);
        valid.putLong("pend", 2000L);
        list.add(valid);
        tag.put("players", list);

        HeartsSavedData loaded = load(tag);
        HeartsSavedData.Entry entry = loaded.get(PLAYER_ID);

        assertEquals(3, entry.bonus);
        assertEquals(42L, entry.ticks);
        assertEquals(1000L, entry.lastWasdTick);
        assertEquals(2000L, entry.pendingBonusTick);
        CompoundTag resaved = save(loaded);
        assertEquals(1, resaved.getListOrEmpty("players").size());
    }

    @Test
    void loadsExistingNbtLayoutAndDefaultsMissingFields() {
        UUID secondId = UUID.fromString("123e4567-e89b-12d3-a456-426614174001");
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        CompoundTag full = new CompoundTag();
        putUuid(full, PLAYER_ID);
        full.putInt("bonus", 4);
        full.putLong("ticks", 999L);
        full.putLong("wasd", 1234L);
        full.putLong("pend", 5678L);
        list.add(full);
        CompoundTag minimal = new CompoundTag();
        putUuid(minimal, secondId);
        list.add(minimal);
        tag.put("players", list);

        HeartsSavedData loaded = load(tag);
        HeartsSavedData.Entry entry = loaded.get(PLAYER_ID);
        assertEquals(4, entry.bonus);
        assertEquals(999L, entry.ticks);
        assertEquals(1234L, entry.lastWasdTick);
        assertEquals(5678L, entry.pendingBonusTick);

        HeartsSavedData.Entry empty = loaded.get(secondId);
        assertEquals(0, empty.bonus);
        assertEquals(0L, empty.ticks);
        assertEquals(0L, empty.lastWasdTick);
        assertEquals(0L, empty.pendingBonusTick);
    }

    @Test
    void migratesLegacyWallClockTimestamps() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        CompoundTag row = new CompoundTag();
        putUuid(row, PLAYER_ID);
        row.putInt("bonus", 4);
        row.putLong("ticks", 77L);
        row.putLong("wasd", 1_700_000_000_123L);
        row.putLong("pend", 1_700_000_001_456L);
        list.add(row);
        tag.put("players", list);

        HeartsSavedData loaded = load(tag);
        HeartsSavedData.Entry entry = loaded.get(PLAYER_ID);

        assertEquals(4, entry.bonus);
        assertEquals(77L, entry.ticks);
        assertEquals(0L, entry.lastWasdTick);
        assertEquals(0L, entry.pendingBonusTick);
    }

    private static void putUuid(CompoundTag tag, UUID id) {
        tag.put("id", new IntArrayTag(UUIDUtil.uuidToIntArray(id)));
    }

    private static CompoundTag save(HeartsSavedData data) {
        return (CompoundTag) HeartsSavedData.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
    }

    private static HeartsSavedData load(CompoundTag tag) {
        return HeartsSavedData.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
    }
}
