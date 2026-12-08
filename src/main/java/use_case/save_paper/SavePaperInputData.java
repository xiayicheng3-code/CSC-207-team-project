package use_case.save_paper;

/**
 * Input data for the save paper use case.
 */
public class SavePaperInputData {
    private final String url;

    /**
     * Creates input data specifying the URL of the paper to save.
     *
     * @param url the URL of the paper to save
     */
    public SavePaperInputData(String url) {
        this.url = url;
    }

    public String getUrl() {
        return this.url;
    }
}
