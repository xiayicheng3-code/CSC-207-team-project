package interface_adapter.visualize_genes;

import java.util.ArrayList;
import java.util.List;

/** Display data only: no Swing components or gene-management operations. */
public final class GeneGraphViewModel {
    private final List<Runnable> listeners = new ArrayList<>();
    private String title = "Gene relationships";
    private String description = "";
    private String status = "";
    private boolean sample;
    private boolean loaded;
    private List<Node> nodes = List.of();
    private List<Edge> edges = List.of();

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public boolean isSample() { return sample; }
    public boolean isLoaded() { return loaded; }
    public List<Node> getNodes() { return nodes; }
    public List<Edge> getEdges() { return edges; }
    public void addListener(Runnable listener) { listeners.add(listener); }

    public void show(String title, String description, String status, boolean sample,
                     List<Node> nodes, List<Edge> edges) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.sample = sample;
        this.nodes = List.copyOf(nodes);
        this.edges = List.copyOf(edges);
        loaded = true;
        notifyListeners();
    }

    public void fail(String message) {
        reset();
        status = message;
        notifyListeners();
    }

    public void clear() {
        reset();
        notifyListeners();
    }

    private void reset() {
        title = "Gene relationships";
        description = "";
        status = "";
        nodes = List.of();
        edges = List.of();
        sample = false;
        loaded = false;
    }

    private void notifyListeners() { listeners.forEach(Runnable::run); }

    public static final class Node {
        private final String id;
        private final String label;
        private final String description;
        public Node(String id, String label, String description) {
            this.id = id;
            this.label = label;
            this.description = description;
        }
        public String getId() { return id; }
        public String getLabel() { return label; }
        public String getDescription() { return description; }
        @Override public String toString() { return label; }
    }

    public static final class Edge {
        private final String id;
        private final String sourceId;
        private final String targetId;
        private final String label;
        private final boolean directed;
        public Edge(String id, String sourceId, String targetId, String label, boolean directed) {
            this.id = id;
            this.sourceId = sourceId;
            this.targetId = targetId;
            this.label = label;
            this.directed = directed;
        }
        public String getId() { return id; }
        public String getSourceId() { return sourceId; }
        public String getTargetId() { return targetId; }
        public String getLabel() { return label; }
        public boolean isDirected() { return directed; }
        public boolean touches(String nodeId) {
            return sourceId.equals(nodeId) || targetId.equals(nodeId);
        }
    }
}
