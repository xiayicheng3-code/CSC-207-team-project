package use_case.view_papers_by_gene;

import java.util.List;

/**
 * Output data for the View Papers By Gene use case containing the matching saved paper URLs.
 */
public class ViewPapersByGeneOutputData {
    private final List<String> savedUrls;

    /**
     * Creates output data holding an immutable copy of the matching saved paper URLs.
     *
     * @param savedUrls the URLs of saved papers tagged with the queried gene
     */
    public ViewPapersByGeneOutputData(List<String> savedUrls) {
        this.savedUrls = List.copyOf(savedUrls);
    }

    public List<String> getSavedUrls() {
        return savedUrls;
    }
}
