package interface_adapter.view_papers_by_gene;

import use_case.view_papers_by_gene.ViewPapersByGeneInputBoundary;
import use_case.view_papers_by_gene.ViewPapersByGeneInputData;

/**
 * Controller for the view papers by gene use case.
 */
public class ViewPapersByGeneController {
    private final ViewPapersByGeneInputBoundary interactor;

    /**
     * Constructs a {@code ViewPapersByGeneController} with the given interactor.
     *
     * @param interactor the interactor that retrieves saved papers for a gene
     */
    public ViewPapersByGeneController(ViewPapersByGeneInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Executes the view papers by gene use case for the specified gene name.
     *
     * @param geneName the gene name to filter saved papers by
     */
    public void execute(String geneName) {
        interactor.execute(new ViewPapersByGeneInputData(geneName));
    }
}
