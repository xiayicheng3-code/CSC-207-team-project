package interface_adapter.visualize_genes;

import entity.GeneGraph;
import use_case.visualize_genes.VisualizeGenesOutputBoundary;
import use_case.visualize_genes.VisualizeGenesOutputData;

/**
 * Presenter for the visualize genes use case.
 */
public final class VisualizeGenesPresenter implements VisualizeGenesOutputBoundary {

    /**
     * View callback interface for rendering gene graph visualization results and errors.
     */
    public interface View {

        /**
         * Displays the generated gene graph along with a status message.
         *
         * @param graph the gene co-occurrence graph to display
         * @param status the status message describing the rendered graph
         */
        void showGraph(GeneGraph graph, String status);

        /**
         * Displays an error message when gene visualization fails.
         *
         * @param message the error message to display
         */
        void showError(String message);
    }

    private final View view;

    /**
     * Constructs a {@code VisualizeGenesPresenter} with the given view callback.
     *
     * @param view the view to notify with visualization results or errors
     */
    public VisualizeGenesPresenter(View view) {
        this.view = view;
    }

    @Override
    public void prepareSuccessView(VisualizeGenesOutputData output) {
        view.showGraph(output.getGraph(), output.getStatus());
    }

    @Override
    public void prepareFailView(String message) {
        view.showError(message);
    }
}
