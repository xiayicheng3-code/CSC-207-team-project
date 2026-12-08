package use_case.search_paper;

/**
 * Output boundary for presenting the results of the Search Paper use case.
 */
public interface SearchPaperOutputBoundary {
    /**
     * Presents the success view with the retrieved search results.
     *
     * @param outputData the search query and ranked list of matching papers
     */
    void prepareSuccessView(SearchPaperOutputData outputData);

    /**
     * Presents the failure view when a paper search cannot be completed.
     *
     * @param errorMessage explanation of the search failure
     */
    void prepareFailView(String errorMessage);
}
