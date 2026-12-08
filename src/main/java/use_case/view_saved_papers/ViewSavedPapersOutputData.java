package use_case.view_saved_papers;

import java.util.List;

public class ViewSavedPapersOutputData {
    private final List<String> savedUrls;
    private final java.util.Map<String, String> paperTitles;

    public java.util.Map<String, String> getPaperTitles() { return paperTitles; }

    public ViewSavedPapersOutputData(List<String> savedUrls) {
        this(savedUrls, java.util.Map.of());
    }

    public ViewSavedPapersOutputData(List<String> savedUrls, java.util.Map<String, String> paperTitles) {
        this.paperTitles = java.util.Map.copyOf(paperTitles);
        this.savedUrls = List.copyOf(savedUrls);
    }

    public List<String> getSavedUrls() {
        return savedUrls;
    }
}
