package com.hikeandseek.routing;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class TrailAndWaterTest {

    // 11 x 11 flat tile, every cell 1000 m, cells 0.1 degree apart; lat 30.5 is row 5, lon 78.5 is column 5
    private static HgtTile flatTile() {
        short[] d = new short[11 * 11];
        Arrays.fill(d, (short) 1000);
        return new HgtTile(d, 30, 78);
    }

    private static Graph line(double lat1, double lon1, double lat2, double lon2) {
        Graph g = new Graph();
        g.addNode(new Node(1, lat1, lon1));
        g.addNode(new Node(2, lat2, lon2));
        g.addEdge(1, 2);
        return g;
    }

    @Test
    void trailLayerMarksTheCellsOnTheLine() {
        Terrain t = new Terrain(flatTile());
        t.addTrails(line(30.5, 78.1, 30.5, 78.9));         // row 5, columns 1 to 9
        assertTrue(t.isTrail(5, 1));
        assertTrue(t.isTrail(5, 5));
        assertTrue(t.isTrail(5, 9));
        assertFalse(t.isTrail(4, 5));
        assertFalse(t.isTrail(5, 0));
    }

    @Test
    void walkingOnATrailIsFasterThanOffTrail() {
        HgtTile tile = flatTile();
        Route off = new TerrainRouter(tile).route(30.5, 78.1, 30.5, 78.9);

        Terrain terrain = new Terrain(tile);
        terrain.addTrails(line(30.5, 78.1, 30.5, 78.9));
        Route on = new TerrainRouter(terrain).route(30.5, 78.1, 30.5, 78.9);

        assertEquals(off.seconds() * 0.6, on.seconds(), off.seconds() * 0.01);
        assertEquals(on.meters(), on.trailMeters(), 1);     // the whole route is on the trail
    }

    @Test
    void crossingWaterCostsThePenaltyAndIsCounted() {
        HgtTile tile = flatTile();
        Route dry = new TerrainRouter(tile).route(30.5, 78.1, 30.5, 78.9);

        Terrain terrain = new Terrain(tile);
        terrain.addWater(line(31.0, 78.5, 30.0, 78.5));    // a stream along column 5
        Route wet = new TerrainRouter(terrain).route(30.5, 78.1, 30.5, 78.9);

        assertEquals(1, wet.waterCrossings());
        assertEquals(dry.cost() + Profile.FASTEST.waterPenaltySeconds(), wet.cost(), 1);
    }

    @Test
    void aTrailAcrossTheStreamActsAsABridge() {
        Terrain terrain = new Terrain(flatTile());
        terrain.addTrails(line(30.5, 78.1, 30.5, 78.9));
        terrain.addWater(line(31.0, 78.5, 30.0, 78.5));
        Route r = new TerrainRouter(terrain).route(30.5, 78.1, 30.5, 78.9);
        assertEquals(0, r.waterCrossings());
    }
}