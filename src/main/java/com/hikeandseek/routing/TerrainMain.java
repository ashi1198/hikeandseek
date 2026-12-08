package com.hikeandseek.routing;

import java.nio.file.Path;

public class TerrainMain {
    public static void main(String[] args) throws Exception {
        HgtTile tile = new HgtTile(Path.of("data/N30E078.hgt"), 30, 78);
        Route r = new TerrainRouter(tile).route(30.4625762, 78.7012822, 30.5104923, 78.6421752);
        if (r.points().isEmpty()) { System.out.println("no route"); return; }
        System.out.println("points=" + r.points().size() + ", meters=" + r.meters()
                + ", minutes=" + r.seconds() / 60 + ", ascent=" + r.ascent());
        GeoJsonWriter.write(Path.of("out/terrain-route.geojson"), GeoJsonWriter.lineString(r.points()));
    }
}