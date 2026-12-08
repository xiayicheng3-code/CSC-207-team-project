package use_case.view_saved_papers;

import entity.PaperLibrary;

/**
 * Interactor for the View Saved Papers use case that loads a user's saved paper URLs.
 */
public class ViewSavedPapersInteractor implements ViewSavedPapersInputBoundary {
    private final ViewSavedPapersDataAccessInterface dataAccess;
    private final ViewSavedPapersOutputBoundary outputBoundary;
    private final String userId;

    /**
     * Creates an interactor for viewing a specific user's saved papers.
     *
     * @param dataAccess the data access gateway for loading paper libraries
     * @param outputBoundary the presenter for saved paper results
     * @param userId the identifier of the current user
     */
    public ViewSavedPapersInteractor(ViewSavedPapersDataAccessInterface dataAccess,
                                     ViewSavedPapersOutputBoundary outputBoundary,
                                     String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute() {
        final PaperLibrary library = dataAccess.loadLibrary(userId);
        outputBoundary.prepareSuccessView(new ViewSavedPapersOutputData(library.getSavedUrls()));
    }
}
