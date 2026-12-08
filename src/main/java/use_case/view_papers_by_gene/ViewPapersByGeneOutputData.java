package use_case.view_papers_by_gene;

import java.util.List;

public class ViewPapersByGeneOutputData {
    private final List<String> savedUrls;
    private final java.util.Map<String, String> paperTitles;

    public java.util.Map<String, String> getPaperTitles() { return paperTitles; }

    public ViewPapersByGeneOutputData(List<String> savedUrls) {
        this(savedUrls, java.util.Map.of());
    }

    public ViewPapersByGeneOutputData(List<String> savedUrls, java.util.Map<String, String> paperTitles) {
        this.paperTitles = java.util.Map.copyOf(paperTitles);
        this.savedUrls = List.copyOf(savedUrls);
    }

    public List<String> getSavedUrls() {
        return savedUrls;
    }
}
