package dev.sfmwirelessextend.territory;

import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/** Pure territory decision, independent of any claim mod. */
public final class TerritoryDecision {
    private TerritoryDecision() {
    }

    /**
     * @param claimTeam   team owning the target chunk, or null when the chunk is unclaimed
     * @param ownerTeam   team of the antenna owner, or null when the antenna has no owner
     * @param ownerIsAlly whether the claiming team lists the antenna owner as an ally
     * @param allowAllies server config: allies count as the owner's own team
     */
    public static boolean allows(@Nullable UUID claimTeam, @Nullable UUID ownerTeam,
                                 boolean ownerIsAlly, boolean allowAllies) {
        if (claimTeam == null) {
            return true;
        }
        if (ownerTeam == null) {
            return false;
        }
        return claimTeam.equals(ownerTeam) || (allowAllies && ownerIsAlly);
    }
}
