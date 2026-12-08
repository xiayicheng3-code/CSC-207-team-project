package use_case.search_paper;

/**
 * Input data for the Search Paper use case containing the search query and result limit.
 */
public class SearchPaperInputData {
    public static final int DEFAULT_MAX_COUNT = 10;

    private final String query;
    private final int maxCount;

    /**
     * Creates search input data with the default maximum paper count.
     *
     * @param query the search query string
     */
    public SearchPaperInputData(String query) {
        this(query, DEFAULT_MAX_COUNT);
    }

    /**
     * Creates search input data with an explicit maximum paper count.
     *
     * @param query the search query string
     * @param maxCount the maximum number of papers to return
     */
    public SearchPaperInputData(String query, int maxCount) {
        this.query = query;
        this.maxCount = maxCount;
    }

    public String getQuery() {
        return query;
    }

    public int getMaxCount() {
        return maxCount;
    }
}
