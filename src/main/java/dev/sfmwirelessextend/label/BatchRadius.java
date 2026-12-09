package dev.sfmwirelessextend.label;

import dev.sfmwirelessextend.ServerConfig;
import dev.sfmwirelessextend.registry.ModDataComponents;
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

    private BatchRadius() {
    }

    /** The radius the player chose for this gun, 0..{@link #MAX}. */
    public static int chosen(ItemStack gun) {
        return clamp(gun.getOrDefault(ModDataComponents.BATCH_RADIUS.get(), DEFAULT), MAX);
    }

    /** The radius actually used: the player's choice, capped by the server's limit. */
    public static int effective(ItemStack gun) {
        int cap = ServerConfig.SPEC.isLoaded() ? ServerConfig.MAX_BATCH_RADIUS.getAsInt() : MAX;
        return clamp(chosen(gun), cap);
    }

    public static int clamp(int radius, int cap) {
        return Math.max(0, Math.min(radius, Math.min(cap, MAX)));
    }
}
