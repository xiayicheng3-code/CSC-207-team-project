package use_case.view_saved_papers;

import java.util.List;

/**
 * Output data for the View Saved Papers use case containing the user's saved paper URLs.
 */
public class ViewSavedPapersOutputData {
    private final List<String> savedUrls;

    /**
     * Creates output data holding an immutable copy of the saved paper URLs.
     *
     * @param savedUrls the URLs of the user's saved papers
     */
    public ViewSavedPapersOutputData(List<String> savedUrls) {
        this.savedUrls = List.copyOf(savedUrls);
    }

    public List<String> getSavedUrls() {
        return savedUrls;
    }
}
