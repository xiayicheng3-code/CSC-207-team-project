package use_case.save_paper;

public class SavePaperInputData {
    private final String url;
    private final String title;

    public String getTitle() { return title; }

    public SavePaperInputData(String url) {
        this(url, null);
    }

    public SavePaperInputData(String url, String title) {
        this.title = title;
        this.url = url;
    }

    public String getUrl() {
        return this.url;
    }
}
