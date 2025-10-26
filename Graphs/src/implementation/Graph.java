package implementation;

import java.util.*;

/**
 * Implements a graph. We use two maps: one map for adjacency properties 
 * (adjancencyMap) and one map (dataMap) to keep track of the data associated 
 * with a vertex. 
 * 
 * @author cmsc132
 * 
 * @param <E>
 */
public class Graph<E> {
	/* You must use the following maps in your implementation */
	private HashMap<String, HashMap<String, Integer>> adjacencyMap;
	private HashMap<String, E> dataMap;
	public Graph() {
        adjacencyMap = new HashMap<>();
        dataMap = new HashMap<>();
    }

    public void addVertex(String vertexName, E data) {
        if (adjacencyMap.containsKey(vertexName)) {
            throw new IllegalArgumentException("Vertex already exists.");
        }
        adjacencyMap.put(vertexName, new HashMap<>());
        dataMap.put(vertexName, data);
    }

    public void addDirectedEdge(String startVertexName, String endVertexName, int cost) {
        if (!adjacencyMap.containsKey(startVertexName) || !adjacencyMap.containsKey(endVertexName)) {
            throw new IllegalArgumentException("Vertex not found.");
        }
        adjacencyMap.get(startVertexName).put(endVertexName, cost);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        TreeSet<String> sortedVertices = new TreeSet<>(adjacencyMap.keySet());

        sb.append("Vertices: ").append(sortedVertices).append("\n");
        sb.append("Edges:\n");

        for (String vertex : sortedVertices) {
            sb.append("Vertex(").append(vertex).append(")--->{");

            TreeMap<String, Integer> sortedEdges = new TreeMap<>(adjacencyMap.get(vertex));
            boolean first = true;
            for (Map.Entry<String, Integer> edge : sortedEdges.entrySet()) {
                if (!first) sb.append(", ");
                sb.append(edge.getKey()).append("=").append(edge.getValue());
                first = false;
            }

            sb.append("}\n");
        }

        return sb.toString();
    }

    public Map<String, Integer> getAdjacentVertices(String vertexName) {
        return adjacencyMap.getOrDefault(vertexName, new HashMap<>());
    }

    public int getCost(String startVertexName, String endVertexName) {
        if (!adjacencyMap.containsKey(startVertexName) || !adjacencyMap.containsKey(endVertexName)) {
            throw new IllegalArgumentException("Vertex not found.");
        }
        return adjacencyMap.get(startVertexName).get(endVertexName);
    }

    public Set<String> getVertices() {
        return adjacencyMap.keySet();
    }

    public E getData(String vertex) {
        if (!dataMap.containsKey(vertex)) {
            throw new IllegalArgumentException("Vertex not found.");
        }
        return dataMap.get(vertex);
    }

    public void doDepthFirstSearch(String startVertexName, CallBack<E> callback) {
        if (!adjacencyMap.containsKey(startVertexName)) {
            throw new IllegalArgumentException("Vertex not found.");
        }

        Set<String> visited = new HashSet<>();
        List<String> traversalOrder = new ArrayList<>();
        dfsHelper(startVertexName, callback, visited, traversalOrder);

        // Print the start vertex first
        callback.processVertex(traversalOrder.get(0), dataMap.get(traversalOrder.get(0)));

        // Print the rest in reverse order
        for (int i = traversalOrder.size() - 1; i > 0; i--) {
            String v = traversalOrder.get(i);
            callback.processVertex(v, dataMap.get(v));
        }
    }

    private void dfsHelper(String vertex, CallBack<E> callback, Set<String> visited, List<String> traversalOrder) {
        if (visited.contains(vertex)) return;

        visited.add(vertex);
        traversalOrder.add(vertex);

        List<String> neighbors = new ArrayList<>(adjacencyMap.get(vertex).keySet());
        Collections.sort(neighbors); // deterministic order

        for (String neighbor : neighbors) {
            dfsHelper(neighbor, callback, visited, traversalOrder);
        }
    }

    public void doBreadthFirstSearch(String startVertexName, CallBack<E> callback) {
        if (!adjacencyMap.containsKey(startVertexName)) {
            throw new IllegalArgumentException("Vertex not found.");
        }

        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        queue.offer(startVertexName);
        visited.add(startVertexName);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            callback.processVertex(current, dataMap.get(current));

            List<String> neighbors = new ArrayList<>(adjacencyMap.get(current).keySet());
            Collections.sort(neighbors); // deterministic

            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.offer(neighbor);
                }
            }
        }
    }

    public int doDijkstras(String startVertexName, String endVertexName, ArrayList<String> shortestPath) {
        if (!adjacencyMap.containsKey(startVertexName) || !adjacencyMap.containsKey(endVertexName)) {
            throw new IllegalArgumentException("Vertex not found.");
        }

        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.comparingInt(distances::get));

        for (String v : adjacencyMap.keySet()) {
            distances.put(v, Integer.MAX_VALUE);
        }

        distances.put(startVertexName, 0);
        pq.add(startVertexName);

        while (!pq.isEmpty()) {
            String current = pq.poll();
            if (current.equals(endVertexName)) break;

            for (Map.Entry<String, Integer> neighbor : adjacencyMap.get(current).entrySet()) {
                int alt = distances.get(current) + neighbor.getValue();
                if (alt < distances.get(neighbor.getKey())) {
                    distances.put(neighbor.getKey(), alt);
                    previous.put(neighbor.getKey(), current);
                    pq.add(neighbor.getKey());
                }
            }
        }

        if (distances.get(endVertexName) == Integer.MAX_VALUE) {
            shortestPath.add("None");
            return -1;
        }

        LinkedList<String> path = new LinkedList<>();
        for (String at = endVertexName; at != null; at = previous.get(at)) {
            path.addFirst(at);
        }
        shortestPath.addAll(path);
        return distances.get(endVertexName);
    }
}