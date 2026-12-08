package use_case.visualize_genes;

import entity.GeneGraph;
import java.util.Objects;

/**
 * Output data for the Visualize Genes use case containing the gene graph, status message, and cache flag.
 */
public final class VisualizeGenesOutputData {
    private final String username;
    private final GeneGraph graph;
    private final String status;
    private final boolean cached;

    /**
     * Creates visualization output data for a user's gene graph.
     *
     * @param username the username associated with the graph
     * @param graph the gene graph to display
     * @param status a user-facing status message describing graph freshness
     * @param cached whether the graph was loaded from the saved snapshot cache
     */
    public VisualizeGenesOutputData(String username, GeneGraph graph, String status, boolean cached) {
        this.username = Objects.requireNonNull(username);
        this.graph = Objects.requireNonNull(graph);
        this.status = Objects.requireNonNull(status);
        this.cached = cached;
    }

    public String getUsername() {
        return username;
    }

    public GeneGraph getGraph() {
        return graph;
    }

    public String getStatus() {
        return status;
    }

    public boolean isCached() {
        return cached;
    }
}
