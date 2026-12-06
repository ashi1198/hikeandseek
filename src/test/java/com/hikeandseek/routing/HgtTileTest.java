package com.hikeandseek.routing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HgtTileTest {

    private HgtTile tile() {
        return new HgtTile(new short[]{
                100, 110, 120,
                200, 210, 220,
                300, 310, 320}, 30, 78);
    }

    @Test
    void sizeIsThree() {
        assertEquals(3, tile().size());
    }

    @Test
    void heightAtReadsCells() {
        assertEquals(100, tile().heightAt(0, 0), 1e-9);
        assertEquals(320, tile().heightAt(2, 2), 1e-9);
        assertEquals(210, tile().heightAt(1, 1), 1e-9);
    }

    @Test
    void rowZeroIsTheNorthEdge() {
        assertEquals(31, tile().latOf(0), 1e-9);
        assertEquals(30, tile().latOf(2), 1e-9);
        assertEquals(78, tile().lonOf(0), 1e-9);
        assertEquals(79, tile().lonOf(2), 1e-9);
    }

    @Test
    void cornersGiveTheCornerHeights() {
        HgtTile t = tile();
        assertEquals(100, t.elevation(31, 78), 1e-9);   // north-west
        assertEquals(120, t.elevation(31, 79), 1e-9);   // north-east
        assertEquals(300, t.elevation(30, 78), 1e-9);   // south-west
        assertEquals(320, t.elevation(30, 79), 1e-9);   // south-east, the clamp case
    }

    @Test
    void exactlyOnAGridPointGivesThatHeight() {
        assertEquals(210, tile().elevation(30.5, 78.5), 1e-9);
    }

    @Test
    void midpointOfTwoCellsIsTheirAverage() {
        assertEquals(105, tile().elevation(31, 78.25), 1e-9);   // between 100 and 110
    }

    @Test
    void centreOfASquareIsTheAverageOfFourCells() {
        assertEquals(155, tile().elevation(30.75, 78.25), 1e-9); // 100, 110, 200, 210
    }

    @Test
    void outsideTheTileIsNaN() {
        assertTrue(Double.isNaN(tile().elevation(32, 78)));
        assertTrue(Double.isNaN(tile().elevation(30.5, 77.9)));
    }

    @Test
    void voidCellsGiveNaN() {
        HgtTile t = new HgtTile(new short[]{
                100, 110, 120,
                200, -32768, 220,
                300, 310, 320}, 30, 78);
        assertTrue(Double.isNaN(t.heightAt(1, 1)));
        assertTrue(Double.isNaN(t.elevation(30.5, 78.5)));
    }

    @Test
    void nonSquareDataIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new HgtTile(new short[]{1, 2, 3, 4, 5}, 30, 78));
    }
}