package traffic_simulation_spring.traffic_simulation_spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import traffic_simulation_spring.traffic_simulation_spring.algorithm.EdmondsKarp;
import traffic_simulation_spring.traffic_simulation_spring.algorithm.FordFulkerson;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class MaxFlowService {
    private final FordFulkerson fordFulkerson;
    private final EdmondsKarp edmondsKarp;

    public static final String[] NODES = {"A", "B", "C", "D", "E", "F", "G", "H", "T"};
    public static final int NODE_COUNT = 9;
    public static final int SOURCE = 0;
    public static final int SINK = 8;

    public static final int[][] EDGES = {
            {0, 1}, {0, 2}, {0, 3},
            {1, 4}, {1, 5},
            {2, 4}, {2, 5},
            {3, 5},
            {4, 6}, {4, 7},
            {5, 7},
            {6, 8}, {7, 8}
    };

    public int[][] buildGraph(Map<String, Integer> capacities) {
        int[][] graph = new int[NODE_COUNT][NODE_COUNT];
        for (int[] edge : EDGES) {
            String key = NODES[edge[0]] + "->" + NODES[edge[1]];
            Integer cap = capacities.get(key);
            if (cap == null || cap < 1) {
                throw new IllegalArgumentException("Missing or invalid capacity for edge: " + key);
            }
            graph[edge[0]][edge[1]] = cap;
        }
        return graph;
    }

    public AlgorithmResult runFordFulkerson(int[][] graph) {
        long start = System.currentTimeMillis();
        int flow = fordFulkerson.maxFlow(graph, NODE_COUNT, SOURCE, SINK);
        long elapsed = System.currentTimeMillis() - start;
        return new AlgorithmResult(flow, elapsed);
    }

    public AlgorithmResult runEdmondsKarp(int[][] graph) {
        long start = System.currentTimeMillis();
        int flow = edmondsKarp.maxFlow(graph, NODE_COUNT, SOURCE, SINK);
        long elapsed = System.currentTimeMillis() - start;
        return new AlgorithmResult(flow, elapsed);
    }

    public record AlgorithmResult(int maxFlow, long timeMs) {}

}
