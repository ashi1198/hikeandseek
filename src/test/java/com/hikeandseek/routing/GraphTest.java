package com.hikeandseek.routing;


 import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GraphTest {

    private static final long A = 1, B = 2, C = 3;
    private Graph g;

    // A(30.000) -- B(30.001) -- C(30.002), all at longitude 78
    @BeforeEach
    void setUp() {
        g = new Graph();
        g.addNode(new Node(A, 30.000, 78.0));
        g.addNode(new Node(B, 30.001, 78.0));
        g.addNode(new Node(C, 30.002, 78.0));
        g.addEdge(A, B);
        g.addEdge(B, C);
    }

    // ---- counts ----

    @Test
    void nodeCountIsThree() {
        assertEquals(3, g.nodeCount());
    }

    @Test
    void edgeCountIsTwo() {
        assertEquals(2, g.edgeCount());
    }

    @Test
    void nodesWithoutEdgesAreNotCounted() {
        g.addNode(new Node(99, 31.0, 79.0));   // added but never connected
        assertEquals(3, g.nodeCount());
    }

    // ---- neighbours ----

    @Test
    void middleNodeHasTwoNeighbours() {
        assertEquals(2, g.neighbors(B).size());
    }

    @Test
    void endNodesHaveOneNeighbour() {
        assertEquals(1, g.neighbors(A).size());
        assertEquals(1, g.neighbors(C).size());
    }

    @Test
    void edgesWorkInBothDirections() {
        assertTrue(g.neighbors(A).stream().anyMatch(e -> e.to() == B));
        assertTrue(g.neighbors(B).stream().anyMatch(e -> e.to() == A));
    }

    @Test
    void edgeLengthIsTheHaversineDistance() {
        // 0.001 degrees of latitude is about 111.19 m
        Edge ab = g.neighbors(A).get(0);
        assertEquals(B, ab.to());
        assertEquals(111.19, ab.length(), 0.1);
    }

    @Test
    void junctionNodeCanHaveThreeNeighbours() {
        g.addNode(new Node(4, 30.001, 78.001));
        g.addEdge(B, 4);
        assertEquals(3, g.neighbors(B).size());
    }

    @Test
    void neighboursOfUnknownIdIsEmptyAndDoesNotCrash() {
        assertTrue(g.neighbors(12345).isEmpty());
    }

    // ---- getNode ----

    @Test
    void getNodeReturnsTheNodeById() {
        Node n = g.getNode(B);
        assertNotNull(n);
        assertEquals(30.001, n.lat(), 1e-9);
        assertEquals(78.0, n.lon(), 1e-9);
    }

    @Test
    void getNodeOfUnknownIdIsNull() {
        assertNull(g.getNode(12345));
    }

    // ---- addEdge failures ----

    @Test
    void addEdgeReturnsFalseWhenANodeIsMissing() {
        assertFalse(g.addEdge(A, 99));
        assertFalse(g.addEdge(99, A));
    }

    @Test
    void failedAddEdgeChangesNothing() {
        g.addEdge(A, 99);
        assertEquals(2, g.edgeCount());
        assertEquals(1, g.neighbors(A).size());
    }

    // ---- nearest ----

    @Test
    void nearestFindsTheClosestNode() {
        assertEquals(C, g.nearest(30.0021, 78.0).id());
        assertEquals(A, g.nearest(29.999, 78.0).id());
        assertEquals(B, g.nearest(30.001, 78.0002).id());
    }

    @Test
    void nearestIgnoresNodesWithNoEdges() {
        g.addNode(new Node(99, 30.0025, 78.0));   // closest to the query, but isolated
        assertEquals(C, g.nearest(30.0025, 78.0).id());
    }

    // ---- pathLength ----

    @Test
    void pathLengthOfTwoSegmentsIsAbout222Metres() {
        assertEquals(222.39, g.pathLength(List.of(A, B, C)), 0.2);
    }

    @Test
    void pathLengthOfOneNodeOrNoNodesIsZero() {
        assertEquals(0, g.pathLength(List.of(A)), 1e-9);
        assertEquals(0, g.pathLength(List.of()), 1e-9);
    }
}