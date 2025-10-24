package assignment3;

import java.util.*;

/**
 MSTAlgorithms is a class containing implementations of
 the Prim and Kruskal algorithms for finding a Minimum Spanning Tree (MST).
 Operation counting has been added for performance analysis.
 */
public class MSTAlgorithms {

    /** Operation counter for algorithm complexity analysis */
    public static class OperationCounter {
        public int comparisons = 0;
        public int unions = 0;
        public int finds = 0;
        public int pushes = 0;
        public int pops = 0;

        public int total() {
            return comparisons + unions + finds + pushes + pops;
        }
    }

    /** Prim’s Algorithm
     * We start from an arbitrary vertex, gradually adding an edge
     * with minimum weight that connects the already visited vertex and the new one.*/
    public static List<Edge> prim(Graph graph, OperationCounter ops) {
        Map<String, List<Edge>> adj = graph.getAdjacencyList();
        List<Edge> mst = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        if (graph.getNodes().isEmpty()) return mst;

        String start = graph.getNodes().get(0);
        visited.add(start);

        PriorityQueue<Edge> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.weight));
        pq.addAll(adj.get(start));
        ops.pushes += adj.get(start).size();

        while (!pq.isEmpty() && mst.size() < graph.getVertexCount() - 1) {
            Edge edge = pq.poll();
            ops.pops++;

            ops.comparisons++;
            if (visited.contains(edge.to)) continue;

            mst.add(edge);
            visited.add(edge.to);

            for (Edge next : adj.get(edge.to)) {
                if (!visited.contains(next.to)) {
                    pq.add(next);
                    ops.pushes++;
                }
            }
        }
        return mst;
    }

    /** An implementation of Kruskal's algorithm.
     *  Sorts all edges by weight and adds them to the MST;
     *  if they don't form a cycle, this is checked using DSU. */

    public static List<Edge> kruskal(Graph graph, OperationCounter ops) {
        List<Edge> edges = new ArrayList<>(graph.getEdges());
        edges.sort(Comparator.comparingInt(e -> {
            ops.comparisons++;
            return e.weight;
        }));

        DSU dsu = new DSU(graph.getNodes(), ops);
        List<Edge> mst = new ArrayList<>();

        for (Edge e : edges) {
            if (dsu.union(e.from, e.to)) {
                mst.add(e);
                if (mst.size() == graph.getVertexCount() - 1) break;
            }
        }
        return mst;
    }

    /**Calculates the total cost of MST edges*/
    public static int getTotalCost(List<Edge> mst) {
        int sum = 0;
        for (Edge e : mst) sum += e.weight;
        return sum;
    }

    /**Вспомогательный класс Disjoint Set Union,
       используется для определения,
      принадлежат ли вершины к одному множеству.*/
    private static class DSU {
        private final Map<String, String> parent = new HashMap<>();
        private final Map<String, Integer> rank = new HashMap<>();
        private final OperationCounter ops;

        DSU(List<String> nodes, OperationCounter ops) {
            this.ops = ops;
            for (String v : nodes) {
                parent.put(v, v);
                rank.put(v, 0);
            }
        }

        private String find(String x) {
            ops.finds++;
            if (!parent.get(x).equals(x)) {
                parent.put(x, find(parent.get(x))); // path compression
            }
            return parent.get(x);
        }
        /** Unions sets (union by rank) and calculates the operation. */
        boolean union(String a, String b) {
            ops.unions++;
            String ra = find(a);
            String rb = find(b);
            if (ra.equals(rb)) return false;

            int rka = rank.get(ra);
            int rkb = rank.get(rb);
            if (rka < rkb) parent.put(ra, rb);
            else if (rka > rkb) parent.put(rb, ra);
            else {
                parent.put(rb, ra);
                rank.put(ra, rka + 1);
            }
            return true;
        }
    }
}