package com.pycoder.taczintetra.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShotCountCalculatorTest {
    @Test
    void separatesIndependentShotsFromPellets() {
        assertEquals(6, ShotCountCalculator.totalProjectiles(2, 3));
    }

    @Test
    void doesNotClampValidCombinationCounts() {
        assertEquals(400, ShotCountCalculator.totalProjectiles(20, 20));
        assertEquals(0, ShotCountCalculator.totalProjectiles(-1, 3));
        assertEquals(0, ShotCountCalculator.totalProjectiles(2, 0));
    }
}
