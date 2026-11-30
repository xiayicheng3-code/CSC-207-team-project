package interface_adapter.visualize_genes;

import entity.GeneGraph;
import use_case.visualize_genes.VisualizeGenesOutputBoundary;
import use_case.visualize_genes.VisualizeGenesOutputData;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public final class VisualizeGenesPresenter implements VisualizeGenesOutputBoundary {
    private final GeneGraphViewModel model;
    private final Supplier<String> currentUser;
    public VisualizeGenesPresenter(GeneGraphViewModel model, Supplier<String> currentUser) {
        this.model = model;
        this.currentUser = currentUser;
    }

    @Override public void prepareSuccessView(VisualizeGenesOutputData output) {
        if (!output.getUsername().equals(currentUser.get())) { return; }
        GeneGraph graph = output.getGraph();
        List<GeneGraphViewModel.Node> nodes = graph.getNodes().stream()
                .map(node -> new GeneGraphViewModel.Node(node.getId(), node.getLabel(), node.getDescription()))
                .collect(Collectors.toList());
        List<GeneGraphViewModel.Edge> edges = graph.getEdges().stream()
                .map(edge -> new GeneGraphViewModel.Edge(edge.getId(), edge.getSourceId(),
                        edge.getTargetId(), edge.getLabel(), edge.isDirected()))
                .collect(Collectors.toList());
        model.show(graph.getTitle(), graph.getDescription(), output.getStatus(), graph.isSample(), nodes, edges);
    }

    @Override public void prepareFailView(String message) { model.fail(message); }
}
