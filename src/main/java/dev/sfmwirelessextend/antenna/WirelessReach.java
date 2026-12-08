package dev.sfmwirelessextend.antenna;

import dev.sfmwirelessextend.territory.Territory;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.function.LongPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * Decides whether a cable network reaches a position wirelessly: some loaded antenna that belongs
 * to the network covers the position and the territory rule allows the antenna owner to touch it.
 */
public final class WirelessReach {
    public enum Verdict {
        REACHABLE,
        /** No antenna in the network covers the position (or the network has no antenna). */
        OUT_OF_RANGE,
        /** Covered, but the chunk is claimed by a team the antenna owner does not belong to. */
        TERRITORY_DENIED,
        /** The target chunk is not loaded; wireless access never loads chunks. */
        NOT_LOADED,
    }

    private WirelessReach() {
    }

    /**
     * @param inNetwork tests whether a packed antenna position belongs to the querying cable network
     */
    public static Verdict check(Level level, LongPredicate inNetwork, BlockPos target) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return Verdict.OUT_OF_RANGE;
        }
        boolean covered = false;
        BlockPos.MutableBlockPos antennaPos = new BlockPos.MutableBlockPos();
        for (LongIterator it = AntennaIndex.positions(level).iterator(); it.hasNext(); ) {
            long packed = it.nextLong();
            if (!inNetwork.test(packed)) {
                continue;
            }
            antennaPos.set(packed);
            if (!(level.getBlockEntity(antennaPos) instanceof WirelessAntennaBlockEntity antenna)) {
                continue;
            }
            AntennaTier tier = antenna.tier();
            if (!tier.coversDimension() && !withinCube(antennaPos, target, tier.range())) {
                continue;
            }
            if (!level.hasChunkAt(target)) {
                return Verdict.NOT_LOADED;
            }
            covered = true;
            if (Territory.allows(serverLevel, target, antenna.owner())) {
                return Verdict.REACHABLE;
            }
        }
        return covered ? Verdict.TERRITORY_DENIED : Verdict.OUT_OF_RANGE;
    }

    /**
     * SFM's native connection test without the wireless extension: the position is a member of the
     * network or touches one on any face.
     */
    public static boolean touchesByCable(ca.teamdman.sfm.common.block_network.CableNetwork network, BlockPos pos) {
        if (network.containsCablePosition(pos)) {
            return true;
        }
        BlockPos.MutableBlockPos neighbour = new BlockPos.MutableBlockPos();
        for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
            if (network.containsCablePosition(neighbour.setWithOffset(pos, direction))) {
                return true;
            }
        }
        return false;
    }

    /** True when every axis distance between the two positions is at most {@code range}. */
    public static boolean withinCube(BlockPos center, BlockPos target, int range) {
        return Math.abs((long) target.getX() - center.getX()) <= range
                && Math.abs((long) target.getY() - center.getY()) <= range
                && Math.abs((long) target.getZ() - center.getZ()) <= range;
    }
}
