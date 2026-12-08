package dev.sfmwirelessextend.territory;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class TerritoryDecisionTest {
    private static final UUID MINE = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID THEIRS = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Test
    void unclaimedIsAlwaysAllowed() {
        assertTrue(TerritoryDecision.allows(null, MINE, false, false));
        assertTrue(TerritoryDecision.allows(null, null, false, false));
    }

    @Test
    void ownTeamClaimIsAllowed() {
        assertTrue(TerritoryDecision.allows(MINE, MINE, false, false));
    }

    @Test
    void otherTeamClaimIsDenied() {
        assertFalse(TerritoryDecision.allows(THEIRS, MINE, false, false));
    }

    @Test
    void ownerlessAntennaCannotReachClaims() {
        assertFalse(TerritoryDecision.allows(THEIRS, null, false, true));
    }

    @Test
    void allyNeedsTheConfigSwitch() {
        assertFalse(TerritoryDecision.allows(THEIRS, MINE, true, false));
        assertTrue(TerritoryDecision.allows(THEIRS, MINE, true, true));
    }
}
