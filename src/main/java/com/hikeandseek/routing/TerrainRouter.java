package com.hikeandseek.routing;

import java.util.*;

public class TerrainRouter {

    private static final int PAD_CELLS = 100;
    // The best possible pace anywhere is Tobler's 6 km/h on a mapped trail: 3.6 / 6 = 0.6 s per metre.
    // The heuristic must not overestimate, so it uses this. (Every profile must keep offTrailFactor <= 1.)
    private static final double MIN_SECONDS_PER_METRE = 3.6 / 6.0;

    private record QItem(int idx, double f) {}

    private final Terrain terrain;
    private final HgtTile tile;

    public TerrainRouter(Terrain terrain) {
        this.terrain = terrain;
        this.tile = terrain.tile();
    }

    public TerrainRouter(HgtTile tile) { this(new Terrain(tile)); }   // no trails, no water

    public Route route(double startLat, double startLon, double goalLat, double goalLon) {
        return route(startLat, startLon, goalLat, goalLon, Profile.FASTEST);
    }

    public Route route(double startLat, double startLon, double goalLat, double goalLon, Profile p) {
        int n = tile.size();

        int sr = (int) Math.round(tile.rowOf(startLat));
        int sc = (int) Math.round(tile.colOf(startLon));
        int gr = (int) Math.round(tile.rowOf(goalLat));
        int gc = (int) Math.round(tile.colOf(goalLon));
        if (!inTile(sr, sc) || !inTile(gr, gc)) return Route.empty();
        if (Double.isNaN(tile.heightAt(sr, sc)) || Double.isNaN(tile.heightAt(gr, gc))) return Route.empty();

        int rMin = Math.max(0, Math.min(sr, gr) - PAD_CELLS);
        int rMax = Math.min(n - 1, Math.max(sr, gr) + PAD_CELLS);
        int cMin = Math.max(0, Math.min(sc, gc) - PAD_CELLS);
        int cMax = Math.min(n - 1, Math.max(sc, gc) + PAD_CELLS);
        int h = rMax - rMin + 1;
        int w = cMax - cMin + 1;

        double stepDeg = 1.0 / (n - 1);
        double midLat = tile.latOf((rMin + rMax) / 2);
        double lon0 = tile.lonOf(cMin);
        double dy = GeoUtil.haversine(midLat, lon0, midLat + stepDeg, lon0);
        double dx = GeoUtil.haversine(midLat, lon0, midLat, lon0 + stepDeg);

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

        while (!open.isEmpty()) {
            int cur = open.poll().idx();
            if (cur == goalIdx) break;
            if (closed[cur]) continue;
            closed[cur] = true;

            int r = rMin + cur / w;
            int c = cMin + cur % w;
            double hCur = tile.heightAt(r, c);

            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr == 0 && dc == 0) continue;
                    int nr = r + dr, nc = c + dc;
                    if (nr < rMin || nr > rMax || nc < cMin || nc > cMax) continue;
                    int nIdx = (nr - rMin) * w + (nc - cMin);
                    if (closed[nIdx]) continue;

                    double hNext = tile.heightAt(nr, nc);
                    if (Double.isNaN(hNext)) continue;
                    double horizontal = Math.hypot(dr * dy, dc * dx);
                    double rise = hNext - hCur;
                    double slope = Math.abs(rise / horizontal);

                    // a step between two trail cells follows a mapped trail: trust it
                    boolean onTrail = terrain.isTrail(r, c) && terrain.isTrail(nr, nc);
                    if (!onTrail && slope > p.maxSlope()) continue;           // too steep off trail: blocked

                    double cost = Tobler.seconds(horizontal, rise) / (onTrail ? 1.0 : p.offTrailFactor());
                    if (slope > p.steepSlope()) cost += p.steepPenaltyPerMetre() * horizontal;
                    if (terrain.isWater(nr, nc) && !terrain.isTrail(nr, nc)) {   // a trail over water counts as a bridge/ford
                        cost += p.waterPenaltySeconds();
                    }

                    double tentative = gScore[cur] + cost;
                    if (tentative < gScore[nIdx]) {
                        gScore[nIdx] = tentative;
                        cameFrom[nIdx] = cur;
                        open.add(new QItem(nIdx, tentative + heuristic(nr, nc, gr, gc, dy, dx)));
                    }
                }
            }
        }

        if (Double.isInfinite(gScore[goalIdx])) return Route.empty();

        LinkedList<Integer> cells = new LinkedList<>();
        for (int i = goalIdx; i != -1; i = cameFrom[i]) cells.addFirst(i);

        List<LatLon> points = new ArrayList<>();
        double meters = 0, ascent = 0, trailMeters = 0,walkSeconds=0;
        int crossings = 0;
        int prevR = 0, prevC = 0;
        double prevLat = 0, prevLon = 0, prevHeight = 0;
        boolean prevInWater = false, first = true;
        for (int idx : cells) {
            int r = rMin + idx / w;
            int c = cMin + idx % w;
            double lat = tile.latOf(r), lon = tile.lonOf(c), height = tile.heightAt(r, c);
            boolean inWater = terrain.isWater(r, c) && !terrain.isTrail(r, c);
            if (!first) {
                double d = GeoUtil.haversine(prevLat, prevLon, lat, lon);
                meters += d;
                if (height > prevHeight) ascent += height - prevHeight;
                if (terrain.isTrail(prevR, prevC) && terrain.isTrail(r, c)) trailMeters += d;
                if (inWater && !prevInWater) crossings++;
                int stepR = r - prevR, stepC = c - prevC;
                double horizontal = Math.hypot(stepR * dy, stepC * dx);
                boolean stepOnTrail = terrain.isTrail(prevR, prevC) && terrain.isTrail(r, c);
                walkSeconds += Tobler.seconds(horizontal, height - prevHeight)
                        / (stepOnTrail ? 1.0 : p.offTrailFactor());
            }
            points.add(new LatLon(lat, lon));
            prevR = r; prevC = c; prevLat = lat; prevLon = lon; prevHeight = height;
            prevInWater = inWater;
            first = false;
        }
        return new Route(points, meters, walkSeconds, ascent, trailMeters, crossings, gScore[goalIdx]);
    }

    private boolean inTile(int r, int c) {
        int n = tile.size();
        return r >= 0 && r < n && c >= 0 && c < n;
    }

    private static double heuristic(int r, int c, int gr, int gc, double dy, double dx) {
        return Math.hypot((r - gr) * dy, (c - gc) * dx) * MIN_SECONDS_PER_METRE;
    }
}