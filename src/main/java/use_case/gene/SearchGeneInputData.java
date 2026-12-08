package use_case.gene;

/**
 * Input data for searching genes by keyword.
 */
public class SearchGeneInputData {

    private final String keyword;

    /**
     * Creates search input data with the given keyword.
     *
     * @param keyword the search keyword used to filter genes
     */
    public SearchGeneInputData(String keyword) {
        this.keyword = keyword;
    }

    public String getKeyword() {
        return keyword;
    }
}