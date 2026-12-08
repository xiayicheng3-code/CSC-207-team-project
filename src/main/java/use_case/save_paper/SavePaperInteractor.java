package use_case.save_paper;

import entity.PaperLibrary;

/**
 * Interactor for saving a paper URL to a user's paper library.
 */
public class SavePaperInteractor implements SavePaperInputBoundary {
    private final SavePaperDataAccessInterface dataAccess;
    private final SavePaperOutputBoundary outputBoundary;
    private final String userId;

    /**
     * Creates a save paper interactor for the specified user.
     *
     * @param dataAccess the data access interface for paper libraries
     * @param outputBoundary the output boundary for presenting save results
     * @param userId the identifier of the current user
     */
    public SavePaperInteractor(SavePaperDataAccessInterface dataAccess,
                               SavePaperOutputBoundary outputBoundary,
                               String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute(SavePaperInputData inputData) {
        String url = inputData.getUrl();
        if (url == null || url.isBlank()) {
            outputBoundary.prepareFailView("This paper has no link to save");
            return;
        }

        PaperLibrary library = dataAccess.loadLibrary(userId);
        boolean saved = library.savePaper(url);
        if (saved) {
            dataAccess.saveLibrary(userId, library);
            outputBoundary.prepareSuccessView();
        } else {
            outputBoundary.prepareFailView("Save failed: this paper is already in your library.");
        }

    }
}


