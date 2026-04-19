package traffic_simulation_spring.traffic_simulation_spring.algorithm;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EdmondsKarpTest {

    private EdmondsKarp ek;

    @BeforeEach
    void setUp() { ek = new EdmondsKarp(); }

    @Test
    void simpleLinearPath_returnsCorrectFlow() {
        int[][] g = new int[3][3];
        g[0][1] = 5; g[1][2] = 3;
        assertEquals(3, ek.maxFlow(g, 3, 0, 2));
    }

    @Test
    void parallelPaths_returnsSum() {
        int[][] g = new int[4][4];
        g[0][1] = 4; g[1][3] = 4;
        g[0][2] = 6; g[2][3] = 6;
        assertEquals(10, ek.maxFlow(g, 4, 0, 3));
    }

    @Test
    void agreesWithFordFulkerson_onFullNetwork() {
        FordFulkerson ff = new FordFulkerson();
        int[][] edges = {
                {0,1},{0,2},{0,3},{1,4},{1,5},{2,4},{2,5},{3,5},{4,6},{4,7},{5,7},{6,8},{7,8}
        };
        // Test with multiple capacity sets
        int[][] capSets = {{7,9,6,12,8,11,10,5,13,9,7,14,8},{5,5,5,5,5,5,5,5,5,5,5,5,5}};
        for (int[] caps : capSets) {
            int[][] g = new int[9][9];
            for (int i = 0; i < edges.length; i++) g[edges[i][0]][edges[i][1]] = caps[i];
            assertEquals(ff.maxFlow(g, 9, 0, 8), ek.maxFlow(g, 9, 0, 8),
                    "Ford-Fulkerson and Edmonds-Karp must agree");
        }
    }

    @Test
    void noPath_returnsZero() {
        int[][] g = new int[3][3];
        assertEquals(0, ek.maxFlow(g, 3, 0, 2));
    }

    @Test
    void invalidSink_throwsException() {
        int[][] g = new int[3][3];
        assertThrows(IllegalArgumentException.class, () -> ek.maxFlow(g, 3, 0, 99));
    }
}
