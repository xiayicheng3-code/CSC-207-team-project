package use_case.view_saved_papers;

/**
 * Input boundary for executing the View Saved Papers use case.
 */
public interface ViewSavedPapersInputBoundary {
    /**
     * Loads and presents the current user's saved papers.
     */
    void execute();
}
