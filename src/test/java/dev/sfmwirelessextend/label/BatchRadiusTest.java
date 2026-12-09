package dev.sfmwirelessextend.label;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BatchRadiusTest {
    @Test
    void clampKeepsValuesInsideZeroToSixteen() {
        assertEquals(0, BatchRadius.clamp(-3, 16));
        assertEquals(8, BatchRadius.clamp(8, 16));
        assertEquals(16, BatchRadius.clamp(40, 16));
    }

    @Test
    void serverCapLowersThePlayersChoice() {
        assertEquals(4, BatchRadius.clamp(8, 4));
        assertEquals(0, BatchRadius.clamp(8, 0));
    }

    @Test
    void capAboveSixteenStillStopsAtSixteen() {
        assertEquals(16, BatchRadius.clamp(20, 32));
    }
}
