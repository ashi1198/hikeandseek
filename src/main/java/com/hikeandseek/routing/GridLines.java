package com.hikeandseek.routing;

public final class GridLines {

    @FunctionalInterface
    public interface CellVisitor { void visit(int row, int col); }

    /** Calls visitor for every cell on the straight line from (r0,c0) to (r1,c1), both ends included. */
    public static void line(int r0, int c0, int r1, int c1, CellVisitor visitor) {
        int dr = Math.abs(r1 - r0), dc = Math.abs(c1 - c0);
        int stepR = r0 < r1 ? 1 : -1, stepC = c0 < c1 ? 1 : -1;
        int err = dc - dr;                       // how far the line has drifted from the ideal path
        int r = r0, c = c0;
        while (true) {
            visitor.visit(r, c);
            if (r == r1 && c == c1) return;
            int e2 = 2 * err;
            if (e2 > -dr) { err -= dr; c += stepC; }   // step sideways
            if (e2 < dc)  { err += dc; r += stepR; }   // step down or up
        }
    }
}