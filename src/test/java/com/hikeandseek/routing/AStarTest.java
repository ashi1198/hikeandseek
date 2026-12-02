package com.hikeandseek.routing;



import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AStarTest {
    private static final long A = 1, B = 2, C = 3, D = 4;
    private Graph square;

    @BeforeEach
    void setUp() {
        square = new Graph();
        square.addNode(new Node(A, 30.000, 78.000));
        square.addNode(new Node(B, 30.000, 78.010));
        square.addNode(new Node(C, 30.030, 78.000));
        square.addNode(new Node(D, 30.010, 78.010));
        square.addEdge(A, B);
        square.addEdge(B, D);
        square.addEdge(A, C);
        square.addEdge(C, D);
    }

    @Test
    void takesTheShorterRoute() {
        assertEquals(List.of(A, B, D), AStar.shortestPath(square, A, D));
    }

    @Test
    void reverseRouteWorksToo() {
        assertEquals(List.of(D, B, A), AStar.shortestPath(square, D, A));
    }

    @Test
    void startEqualsGoalGivesSingleNode() {
        assertEquals(List.of(A), AStar.shortestPath(square, A, A));
    }

    @Test
    void unknownNodeGivesEmptyList() {
        assertTrue(AStar.shortestPath(square, A, 999).isEmpty());
        assertTrue(AStar.shortestPath(square, 999, A).isEmpty());
    }

    @Test
    void disconnectedGoalGivesEmptyList() {
        square.addNode(new Node(5, 31.0, 79.0));
        square.addNode(new Node(6, 31.001, 79.0));
        square.addEdge(5, 6);
        assertTrue(AStar.shortestPath(square, A, 5).isEmpty());
    }

    @Test
    void laterShorterPathUpdatesTheCost() {
        Graph g = new Graph();
        for (long id = 1; id <= 4; id++) g.addNode(new Node(id, 30.0, 78.0)); // same spot, so h = 0
        g.addEdge(1, 3, 10);   // S -> X direct, long
        g.addEdge(1, 2, 3);    // S -> Y
        g.addEdge(2, 3, 4);    // Y -> X, so S-Y-X costs 7
        g.addEdge(3, 4, 1);    // X -> goal
        assertEquals(List.of(1L, 2L, 3L, 4L), AStar.shortestPath(g, 1, 4));
    }

    @Test
    void sameLengthAsDijkstraStyleSearch() {
        // pathLength of the A* result should equal the direct route A-B-D
        double expected = square.pathLength(List.of(A, B, D));
        assertEquals(expected, square.pathLength(AStar.shortestPath(square, A, D)), 1e-6);
    }
}