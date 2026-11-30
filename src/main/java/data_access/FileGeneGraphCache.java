package data_access;

import entity.GeneGraph;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.visualize_genes.GeneGraphCacheInterface;
import use_case.visualize_genes.GeneGraphStorageException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Last displayed graph per account, for one running application; data is read lazily. */
public final class FileGeneGraphCache implements GeneGraphCacheInterface {
    private final Path file;

    public FileGeneGraphCache(Path file) { this.file = Objects.requireNonNull(file).toAbsolutePath(); }

    @Override
    public synchronized GeneGraph load(String username) {
        requireUsername(username);
        return readSnapshots().get(username);
    }

    @Override
    public synchronized void save(String username, GeneGraph graph) {
        requireUsername(username);
        Objects.requireNonNull(graph);
        Map<String, GeneGraph> snapshots = readSnapshots();
        snapshots.put(username, graph);
        JSONArray entries = new JSONArray();
        for (Map.Entry<String, GeneGraph> entry : snapshots.entrySet()) {
            entries.put(new JSONObject().put("username", entry.getKey()).put("graph", toJson(entry.getValue())));
        }
        String json = new JSONObject().put("version", 1).put("snapshots", entries).toString(2);
        writeAtomically(json);
    }

    private Map<String, GeneGraph> readSnapshots() {
        Map<String, GeneGraph> snapshots = new LinkedHashMap<>();
        if (Files.notExists(file)) { return snapshots; }
        try {
            JSONObject root = new JSONObject(Files.readString(file, StandardCharsets.UTF_8));
            if (root.getInt("version") != 1) {
                throw new IllegalArgumentException("Unsupported graph cache version.");
            }
            JSONArray entries = root.getJSONArray("snapshots");
            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.getJSONObject(i);
                String username = entry.getString("username");
                requireUsername(username);
                if (snapshots.put(username, fromJson(entry.getJSONObject("graph"))) != null) {
                    throw new IllegalArgumentException("Duplicate graph cache account.");
                }
            }
            return snapshots;
        }
        catch (IOException | JSONException | IllegalArgumentException exception) {
            throw new GeneGraphStorageException("Could not read the saved graph snapshots.", exception);
        }
    }

    private static GeneGraph fromJson(JSONObject graph) {
        List<GeneGraph.Node> nodes = new ArrayList<>();
        JSONArray nodeRows = graph.getJSONArray("nodes");
        for (int i = 0; i < nodeRows.length(); i++) {
            JSONObject node = nodeRows.getJSONObject(i);
            nodes.add(new GeneGraph.Node(node.getString("id"), node.getString("label"), node.getString("description")));
        }
        List<GeneGraph.Edge> edges = new ArrayList<>();
        JSONArray edgeRows = graph.getJSONArray("edges");
        for (int i = 0; i < edgeRows.length(); i++) {
            JSONObject edge = edgeRows.getJSONObject(i);
            edges.add(new GeneGraph.Edge(edge.getString("id"), edge.getString("sourceId"),
                    edge.getString("targetId"), edge.getString("label"), edge.getBoolean("directed")));
        }
        return new GeneGraph(graph.getString("title"), graph.getString("description"),
                graph.getBoolean("sample"), nodes, edges);
    }

    private static JSONObject toJson(GeneGraph graph) {
        JSONArray nodes = new JSONArray();
        for (GeneGraph.Node node : graph.getNodes()) {
            nodes.put(new JSONObject().put("id", node.getId()).put("label", node.getLabel())
                    .put("description", node.getDescription()));
        }
        JSONArray edges = new JSONArray();
        for (GeneGraph.Edge edge : graph.getEdges()) {
            edges.put(new JSONObject().put("id", edge.getId()).put("sourceId", edge.getSourceId())
                    .put("targetId", edge.getTargetId()).put("label", edge.getLabel()).put("directed", edge.isDirected()));
        }
        return new JSONObject().put("title", graph.getTitle()).put("description", graph.getDescription())
                .put("sample", graph.isSample()).put("nodes", nodes).put("edges", edges);
    }

    private void writeAtomically(String json) {
        Path temporary = null;
        try {
            Files.createDirectories(file.getParent());
            temporary = Files.createTempFile(file.getParent(), "gene-graph-", ".tmp");
            Files.writeString(temporary, json, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException exception) {
            throw new GeneGraphStorageException("Could not save the graph snapshot.", exception);
        }
        finally {
            if (temporary != null) {
                try { Files.deleteIfExists(temporary); }
                catch (IOException ignored) { /* Preserve the original storage error. */ }
            }
        }
    }

    private static void requireUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("A graph snapshot needs an account name.");
        }
    }
}
