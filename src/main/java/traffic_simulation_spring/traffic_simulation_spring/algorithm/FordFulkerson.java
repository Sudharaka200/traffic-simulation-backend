package traffic_simulation_spring.traffic_simulation_spring.algorithm;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.ArrayDeque;
import java.util.Deque;

@Component
public class FordFulkerson {

    public int maxFlow(int[][] graph, int nodeCount, int source, int sink) {

        if (graph == null || nodeCount <= 0) {
            throw new IllegalArgumentException("Invalid graph parameters");
        }
        if (source < 0 || source >= nodeCount || sink < 0 || sink >= nodeCount) {
            throw new IllegalArgumentException("Source or sink index out of bounds");
        }

        int[][] residual = copyGraph(graph, nodeCount);
        int totalFlow = 0;

        while (true) {
            int[] parent = new int[nodeCount];
            Arrays.fill(parent, -1);

            boolean found = dfs(residual, nodeCount, source, sink, parent);

            if (!found) break;

            int pathFlow = Integer.MAX_VALUE;

            // Find minimum capacity in the path
            for (int v = sink; v != source; v = parent[v]) {
                int u = parent[v];
                pathFlow = Math.min(pathFlow, residual[u][v]);
            }

            // Update residual graph
            for (int v = sink; v != source; v = parent[v]) {
                int u = parent[v];
                residual[u][v] -= pathFlow;
                residual[v][u] += pathFlow;
            }

            totalFlow += pathFlow;
        }

        return totalFlow;
    }

    private boolean dfs(int[][] residual, int nodeCount, int source, int sink, int[] parent) {
        boolean[] visited = new boolean[nodeCount];
        Deque<Integer> stack = new ArrayDeque<>();

        stack.push(source);
        visited[source] = true;
        parent[source] = -1;

        while (!stack.isEmpty()) {
            int u = stack.pop();

            for (int v = 0; v < nodeCount; v++) {
                if (!visited[v] && residual[u][v] > 0) {
                    parent[v] = u;
                    visited[v] = true;

                    if (v == sink) {
                        return true;
                    }

                    stack.push(v);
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