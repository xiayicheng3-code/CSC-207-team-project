package use_case.visualize_genes;

/**
 * Input boundary for executing the Visualize Genes use case.
 */
public interface VisualizeGenesInputBoundary {
    /**
     * Loads and presents the gene graph for the user specified in the input data.
     *
     * @param input the input data specifying the user whose gene graph is requested
     */
    void execute(VisualizeGenesInputData input);
}
