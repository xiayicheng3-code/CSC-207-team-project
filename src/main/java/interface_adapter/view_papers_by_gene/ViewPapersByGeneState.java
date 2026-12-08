package interface_adapter.view_papers_by_gene;

import java.util.List;

public class ViewPapersByGeneState {
    private List<String> savedUrls = List.of();
    private java.util.Map<String, String> paperTitles = java.util.Map.of();

    public String getPaperTitle(String url) { return paperTitles.getOrDefault(url, url); }
    public void setPaperTitles(java.util.Map<String, String> titles) { paperTitles = java.util.Map.copyOf(titles); }
    private String message = "Enter a gene name to find saved papers.";

    public List<String> getSavedUrls() {
        return savedUrls;
    }

    public void setSavedUrls(List<String> urls) {
        savedUrls = List.copyOf(urls);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
