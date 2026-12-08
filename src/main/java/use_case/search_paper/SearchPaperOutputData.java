package use_case.search_paper;

import entity.SearchedPaper;
import java.util.ArrayList;

/**
 * Output data for the Search Paper use case containing the executed query and resulting papers.
 */
public class SearchPaperOutputData {
    private final String query;
    private final ArrayList<SearchedPaper> papers;

    /**
     * Creates search output data with a defensive copy of the resulting papers list.
     *
     * @param query the cleaned search query that was executed
     * @param papers the ranked papers returned by the search
     */
    public SearchPaperOutputData(String query, ArrayList<SearchedPaper> papers) {
        this.query = query;
        this.papers = papers == null ? new ArrayList<>() : new ArrayList<>(papers);
    }

    public String getQuery() {
        return query;
    }

    public ArrayList<SearchedPaper> getPapers() {
        return new ArrayList<>(papers);
    }
}
