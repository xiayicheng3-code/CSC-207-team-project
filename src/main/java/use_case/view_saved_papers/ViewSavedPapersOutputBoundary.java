package use_case.view_saved_papers;

/**
 * Output boundary for presenting the results of the View Saved Papers use case.
 */
public interface ViewSavedPapersOutputBoundary {
    /**
     * Presents the success view with the user's saved paper URLs.
     *
     * @param outputData the output data containing saved paper URLs
     */
    void prepareSuccessView(ViewSavedPapersOutputData outputData);
}
