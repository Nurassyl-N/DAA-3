package assignment3;

import java.util.*;
/**The Graph class is the basic data structure for an undirected graph.
 * Contains a list of vertices and edges, as well as a method for constructing an adjacency list.
*/
public class Graph {
    private List<String> nodes;
    private List<Edge> edges;

    public Graph(List<String> nodes, List<Edge> edges) {
        this.nodes = nodes;
        this.edges = edges;
    }

    public List<String> getNodes() {
        return nodes;
    }

    public List<Edge> getEdges() {
        return edges;
    }
/**Generates an Adjacency List, which is necessary for Prim's algorithm to work.*/
    public Map<String, List<Edge>> getAdjacencyList() {
        Map<String, List<Edge>> adj = new HashMap<>();
        for (String node : nodes) {
            adj.put(node, new ArrayList<>());
        }
        for (Edge e : edges) {
            adj.get(e.from).add(e);
            adj.get(e.to).add(new Edge(e.to, e.from, e.weight)); //undirected graph
        }
        return adj;
    }

    public int getVertexCount() {
        return nodes.size();
    }

    public int getEdgeCount() {
        return edges.size();
    }
}