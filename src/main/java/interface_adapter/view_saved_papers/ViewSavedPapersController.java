package interface_adapter.view_saved_papers;

import use_case.view_saved_papers.ViewSavedPapersInputBoundary;

/**
 * Controller for the view saved papers use case.
 */
public class ViewSavedPapersController {
    private final ViewSavedPapersInputBoundary interactor;

    /**
     * Constructs a {@code ViewSavedPapersController} with the given interactor.
     *
     * @param interactor the interactor that retrieves all saved papers
     */
    public ViewSavedPapersController(ViewSavedPapersInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Executes the view saved papers use case.
     */
    public void execute() {
        interactor.execute();
    }
}
