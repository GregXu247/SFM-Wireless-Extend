package dev.sfmwirelessextend;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Server-side balance values. Changes apply on config reload; nothing here is persisted
 * in the world (antennas store only their tier and owner).
 */
public final class ServerConfig {
    public static final ForgeConfigSpec SPEC;

    /** Tier 1 antenna reach, in blocks along each axis (cube around the antenna). */
    public static final ForgeConfigSpec.IntValue BASIC_RANGE;
    /** Tier 2 antenna reach, in blocks along each axis. Tier 3 always covers the whole dimension. */
    public static final ForgeConfigSpec.IntValue ADVANCED_RANGE;
    /** Whether blocks in an ally's claim count as reachable (FTB Chunks only). */
    public static final ForgeConfigSpec.BooleanValue ALLOW_ALLY_CLAIMS;
    /** Upper limit for the batch-label radius players pick on their label gun. */
    public static final ForgeConfigSpec.IntValue MAX_BATCH_RADIUS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("antenna");
        BASIC_RANGE = builder
                .comment("Reach of a basic wireless antenna, in blocks along each axis.")
                .defineInRange("basicRange", 16, 1, 512);
        ADVANCED_RANGE = builder
                .comment("Reach of an antenna with the advanced upgrade, in blocks along each axis.",
                        "The dimensional upgrade always covers the whole dimension (loaded chunks only).")
                .defineInRange("advancedRange", 48, 1, 512);
        builder.pop();
        builder.push("territory");
        ALLOW_ALLY_CLAIMS = builder
                .comment("With FTB Chunks installed, antennas reach unclaimed chunks and chunks claimed by",
                        "the antenna owner's team. Set true to also reach chunks of teams that list the",
                        "owner as an ally.")
                .define("allowAllyClaims", false);
        builder.pop();
        builder.push("labelGun");
        MAX_BATCH_RADIUS = builder
                .comment("Largest batch-label radius a player may use. With SFM's contiguous modifier held, the",
                        "label gun also labels every block of the clicked type within the radius the player",
                        "picked in the label gun screen (0..16, default 8), capped by this value. 0 disables it.")
                .defineInRange("maxBatchRadius", 16, 0, 16);
        builder.pop();
        SPEC = builder.build();
    }

    private ServerConfig() {
    }
}
