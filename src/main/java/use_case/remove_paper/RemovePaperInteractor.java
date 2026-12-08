package use_case.remove_paper;

import entity.PaperLibrary;

/**
 * Interactor for removing a saved paper from a user's paper library.
 */
public class RemovePaperInteractor implements RemovePaperInputBoundary {
    private final RemovePaperDataAccessInterface dataAccess;
    private final RemovePaperOutputBoundary outputBoundary;
    private final String userId;

    /**
     * Creates a remove paper interactor for the specified user.
     *
     * @param dataAccess the data access interface for paper libraries
     * @param outputBoundary the output boundary for presenting removal results
     * @param userId the identifier of the current user
     */
    public RemovePaperInteractor(RemovePaperDataAccessInterface dataAccess,
                                 RemovePaperOutputBoundary outputBoundary,
                                 String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute(RemovePaperInputData inputData) {
        String url = inputData.getUrl();
        if (url == null || url.isBlank()) {
            outputBoundary.prepareFailView("This paper has no link to remove.");
            return;
        }

        PaperLibrary library = dataAccess.loadLibrary(userId);
        boolean removed = library.removePaper(url);
        if (removed) {
            dataAccess.saveLibrary(userId, library);
            outputBoundary.prepareSuccessView();
        } else {
            outputBoundary.prepareFailView("This paper is not in your library.");
        }

    }

    @Override
    public boolean canRemove(RemovePaperInputData inputData) {
        String url = inputData.getUrl();
        return url != null && !url.isBlank() && dataAccess.loadLibrary(userId).containsPaper(url);
    }
}
