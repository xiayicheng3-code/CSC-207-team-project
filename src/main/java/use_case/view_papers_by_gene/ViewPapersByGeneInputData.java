package use_case.view_papers_by_gene;

/**
 * Input data for the View Papers By Gene use case containing the normalized gene name query.
 */
public class ViewPapersByGeneInputData {
    private final String geneName;

    /**
     * Creates input data with a trimmed gene name, defaulting null values to an empty string.
     *
     * @param geneName the gene name to search for
     */
    public ViewPapersByGeneInputData(String geneName) {
        this.geneName = geneName == null ? "" : geneName.trim();
    }

    public String getGeneName() {
        return geneName;
    }
}
