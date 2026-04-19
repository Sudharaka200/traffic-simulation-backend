package traffic_simulation_spring.traffic_simulation_spring.algorithm;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

@Component
public class EdmondsKarp {
    public  int maxFlow(int[][] graph, int nodeCount, int source, int sink) {
        if (graph ==  null || nodeCount <= 0) {
            throw new IllegalArgumentException("Invalid graph parameters");
        }

        if (source < 0 || source >= nodeCount || sink < 0 || sink >= nodeCount) {
            throw new IllegalArgumentException("Source or sink index not Out of bounds");
        }
        int[][] residual = copyGraph(graph, nodeCount);
        int totalFlow = 0;

        while (true) {
            int[] parent = new int[nodeCount];
            Arrays.fill(parent, -1);
            boolean found = bfs(residual, nodeCount, source, sink, parent);
            if (!found) break;

            // Find min capacity along shortest
            int pathFlow = Integer.MAX_VALUE;
            for (int v = sink; v != source; v = parent[v]) {
                int u = parent[v];
                pathFlow = Math.min(pathFlow, residual[u][v]);
            }

            // Update residual capacities
            for (int v = sink; v != source; v = parent[v]) {
                int u = parent[v];
                residual[u][v] -= pathFlow;
                residual[v][u] += pathFlow;
            }

            totalFlow += pathFlow;
        }

        return totalFlow;
    }

    private boolean bfs(int[][] residual, int nodeCount, int source, int sink, int[] parent) {
        boolean[] visited = new boolean[nodeCount];
        Queue<Integer> queue = new LinkedList<>();
        queue.offer(source);
        visited[source] = true;

        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (int v = 0; v < nodeCount; v++) {
                if (!visited[v] && residual[u][v] > 0) {
                    visited[v] = true;
                    parent[v] = u;
                    if (v == sink) return true;
                    queue.offer(v);
                }
            }
        }
        return false;
    }

    private int[][] copyGraph(int[][] graph, int n) {
        int[][] copy = new int[n][n];
        for (int i = 0; i < n; i++) {
            copy[i] = Arrays.copyOf(graph[i], n);
        }
        return copy;
    }
}
