package com.hikeandseek.routing;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class Phase3Main {
    public static void main(String[] args) throws Exception {
        HgtTile tile = new HgtTile(Path.of("data/N30E078.hgt"), 30, 78);
        Terrain terrain = new Terrain(tile);
        terrain.addTrails(OsmLoader.load(Path.of("data/trails.json")));
        Path waterFile = Path.of("data/water.json");
        if (Files.exists(waterFile)) terrain.addWater(OsmLoader.load(waterFile));

        TerrainRouter router = new TerrainRouter(terrain);

        // Start at the trail's start. For the goal, click a spot in Google Maps that is OFF the trail
        // and paste its coordinates here, so the router has a real choice to make.
        double startLat = 30.4625762, startLon = 78.7012822;
        double goalLat = 30.5104923, goalLon = 78.6421752;

        for (Profile p : List.of(Profile.FASTEST, Profile.EASIEST, Profile.FEWEST_OBSTACLES)) {
            Route r = router.route(startLat, startLon, goalLat, goalLon, p);
            if (r.points().isEmpty()) {
                System.out.println(p.name() + ": no route");
                continue;
            }
            System.out.println(String.format(Locale.ROOT,
                    "%-17s %6.2f km  %5.0f min  ascent %4.0f m  on trail %3.0f%%  water crossings %d",
                    p.name(), r.meters() / 1000, r.seconds() / 60, r.ascent(),
                    r.trailShare() * 100, r.waterCrossings()));
            GeoJsonWriter.write(Path.of("out/route-" + p.name() + ".geojson"),
                    GeoJsonWriter.lineString(r.points()));
        }
    }
}