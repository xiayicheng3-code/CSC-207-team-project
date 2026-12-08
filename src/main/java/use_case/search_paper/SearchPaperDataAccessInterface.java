package use_case.search_paper;

import entity.SearchedPaper;
import java.util.ArrayList;

/**
 * Data access interface for querying an external paper search source.
 */
public interface SearchPaperDataAccessInterface {
    /**
     * Searches for papers matching the given query up to the specified maximum count.
     *
     * @param query the search query text
     * @param maxCount the maximum number of papers to retrieve
     * @return the list of matching papers from this source
     * @throws Exception if the search source fails to return results
     */
    public ArrayList<SearchedPaper> searchPaper(String query, int maxCount) throws Exception;
}
