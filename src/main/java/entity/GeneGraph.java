package entity;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * An immutable display snapshot; the gene-management feature remains the source of truth.
 */
public final class GeneGraph {
    private final String title;
    private final String description;
    private final boolean sample;
    private final List<Node> nodes;
    private final List<Edge> edges;

    /**
     * Creates an immutable gene graph snapshot after validating node and edge uniqueness and references.
     *
     * @param title the graph title
     * @param description the graph description
     * @param sample whether this graph is a sample graph
     * @param nodes the gene nodes included in the graph
     * @param edges the relationship edges connecting nodes in the graph
     * @throws IllegalArgumentException if the title is blank, IDs are duplicated, or an edge references a missing node
     */
    public GeneGraph(String title, String description, boolean sample, List<Node> nodes, List<Edge> edges) {
        this.title = required(title);
        this.description = Objects.requireNonNull(description, "Description is required.");
        this.sample = sample;
        this.nodes = List.copyOf(nodes);
        this.edges = List.copyOf(edges);
        Set<String> nodeIds = new HashSet<>();
        for (Node node : this.nodes) {
            if (!nodeIds.add(node.getId())) {
                throw new IllegalArgumentException("Gene IDs must be unique within a graph.");
            }
        }
        Set<String> edgeIds = new HashSet<>();
        for (Edge edge : this.edges) {
            if (!edgeIds.add(edge.getId())) {
                throw new IllegalArgumentException("Relationship IDs must be unique within a graph.");
            }
            if (!nodeIds.contains(edge.getSourceId()) || !nodeIds.contains(edge.getTargetId())) {
                throw new IllegalArgumentException("Every relationship must refer to existing genes.");
            }
        }
    }

    private static String required(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Graph IDs, labels, and titles must not be blank.");
        }
        return value;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isSample() {
        return sample;
    }

    public List<Node> getNodes() {
        return nodes;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    /**
     * Represents an immutable gene node within a {@link GeneGraph}.
     */
    public static final class Node {
        private final String id;
        private final String label;
        private final String description;

        /**
         * Creates a gene graph node.
         *
         * @param id the unique node identifier
         * @param label the display label for the node
         * @param description the description associated with the node
         * @throws IllegalArgumentException if {@code id} or {@code label} is blank
         */
        public Node(String id, String label, String description) {
            this.id = required(id);
            this.label = required(label);
            this.description = Objects.requireNonNull(description, "Description is required.");
        }

        public String getId() {
            return id;
        }

        public String getLabel() {
            return label;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Represents an immutable relationship edge between two nodes in a {@link GeneGraph}.
     */
    public static final class Edge {
        private final String id;
        private final String sourceId;
        private final String targetId;
        private final String label;
        private final boolean directed;

        /**
         * Creates a gene graph edge connecting two nodes.
         *
         * @param id the unique edge identifier
         * @param sourceId the identifier of the source node
         * @param targetId the identifier of the target node
         * @param label the display label describing the relationship
         * @param directed {@code true} if the edge is directed, {@code false} if undirected
         * @throws IllegalArgumentException if {@code id}, {@code sourceId}, {@code targetId}, or {@code label} is blank
         */
        public Edge(String id, String sourceId, String targetId, String label, boolean directed) {
            this.id = required(id);
            this.sourceId = required(sourceId);
            this.targetId = required(targetId);
            this.label = required(label);
            this.directed = directed;
        }

        public String getId() {
            return id;
        }

        public String getSourceId() {
            return sourceId;
        }

        public String getTargetId() {
            return targetId;
        }

        public String getLabel() {
            return label;
        }

        public boolean isDirected() {
            return directed;
        }
    }
}
