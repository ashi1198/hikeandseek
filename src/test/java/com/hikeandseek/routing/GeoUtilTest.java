package com.hikeandseek.routing;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GeoUtilTest {
    @Test
    void oneDegreeOfLatitudeIsAbout111Km() {
        assertEquals(111_195, GeoUtil.haversine(30, 78, 31, 78), 100);
    }

    @Test
    void oneDegreeOfLongitudeAt30NIsAbout96Km() {
        assertEquals(96_300, GeoUtil.haversine(30, 78, 30, 79), 300);
    }

    @Test
    void samePointIsZero() {
        assertEquals(0, GeoUtil.haversine(30.5, 78.6, 30.5, 78.6), 1e-9);
    }

    @Test
    void distanceIsTheSameInBothDirections() {
        double ab = GeoUtil.haversine(30, 78, 30.2, 78.3);
        double ba = GeoUtil.haversine(30.2, 78.3, 30, 78);
        assertEquals(ab, ba, 1e-6);
    }
}