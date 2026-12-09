package dev.sfmwirelessextend.territory;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Territory rule for wireless access: a target is allowed when its chunk is unclaimed or claimed by
 * the antenna owner's team (optionally an ally). Without a supported claim mod everything counts as
 * unclaimed.
 */
public final class Territory {
    private static @Nullable ClaimLookup lookup;
    private static boolean resolved;

    private Territory() {
    }

    public static boolean allows(ServerLevel level, BlockPos target, @Nullable UUID owner) {
        ClaimLookup claims = lookup();
        if (claims == null) {
            return true;
        }
        return claims.allows(level, target, owner);
    }

    private static @Nullable ClaimLookup lookup() {
        if (!resolved) {
            // Only touch the FTB-backed class when FTB Chunks is present, so its imports never load otherwise.
            lookup = ModList.get().isLoaded("ftbchunks") ? FtbChunksClaims.create() : null;
            resolved = true;
        }
        return lookup;
    }

    /** Claim-mod adapter. */
    interface ClaimLookup {
        boolean allows(ServerLevel level, BlockPos target, @Nullable UUID owner);
    }
}
