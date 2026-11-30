package data_access;

import entity.GeneGraph;
import use_case.visualize_genes.GeneGraphDataAccessInterface;
import use_case.visualize_genes.GeneGraphStorageException;
import java.util.List;

/** Fictional display data only. Replace this adapter with the team's gene-library adapter. */
public final class DemoGeneGraphDataAccessObject implements GeneGraphDataAccessInterface {
    private static final GeneGraph SAMPLE = new GeneGraph("Sample gene network",
            "Fictional genes and illustrative relationships for the demo. These are not biological findings.",
            true,
            List.of(node("A"), node("B"), node("C"), node("D"), node("E"), node("F")),
            List.of(edge("AB", "A", "B", "Example association", false),
                    edge("AC", "A", "C", "Example association", false),
                    edge("BC", "B", "C", "Example directed link", true),
                    edge("CD", "C", "D", "Example association", false),
                    edge("DE", "D", "E", "Example directed link", true)));

    @Override
    public GeneGraph loadForUser(String username) {
        if (username == null || username.isBlank()) {
            throw new GeneGraphStorageException("A signed-in account is required.", null);
        }
        return SAMPLE;
    }

    private static GeneGraph.Node node(String suffix) {
        return new GeneGraph.Node("DEMO-" + suffix, "Gene " + suffix,
                "A fictional gene used to demonstrate the graph." +
                        ("F".equals(suffix) ? " It has no recorded relationships in this sample." : ""));
    }

    private static GeneGraph.Edge edge(String id, String source, String target, String label, boolean directed) {
        return new GeneGraph.Edge("demo:" + id, "DEMO-" + source, "DEMO-" + target, label, directed);
    }
}
