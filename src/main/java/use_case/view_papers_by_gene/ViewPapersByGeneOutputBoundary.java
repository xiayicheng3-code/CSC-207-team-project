package use_case.view_papers_by_gene;

/**
 * Output boundary for presenting the results of the View Papers By Gene use case.
 */
public interface ViewPapersByGeneOutputBoundary {
    /**
     * Presents the success view with the matching saved paper URLs.
     *
     * @param output the output data containing matching paper URLs
     */
    void prepareSuccessView(ViewPapersByGeneOutputData output);

    /**
     * Presents the failure view when the gene filter input is invalid.
     *
     * @param message explanation of the failure
     */
    void prepareFailView(String message);
}
