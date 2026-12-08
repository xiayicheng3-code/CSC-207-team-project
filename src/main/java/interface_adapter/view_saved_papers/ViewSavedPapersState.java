package interface_adapter.view_saved_papers;

import java.util.List;

public class ViewSavedPapersState {
    private List<String> savedUrls = List.of();
    private java.util.Map<String, String> paperTitles = java.util.Map.of();

    public String getPaperTitle(String url) { return paperTitles.getOrDefault(url, url); }
    public void setPaperTitles(java.util.Map<String, String> titles) { paperTitles = java.util.Map.copyOf(titles); }
    private String message = "";

    public List<String> getSavedUrls() {
        return savedUrls;
    }

    public void setSavedUrls(List<String> savedUrls) {
        this.savedUrls = List.copyOf(savedUrls);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
