package com.hikeandseek.routing;



import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OsmLoaderTest {
    private Graph g;

    @BeforeEach
    void setUp() throws Exception {
        g = OsmLoader.load(Path.of(getClass().getResource("/tiny.json").toURI()));
    }

    @Test
    void loadsNodesAndEdges() {
        assertEquals(4, g.nodeCount());
        assertEquals(3, g.edgeCount());      // 1-2, 2-3, 2-4
    }

    @Test
    void sharedNodeBecomesAJunction() {
        assertEquals(3, g.neighbors(2).size());
    }

    @Test
    void segmentWithMissingNodeIsSkippedWithoutCrashing() {
        assertNull(g.getNode(99));
        assertEquals(1, g.neighbors(4).size());   // only the 2-4 edge exists
    }

    @Test
    void canRouteAcrossTwoWays() {
        assertEquals(List.of(1L, 2L, 4L), AStar.shortestPath(g, 1, 4));
    }
}