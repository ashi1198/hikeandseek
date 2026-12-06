package com.hikeandseek.routing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ToblerTest {
    @Test
    void fastestIsGentleDownhill() {
        assertEquals(6.0, Tobler.speedKmh(-0.05), 1e-9);
    }

    @Test
    void flatGroundIsAboutFiveKmh() {
        assertEquals(5.04, Tobler.speedKmh(0), 0.01);
    }

    @Test
    void uphillIsSlowerThanDownhillAtTheSameSteepness() {
        assertTrue(Tobler.seconds(100, +10) > Tobler.seconds(100, -10));
    }

    @Test
    void gentleDownhillBeatsFlat() {
        assertTrue(Tobler.seconds(100, -5) < Tobler.seconds(100, 0));
    }

    @Test
    void zeroLengthStepCostsNothing() {
        assertEquals(0, Tobler.seconds(0, 5), 1e-9);
    }

    @Test
    void absurdSlopesAreClamped() {
        assertEquals(Tobler.seconds(100, 70), Tobler.seconds(100, 500), 1e-9);
    }
}