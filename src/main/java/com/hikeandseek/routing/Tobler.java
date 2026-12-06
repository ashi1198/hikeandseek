package com.hikeandseek.routing;

public final class Tobler {

    /** Walking speed in km/h for a slope (rise / run). Fastest at about 5% downhill. */
    public static double speedKmh(double slope) {
        return 6.0 * Math.exp(-3.5 * Math.abs(slope + 0.05));
    }

    /** Seconds to walk lengthM metres horizontally while rising riseM metres (negative = descent). */
    public static double seconds(double lengthM, double riseM) {
        if (lengthM < 0.01) return 0;
        double slope = Math.max(-0.7, Math.min(0.7, riseM / lengthM));   // clamp noisy data
        double metresPerSecond = speedKmh(slope) * 1000.0 / 3600.0;
        return lengthM / metresPerSecond;
    }
}