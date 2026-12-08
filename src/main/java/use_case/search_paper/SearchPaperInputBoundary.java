package use_case.search_paper;

/**
 * Input boundary for executing the Search Paper use case.
 */
public interface SearchPaperInputBoundary {
    /**
     * Executes a paper search using the provided input data.
     *
     * @param searchPaperInputData the search query and result limit parameters
     */
    void execute(SearchPaperInputData searchPaperInputData);
}
