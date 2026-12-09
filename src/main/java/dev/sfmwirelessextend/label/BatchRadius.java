package dev.sfmwirelessextend.label;

import dev.sfmwirelessextend.ServerConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/**
 * The wireless batch-label radius a player picked for one SFM label gun. With SFM's contiguous
 * modifier held, the gun also labels every block of the clicked type within this many blocks
 * (along each axis) of the clicked block, whether or not it touches a cable. 0 keeps SFM's own
 * behaviour.
 */
public final class BatchRadius {
    public static final int DEFAULT = 8;
    public static final int MAX = 16;
    /** NBT key on the label gun stack (1.20.1 has no data components). Absent = {@link #DEFAULT}. */
    public static final String TAG_KEY = "sfm_wireless_extend:batch_radius";

    private BatchRadius() {
    }

    /** The radius the player chose for this gun, 0..{@link #MAX}. */
    public static int chosen(ItemStack gun) {
        CompoundTag tag = gun.getTag();
        int stored = tag != null && tag.contains(TAG_KEY, Tag.TAG_INT) ? tag.getInt(TAG_KEY) : DEFAULT;
        return clamp(stored, MAX);
    }

    /** Stores the player's choice on the gun, clamped to 0..{@link #MAX}. */
    public static void set(ItemStack gun, int radius) {
        gun.getOrCreateTag().putInt(TAG_KEY, clamp(radius, MAX));
    }

    /** The radius actually used: the player's choice, capped by the server's limit. */
    public static int effective(ItemStack gun) {
        int cap = ServerConfig.SPEC.isLoaded() ? ServerConfig.MAX_BATCH_RADIUS.get() : MAX;
        return clamp(chosen(gun), cap);
    }

    public static int clamp(int radius, int cap) {
        return Math.max(0, Math.min(radius, Math.min(cap, MAX)));
    }
}
