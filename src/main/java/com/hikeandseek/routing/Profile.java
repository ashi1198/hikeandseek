package com.hikeandseek.routing;

public record Profile(String name,
                      double maxSlope,              // steeper off-trail steps are blocked (rise / run)
                      double offTrailFactor,        // speed multiplier off trail (1.0 = same as on trail)
                      double waterPenaltySeconds,   // added each time a step enters a water cell
                      double steepSlope,            // above this slope, the extra penalty below applies
                      double steepPenaltyPerMetre) {// extra seconds per metre on steep ground

    // These numbers are starting guesses. Tune them by looking at the routes they produce.
    public static final Profile FASTEST =
            new Profile("fastest", 0.7, 0.6, 120, Double.POSITIVE_INFINITY, 0);
    public static final Profile EASIEST =
            new Profile("easiest", 0.5, 0.6, 300, 0.25, 2.0);
    public static final Profile FEWEST_OBSTACLES =
            new Profile("fewest-obstacles", 0.5, 0.6, 3000, 0.25, 2.0);
}