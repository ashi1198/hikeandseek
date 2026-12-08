package com.hikeandseek.routing;

import java.util.*;

public class TerrainRouter {

    public static final double MAX_SLOPE = 0.7;           // about 35 degrees; steeper steps are blocked
    public static final double OFF_TRAIL_FACTOR = 0.6;    // Tobler: off-path speed is 0.6 x path speed
    private static final int PAD_CELLS = 100;             // margin around start/goal in the search window

    // Fastest possible off-trail pace: Tobler's max is 6 km/h, times 0.6. In seconds per metre: 3.6 / (6 * 0.6) = 1.0
    private static final double MIN_SECONDS_PER_METRE = 3.6 / (6.0 * OFF_TRAIL_FACTOR);

    private record QItem(int idx, double f) {}

    private final HgtTile tile;

    public TerrainRouter(HgtTile tile) {
        this.tile = tile;
    }

    public Route route(double startLat, double startLon, double goalLat, double goalLon) {
        int n = tile.size();

        // 1. lat/lon -> nearest grid cell
        int sr = (int) Math.round(tile.rowOf(startLat));
        int sc = (int) Math.round(tile.colOf(startLon));
        int gr = (int) Math.round(tile.rowOf(goalLat));
        int gc = (int) Math.round(tile.colOf(goalLon));
        if (!inTile(sr, sc) || !inTile(gr, gc)) return Route.empty();
        if (Double.isNaN(tile.heightAt(sr, sc)) || Double.isNaN(tile.heightAt(gr, gc))) return Route.empty();

        // 2. search window: a box around start and goal, plus padding
        int rMin = Math.max(0, Math.min(sr, gr) - PAD_CELLS);
        int rMax = Math.min(n - 1, Math.max(sr, gr) + PAD_CELLS);
        int cMin = Math.max(0, Math.min(sc, gc) - PAD_CELLS);
        int cMax = Math.min(n - 1, Math.max(sc, gc) + PAD_CELLS);
        int h = rMax - rMin + 1;
        int w = cMax - cMin + 1;

        // 3. metres per cell: north-south (dy) and east-west (dx)
        double stepDeg = 1.0 / (n - 1);
        double midLat = tile.latOf((rMin + rMax) / 2);
        double lon0 = tile.lonOf(cMin);
        double dy = GeoUtil.haversine(midLat, lon0, midLat + stepDeg, lon0);
        double dx = GeoUtil.haversine(midLat, lon0, midLat, lon0 + stepDeg);

        // 4. arrays instead of maps; a cell (r, c) has index (r - rMin) * w + (c - cMin)
        double[] gScore = new double[h * w];
        Arrays.fill(gScore, Double.POSITIVE_INFINITY);
        int[] cameFrom = new int[h * w];
        Arrays.fill(cameFrom, -1);
        boolean[] closed = new boolean[h * w];
        PriorityQueue<QItem> open = new PriorityQueue<>(Comparator.comparingDouble(QItem::f));

        int startIdx = (sr - rMin) * w + (sc - cMin);
        int goalIdx = (gr - rMin) * w + (gc - cMin);
        gScore[startIdx] = 0;
        open.add(new QItem(startIdx, heuristic(sr, sc, gr, gc, dy, dx)));

        // 6. main loop (same shape as AStar)
        while (!open.isEmpty()) {
            int cur = open.poll().idx();
            if (cur == goalIdx) break;
            if (closed[cur]) continue;           // stale duplicate
            closed[cur] = true;

            int r = rMin + cur / w;              // index -> row and column
            int c = cMin + cur % w;
            double hCur = tile.heightAt(r, c);

            // 7. the 8 neighbours
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) continue;
                    int nr = r + dr, nc = c + dc;
                    if (nr < rMin || nr > rMax || nc < cMin || nc > cMax) continue;   // outside the window
                    int nIdx = (nr - rMin) * w + (nc - cMin);
                    if (closed[nIdx]) continue;

                    // 8. step cost, and blocking
                    double hNext = tile.heightAt(nr, nc);
                    if (Double.isNaN(hNext)) continue;                    // no data: blocked
                    double horizontal = Math.hypot(dr * dy, dc * dx);     // metres along the ground
                    double rise = hNext - hCur;
                    if (Math.abs(rise / horizontal) > MAX_SLOPE) continue; // too steep: blocked

                    double cost = Tobler.seconds(horizontal, rise) / OFF_TRAIL_FACTOR;
                    double tentative = gScore[cur] + cost;
                    if (tentative < gScore[nIdx]) {
                        gScore[nIdx] = tentative;
                        cameFrom[nIdx] = cur;
                        open.add(new QItem(nIdx, tentative + heuristic(nr, nc, gr, gc, dy, dx)));
                    }
                }
            }
        }

        if (Double.isInfinite(gScore[goalIdx])) return Route.empty();   // goal never reached

        // 9. rebuild the path by following cameFrom back from the goal
        LinkedList<Integer> cells = new LinkedList<>();
        for (int i = goalIdx; i != -1; i = cameFrom[i]) {
            cells.addFirst(i);
        }

        // 10. cells -> lat/lon, plus totals
        List<LatLon> points = new ArrayList<>();
        double meters = 0, ascent = 0;
        double prevLat = 0, prevLon = 0, prevHeight = 0;
        boolean first = true;
        for (int idx : cells) {
            int r = rMin + idx / w;
            int c = cMin + idx % w;
            double lat = tile.latOf(r), lon = tile.lonOf(c), height = tile.heightAt(r, c);
            if (!first) {
                meters += GeoUtil.haversine(prevLat, prevLon, lat, lon);
                if (height > prevHeight) ascent += height - prevHeight;
            }
            points.add(new LatLon(lat, lon));
            prevLat = lat; prevLon = lon; prevHeight = height;
            first = false;
        }
        return new Route(points, meters, gScore[goalIdx], ascent);
    }

    private boolean inTile(int r, int c) {
        int n = tile.size();
        return r >= 0 && r < n && c >= 0 && c < n;
    }

    // 5. straight-line time estimate to the goal; never overestimates
    private static double heuristic(int r, int c, int gr, int gc, double dy, double dx) {
        return Math.hypot((r - gr) * dy, (c - gc) * dx) * MIN_SECONDS_PER_METRE;
    }
}