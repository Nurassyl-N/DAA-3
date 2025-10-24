package assignment3;

/** The Edge class represents an edge in a graph.
* It connects two vertices (from → to) and has a weight.
*/

public class Edge implements Comparable<Edge> {
    public String from;
    public String to;
    public int weight;

    public Edge(String from, String to, int weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }
/**Comparing edges by weight for sorting in Kruskal*/
    @Override
    public int compareTo(Edge other) {
        return Integer.compare(this.weight, other.weight);
    }

    @Override
    public String toString() {
        return from + " - " + to + " (" + weight + ")";
    }
}