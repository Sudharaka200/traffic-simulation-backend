package traffic_simulation_spring.traffic_simulation_spring.algorithm;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hibernate.validator.internal.util.Contracts.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FordFulkersonTest {

    private FordFulkerson ff;

    @BeforeEach
    void setUp() { ff = new FordFulkerson(); }

    @Test
    void simpleLinearPath_returnsCorrectFlow() {
        // A→B→T with caps 5, 3 → max flow = 3
        int[][] g = new int[3][3];
        g[0][1] = 5; g[1][2] = 3;
        assertEquals(3, ff.maxFlow(g, 3, 0, 2));
    }

    @Test
    void parallelPaths_returnsSum() {
        // A→B→T (cap 4) and A→C→T (cap 6) → max flow = 10
        int[][] g = new int[4][4];
        g[0][1] = 4; g[1][3] = 4;
        g[0][2] = 6; g[2][3] = 6;
        assertEquals(10, ff.maxFlow(g, 4, 0, 3));
    }

    @Test
    void bottleneckEdge_limitsFlow() {
        int[][] g = new int[3][3];
        g[0][1] = 100; g[1][2] = 1;
        assertEquals(1, ff.maxFlow(g, 3, 0, 2));
    }

    @Test
    void noPath_returnsZero() {
        int[][] g = new int[3][3];
        assertEquals(0, ff.maxFlow(g, 3, 0, 2));
    }

    @Test
    void invalidSource_throwsException() {
        int[][] g = new int[3][3];
        assertThrows(IllegalArgumentException.class, () -> ff.maxFlow(g, 3, -1, 2));
    }

    @Test
    void nullGraph_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> ff.maxFlow(null, 3, 0, 2));
    }

    @Test
    void fullTrafficNetwork_returnsExpected() {
        int[][] g = new int[9][9];
        int[][] edges = {
                {0,1},{0,2},{0,3},{1,4},{1,5},{2,4},{2,5},{3,5},{4,6},{4,7},{5,7},{6,8},{7,8}
        };
        for (int[] e : edges) g[e[0]][e[1]] = 10;
        int flow = ff.maxFlow(g, 9, 0, 8);
        assertTrue(flow > 0 && flow <= 30, "Flow should be between 1 and 30");
    }
}
