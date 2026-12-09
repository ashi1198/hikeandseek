package com.hikeandseek.routing;

public class Terrain {
    private final HgtTile tile;
    private final boolean[] trail;
    private final boolean[] water;

    public Terrain(HgtTile tile) {
        this.tile = tile;
        int n = tile.size();
        this.trail = new boolean[n * n];     // one flag per grid cell
        this.water = new boolean[n * n];
    }

    public HgtTile tile() { return tile; }
    public boolean isTrail(int r, int c) { return trail[r * tile.size() + c]; }
    public boolean isWater(int r, int c) { return water[r * tile.size() + c]; }

    public void addTrails(Graph g) { burn(g, trail); }
    public void addWater(Graph g)  { burn(g, water); }

    /** Draws every edge of the graph onto the grid by marking the cells each segment passes through. */
    private void burn(Graph g, boolean[] layer) {
        int n = tile.size();
        g.forEachEdge((a, b) -> {
            int r0 = (int) Math.round(tile.rowOf(a.lat()));
            int c0 = (int) Math.round(tile.colOf(a.lon()));
            int r1 = (int) Math.round(tile.rowOf(b.lat()));
            int c1 = (int) Math.round(tile.colOf(b.lon()));
            if (!inTile(r0, c0) || !inTile(r1, c1)) return;      // ignore segments outside this tile
            GridLines.line(r0, c0, r1, c1, (r, c) -> layer[r * n + c] = true);
        });
    }

    private boolean inTile(int r, int c) {
        int n = tile.size();
        return r >= 0 && r < n && c >= 0 && c < n;
    }
    public int trailCells() { int k = 0; for (boolean b : trail) if (b) k++; return k; }
    public int waterCells() { int k = 0; for (boolean b : water) if (b) k++; return k; }

    public String trailCellsGeoJson() { return cellsGeoJson(trail); }
    public String waterCellsGeoJson() { return cellsGeoJson(water); }

    private String cellsGeoJson(boolean[] layer) {
        int n = tile.size();
        StringBuilder sb = new StringBuilder(
                "{\"type\":\"Feature\",\"properties\":{},\"geometry\":{\"type\":\"MultiPoint\",\"coordinates\":[");
        boolean first = true;
        for (int i = 0; i < layer.length; i++) {
            if (!layer[i]) continue;
            if (!first) sb.append(',');
            sb.append('[').append(tile.lonOf(i % n)).append(',').append(tile.latOf(i / n)).append(']');
            first = false;
        }
        return sb.append("]}}").toString();
    }
}