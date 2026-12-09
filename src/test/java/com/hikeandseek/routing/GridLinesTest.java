package com.hikeandseek.routing;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class GridLinesTest {
    private List<int[]> cells(int r0, int c0, int r1, int c1) {
        List<int[]> out = new ArrayList<>();
        GridLines.line(r0, c0, r1, c1, (r, c) -> out.add(new int[]{r, c}));
        return out;
    }

    @Test
    void singlePoint() {
        assertEquals(1, cells(3, 3, 3, 3).size());
    }

    @Test
    void horizontalLineVisitsEveryCell() {
        List<int[]> c = cells(2, 1, 2, 5);
        assertEquals(5, c.size());
        for (int i = 0; i < 5; i++) {
            assertEquals(2, c.get(i)[0]);
            assertEquals(1 + i, c.get(i)[1]);
        }
    }

    @Test
    void diagonalLineStaysOnTheDiagonal() {
        List<int[]> c = cells(0, 0, 3, 3);
        assertEquals(4, c.size());
        for (int[] cell : c) assertEquals(cell[0], cell[1]);
    }

    @Test
    void worksInBothDirections() {
        List<int[]> c = cells(10, 3, 0, 0);
        assertArrayEquals(new int[]{10, 3}, c.get(0));
        assertArrayEquals(new int[]{0, 0}, c.get(c.size() - 1));
    }

    @Test
    void consecutiveCellsAlwaysTouch() {
        List<int[]> c = cells(0, 0, 10, 3);
        for (int i = 1; i < c.size(); i++) {
            assertTrue(Math.abs(c.get(i)[0] - c.get(i - 1)[0]) <= 1);
            assertTrue(Math.abs(c.get(i)[1] - c.get(i - 1)[1]) <= 1);
        }
    }
}