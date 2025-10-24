package assignment3;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileInputStream;
import java.io.FileWriter;
import java.util.*;
/**
 * The program's main class.
 * Reads graphs from JSON, runs Prim and Kruskal,
 * measures time and operations, and writes the results back to JSON.
 */
public class Main {
    public static void main(String[] args) {
        try (FileInputStream fis = new FileInputStream("assign_3_input.json")) {

            JSONObject input = new JSONObject(new JSONTokener(fis));
            JSONArray graphs = input.getJSONArray("graphs");
            JSONArray results = new JSONArray();

            for (int i = 0; i < graphs.length(); i++) {
                JSONObject g = graphs.getJSONObject(i);

                JSONArray nodesArr = g.getJSONArray("nodes");
                List<String> nodes = new ArrayList<>();
                for (int j = 0; j < nodesArr.length(); j++)
                    nodes.add(nodesArr.getString(j));

                JSONArray edgesArr = g.getJSONArray("edges");
                List<Edge> edges = new ArrayList<>();
                for (int j = 0; j < edgesArr.length(); j++) {
                    JSONObject e = edgesArr.getJSONObject(j);
                    edges.add(new Edge(e.getString("from"), e.getString("to"), e.getInt("weight")));
                }

                Graph graph = new Graph(nodes, edges);

                // ---------- Prim ----------
                MSTAlgorithms.OperationCounter primOps = new MSTAlgorithms.OperationCounter();
                long t1 = System.nanoTime();
                List<Edge> primMST = MSTAlgorithms.prim(graph, primOps);
                long t2 = System.nanoTime();
                int primCost = MSTAlgorithms.getTotalCost(primMST);


                MSTAlgorithms.OperationCounter kruskalOps = new MSTAlgorithms.OperationCounter();
                long t3 = System.nanoTime();
                List<Edge> kruskalMST = MSTAlgorithms.kruskal(graph, kruskalOps);
                long t4 = System.nanoTime();
                int kruskalCost = MSTAlgorithms.getTotalCost(kruskalMST);


                JSONObject result = new JSONObject();
                result.put("graph_id", g.getInt("id"));
                result.put("vertices", graph.getVertexCount());
                result.put("edges", graph.getEdgeCount());

                JSONObject primObj = new JSONObject();
                primObj.put("total_cost", primCost);
                primObj.put("execution_time_ms", (t2 - t1) / 1_000_000.0);
                primObj.put("operations_count", primOps.total());
                primObj.put("mst_edges", edgesToJSON(primMST));

                JSONObject kruskalObj = new JSONObject();
                kruskalObj.put("total_cost", kruskalCost);
                kruskalObj.put("execution_time_ms", (t4 - t3) / 1_000_000.0);
                kruskalObj.put("operations_count", kruskalOps.total());
                kruskalObj.put("mst_edges", edgesToJSON(kruskalMST));

                result.put("prim", primObj);
                result.put("kruskal", kruskalObj);
                result.put("costs_match", primCost == kruskalCost);
                results.put(result);
            }

            JSONObject output = new JSONObject();
            output.put("results", results);

            try (FileWriter fw = new FileWriter("assign_3_output.json")) {
                fw.write(output.toString(2));
            }

            System.out.println("Computation complete. Results saved to assign_3_output.json");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /** Преобразует список рёбер в JSON массив. */
    private static JSONArray edgesToJSON(List<Edge> mst) {
        JSONArray arr = new JSONArray();
        for (Edge e : mst) {
            JSONObject obj = new JSONObject();
            obj.put("from", e.from);
            obj.put("to", e.to);
            obj.put("weight", e.weight);
            arr.put(obj);
        }
        return arr;
    }
}