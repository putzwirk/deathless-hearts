package com.putzwirk.deathless_hearts;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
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

        NBTTagCompound tag = data.writeToNBT(new NBTTagCompound());
        NBTTagList list = tag.getTagList("players", 10);
        assertEquals(1, list.tagCount());
        NBTTagCompound row = list.getCompoundTagAt(0);
        assertEquals(PLAYER_ID, row.getUniqueId("id"));
        assertEquals(7, row.getInteger("bonus"));
        assertEquals(12_345_678_901L, row.getLong("ticks"));
        assertEquals(123_456_789L, row.getLong("wasd"));
        assertEquals(123_456_999L, row.getLong("pend"));

        HeartsSavedData loaded = new HeartsSavedData();
        loaded.readFromNBT(tag);
        HeartsSavedData.Entry restored = loaded.get(PLAYER_ID);
        assertEquals(7, restored.bonus);
        assertEquals(12_345_678_901L, restored.ticks);
        assertEquals(123_456_789L, restored.lastWasdTick);
        assertEquals(123_456_999L, restored.pendingBonusTick);
    }

    @Test
    void skipsRowsWithoutUuid() {
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        NBTTagCompound missingId = new NBTTagCompound();
        missingId.setInteger("bonus", 5);
        list.appendTag(missingId);
        NBTTagCompound valid = new NBTTagCompound();
        valid.setUniqueId("id", PLAYER_ID);
        valid.setInteger("bonus", 3);
        valid.setLong("ticks", 42L);
        list.appendTag(valid);
        tag.setTag("players", list);

        HeartsSavedData loaded = new HeartsSavedData();
        loaded.readFromNBT(tag);
        assertEquals(3, loaded.get(PLAYER_ID).bonus);
        assertEquals(1, loaded.get(UUID.randomUUID()).bonus == 0 ? 1 : 0);
    }

    @Test
    void migratesLegacyWallClockTimestamps() {
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        NBTTagCompound row = new NBTTagCompound();
        row.setUniqueId("id", PLAYER_ID);
        row.setInteger("bonus", 4);
        row.setLong("ticks", 77L);
        row.setLong("wasd", 1_700_000_000_123L);
        row.setLong("pend", 1_700_000_001_456L);
        list.appendTag(row);
        tag.setTag("players", list);

        HeartsSavedData loaded = new HeartsSavedData();
        loaded.readFromNBT(tag);
        HeartsSavedData.Entry entry = loaded.get(PLAYER_ID);
        assertEquals(4, entry.bonus);
        assertEquals(77L, entry.ticks);
        assertEquals(0L, entry.lastWasdTick);
        assertEquals(0L, entry.pendingBonusTick);
    }

    @Test
    void clearMarksDirty() {
        HeartsSavedData data = new HeartsSavedData();
        data.setDirty(false);
        data.get(PLAYER_ID).bonus = 2;
        data.clear(PLAYER_ID);
        assertTrue(data.isDirty());
        assertEquals(0, data.get(PLAYER_ID).bonus);
    }
}
