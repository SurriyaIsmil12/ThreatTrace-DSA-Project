import java.util.ArrayList;
import java.util.Arrays;

public class Dijkstra {

    NetworkGraph graph;

    Dijkstra(NetworkGraph graph) {
        this.graph = graph;
    }

    int[] findShortestPath(String startName) {
        int size = graph.getSize();
        int[] dist = new int[size];        // shortest distance from start to each device
        boolean[] visited = new boolean[size]; // track visited devices

        // fill all distances with infinity first
        Arrays.fill(dist, Integer.MAX_VALUE);

        // distance from start to itself is 0
        int startIndex = graph.getIndex(startName);
        dist[startIndex] = 0;

        // repeat for all devices
        //edge relaxation
        for (int i = 0; i < size; i++) {
            // find unvisited device with smallest distance
            int u = -1;
            for (int j = 0; j < size; j++) {
                if (!visited[j] && (u == -1 || dist[j] < dist[u])) {
                    u = j;
                }
            }

            // mark it as visited
            visited[u] = true;

            // get its name
            String uName = graph.list.get(u).getName();

            // check all its neighbours
            for (int[] neighbour : graph.adjList.get(uName)) {
                int v = neighbour[0];      // neighbour index
                int w = neighbour[1];      // edge weight

                // if shorter path found, update
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                }
            }
        }

        return dist;
    }

    // Get the actual path from start to target
    String getPath(String startName, String targetName) {
        int size = graph.getSize();
        int[] dist = new int[size];
        int[] prev = new int[size];        // stores previous device in path
        boolean[] visited = new boolean[size];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);

        int startIndex = graph.getIndex(startName);
        dist[startIndex] = 0;

        for (int i = 0; i < size; i++) {
            int u = -1;
            for (int j = 0; j < size; j++) {
                if (!visited[j] && (u == -1 || dist[j] < dist[u])) {
                    u = j;
                }
            }

            visited[u] = true;
            String uName = graph.list.get(u).getName();

            for (int[] neighbour : graph.adjList.get(uName)) {
                int v = neighbour[0];
                int w = neighbour[1];

                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    prev[v] = u;           // remember where we came from
                }
            }
        }

        // Build path backwards from target to start
        ArrayList<String> path = new ArrayList<>();
        int current = graph.getIndex(targetName);

        while (current != -1) {
            path.add(0, graph.list.get(current).getName());
            current = prev[current];
        }

        return String.join(" → ", path);
    }
}