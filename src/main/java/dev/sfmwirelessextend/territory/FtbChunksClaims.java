package dev.sfmwirelessextend.territory;

import dev.ftb.mods.ftbchunks.api.ClaimedChunk;
import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import dev.ftb.mods.ftbteams.api.TeamRank;
import dev.sfmwirelessextend.ServerConfig;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * FTB Chunks / FTB Teams adapter. Only loaded when FTB Chunks is installed (see {@link Territory}).
 * Server thread only: FTB's managers are plain hash maps.
 */
final class FtbChunksClaims implements Territory.ClaimLookup {
    private FtbChunksClaims() {
    }

    static Territory.ClaimLookup create() {
        return new FtbChunksClaims();
    }

    @Override
    public boolean allows(ServerLevel level, BlockPos target, @Nullable UUID owner) {
        // Managers exist only between server start and stop; deny claimed-chunk access until they do.
        if (!FTBChunksAPI.api().isManagerLoaded() || !FTBTeamsAPI.api().isManagerLoaded()) {
            return false;
        }
        ClaimedChunk chunk = FTBChunksAPI.api().getManager().getChunk(new ChunkDimPos(level, target));
        if (chunk == null) {
            return TerritoryDecision.allows(null, null, false, false);
        }
        Team claimTeam = chunk.getTeamData().getTeam();
        UUID ownerTeam = owner == null ? null
                : FTBTeamsAPI.api().getManager().getTeamForPlayerID(owner).map(Team::getId).orElse(null);
        boolean ownerIsAlly = owner != null && claimTeam.getRankForPlayer(owner) == TeamRank.ALLY;
        return TerritoryDecision.allows(claimTeam.getId(), ownerTeam, ownerIsAlly,
                ServerConfig.ALLOW_ALLY_CLAIMS.getAsBoolean());
    }
}
