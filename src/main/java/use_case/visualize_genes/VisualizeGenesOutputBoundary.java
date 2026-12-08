package use_case.visualize_genes;

/**
 * Output boundary for presenting the results of the Visualize Genes use case.
 */
public interface VisualizeGenesOutputBoundary {
    /**
     * Presents the success view with the loaded or cached gene graph.
     *
     * @param output the output data containing the gene graph and status metadata
     */
    void prepareSuccessView(VisualizeGenesOutputData output);

    /**
     * Presents the failure view when no gene graph can be loaded.
     *
     * @param message explanation of why visualization failed
     */
    void prepareFailView(String message);
}
