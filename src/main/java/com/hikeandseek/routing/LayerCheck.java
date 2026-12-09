package com.hikeandseek.routing;

import java.nio.file.Path;

public class LayerCheck {
    public static void main(String[] args) throws Exception {
        HgtTile tile = new HgtTile(Path.of("data/N30E078.hgt"), 30, 78);
        Terrain terrain = new Terrain(tile);
        terrain.addTrails(OsmLoader.load(Path.of("data/trails.json")));
        System.out.println("trail cells: " + terrain.trailCells());
        GeoJsonWriter.write(Path.of("out/trail-cells.geojson"), terrain.trailCellsGeoJson());
        terrain.addWater(OsmLoader.load(Path.of("data/water.json")));
        System.out.println("water cells: " + terrain.waterCells());
        GeoJsonWriter.write(Path.of("out/water-cells.geojson"), terrain.waterCellsGeoJson());
    }
}