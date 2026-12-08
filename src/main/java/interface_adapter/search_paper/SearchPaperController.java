package interface_adapter.search_paper;

import use_case.search_paper.SearchPaperInputBoundary;
import use_case.search_paper.SearchPaperInputData;

/**
 * Controller converting user search input from the View into SearchPaperInputData.
 */
public class SearchPaperController {
    private final SearchPaperInputBoundary searchPaperInputBoundary;

    /**
     * Constructs a {@code SearchPaperController} with the given input boundary.
     *
     * @param searchPaperInputBoundary the input boundary that executes paper searches
     */
    public SearchPaperController(SearchPaperInputBoundary searchPaperInputBoundary) {
        this.searchPaperInputBoundary = searchPaperInputBoundary;
    }

    /**
     * Executes a paper search using the given query and default maximum result count.
     *
     * @param query the search query string
     */
    public void execute(String query) {
        SearchPaperInputData inputData = new SearchPaperInputData(query);
        searchPaperInputBoundary.execute(inputData);
    }

    /**
     * Executes a paper search using the given query and maximum result count.
     *
     * @param query the search query string
     * @param maxCount the maximum number of papers to retrieve
     */
    public void execute(String query, int maxCount) {
        SearchPaperInputData inputData = new SearchPaperInputData(query, maxCount);
        searchPaperInputBoundary.execute(inputData);
    }
}
