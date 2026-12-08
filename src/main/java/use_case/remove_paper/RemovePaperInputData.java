package use_case.remove_paper;

/**
 * Input data for the remove paper use case.
 */
public class RemovePaperInputData {
    private final String url;

    /**
     * Creates input data specifying the URL of the paper to remove.
     *
     * @param url the URL of the paper to remove
     */
    public RemovePaperInputData(String url) {
        this.url = url;
    }

    public String getUrl() {
        return this.url;
    }
}
