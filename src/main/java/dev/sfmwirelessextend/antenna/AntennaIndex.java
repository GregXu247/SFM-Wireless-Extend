package dev.sfmwirelessextend.antenna;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Positions of loaded antennas per server level. Block entities add themselves on load and remove
 * themselves on removal or chunk unload, so only loaded antennas are ever consulted. Accessed on
 * the server thread only.
 */
public final class AntennaIndex {
    private static final Map<Level, LongSet> ANTENNAS = new WeakHashMap<>();

    private AntennaIndex() {
    }

    static void add(Level level, BlockPos pos) {
        ANTENNAS.computeIfAbsent(level, ignored -> new LongOpenHashSet()).add(pos.asLong());
    }

    static void remove(Level level, BlockPos pos) {
        LongSet set = ANTENNAS.get(level);
        if (set != null) {
            set.remove(pos.asLong());
            if (set.isEmpty()) {
                ANTENNAS.remove(level);
            }
        }
    }

    /** Read-only view of loaded antenna positions in {@code level}. */
    public static LongSet positions(Level level) {
        LongSet set = ANTENNAS.get(level);
        return set == null ? LongSets.EMPTY_SET : LongSets.unmodifiable(set);
    }
}
