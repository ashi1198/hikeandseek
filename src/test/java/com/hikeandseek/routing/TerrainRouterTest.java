package com.hikeandseek.routing;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class TerrainRouterTest {

    private static final int N = 21;                 // 21 x 21 grid, 20 gaps of 0.05 degree
    private static final short VOID = -32768;        // "no data" marker

    private static double lat(int row) { return 31 - row / 20.0; }
    private static double lon(int col) { return 78 + col / 20.0; }

    private static short[] flat() {
        short[] d = new short[N * N];
        Arrays.fill(d, (short) 1000);
        return d;
    }

    /** A wall down column 10 made of wallValue, except for one open cell at gapRow (-1 = no gap). */
    private static short[] withWall(short wallValue, int gapRow) {
        short[] d = flat();
        for (int row = 0; row < N; row++) {
            if (row != gapRow) d[row * N + 10] = wallValue;
        }
        return d;
    }

    private static Route route(short[] data, int r1, int c1, int r2, int c2) {
        HgtTile tile = new HgtTile(data, 30, 78);
        return new TerrainRouter(tile).route(lat(r1), lon(c1), lat(r2), lon(c2));
    }

    @Test
    void flatGroundRouteIsAlmostTheStraightLine() {
        Route r = route(flat(), 10, 2, 10, 18);
        double straight = GeoUtil.haversine(lat(10), lon(2), lat(10), lon(18));
        assertFalse(r.points().isEmpty());
        assertEquals(straight, r.meters(), straight * 0.01);
    }

    @Test
    void routeStartsAndEndsAtTheRequestedCells() {
        Route r = route(flat(), 10, 2, 10, 18);
        assertEquals(lat(10), r.points().get(0).lat(), 1e-9);
        assertEquals(lon(2), r.points().get(0).lon(), 1e-9);
        LatLon last = r.points().get(r.points().size() - 1);
        assertEquals(lat(10), last.lat(), 1e-9);
        assertEquals(lon(18), last.lon(), 1e-9);
    }

    @Test
    void startEqualsGoalGivesOnePoint() {
        Route r = route(flat(), 10, 10, 10, 10);
        assertEquals(1, r.points().size());
        assertEquals(0, r.meters(), 1e-9);
    }

    @Test
    void voidWallWithAGapForcesADetourThroughTheGap() {
        Route r = route(withWall(VOID, 3), 10, 2, 10, 18);
        double straight = GeoUtil.haversine(lat(10), lon(2), lat(10), lon(18));
        assertFalse(r.points().isEmpty());
        assertTrue(r.meters() > straight * 1.05);                  // clearly longer than straight

        boolean crossed = false;
        for (LatLon p : r.points()) {
            if (Math.abs(p.lon() - lon(10)) < 1e-9) {              // every point in the wall column...
                crossed = true;
                assertEquals(lat(3), p.lat(), 1e-9);               // ...must be the gap cell
            }
        }
        assertTrue(crossed);
    }

    @Test
    void steepRidgeIsNotCrossedEither() {
        // ridge cells at 9000 m next to 1000 m ground: slope above 0.7 even for diagonal steps
        Route r = route(withWall((short) 9000, 3), 10, 2, 10, 18);
        assertFalse(r.points().isEmpty());
        for (LatLon p : r.points()) {
            if (Math.abs(p.lon() - lon(10)) < 1e-9) {
                assertEquals(lat(3), p.lat(), 1e-9);
            }
        }
    }

    @Test
    void fullWallMeansNoRoute() {
        assertTrue(route(withWall(VOID, -1), 10, 2, 10, 18).points().isEmpty());
    }

    @Test
    void startOnAVoidCellGivesNoRoute() {
        short[] d = flat();
        d[10 * N + 2] = VOID;
        assertTrue(route(d, 10, 2, 10, 18).points().isEmpty());
    }

    @Test
    void outsideTheTileGivesNoRoute() {
        HgtTile tile = new HgtTile(flat(), 30, 78);
        Route r = new TerrainRouter(tile).route(32.0, 78.5, lat(10), lon(10));
        assertTrue(r.points().isEmpty());
    }

    @Test
    void uphillTakesLongerThanTheSameWalkDownhill() {
        short[] d = new short[N * N];
        for (int row = 0; row < N; row++)
            for (int col = 0; col < N; col++)
                d[row * N + col] = (short) (1000 + 100 * col);     // rises towards the east
        Route up = route(d, 10, 2, 10, 18);                        // west to east: uphill
        Route down = route(d, 10, 18, 10, 2);                      // east to west: downhill
        assertTrue(up.seconds() > down.seconds());
        assertTrue(up.ascent() > down.ascent());
    }
}