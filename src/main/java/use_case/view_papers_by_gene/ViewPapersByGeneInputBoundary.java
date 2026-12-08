package use_case.view_papers_by_gene;

/**
 * Input boundary for executing the View Papers By Gene use case.
 */
public interface ViewPapersByGeneInputBoundary {
    /**
     * Finds saved papers tagged with the requested gene.
     *
     * @param input the input data containing the gene name to filter by
     */
    void execute(ViewPapersByGeneInputData input);
}
