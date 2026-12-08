package interface_adapter.remove_paper;

import use_case.remove_paper.RemovePaperInputBoundary;
import use_case.remove_paper.RemovePaperInputData;

/**
 * Controller for the remove paper use case.
 */
public class RemovePaperController {
    private final RemovePaperInputBoundary removePaperUseCaseInteractor;

    /**
     * Constructs a {@code RemovePaperController} with the given interactor.
     *
     * @param removePaperUseCaseInteractor the interactor that executes paper removal
     */
    public RemovePaperController(RemovePaperInputBoundary removePaperUseCaseInteractor) {
        this.removePaperUseCaseInteractor = removePaperUseCaseInteractor;
    }

    /**
     * Executes the remove paper use case for the specified paper URL.
     *
     * @param url the URL of the paper to remove
     */
    public void execute(String url) {
        final RemovePaperInputData inputData = new RemovePaperInputData(url);
        removePaperUseCaseInteractor.execute(inputData);
    }

    /**
     * Checks whether the paper with the specified URL can be removed.
     *
     * @param url the URL of the paper to check
     * @return {@code true} if the paper can be removed, {@code false} otherwise
     */
    public boolean canRemove(String url) {
        return removePaperUseCaseInteractor.canRemove(new RemovePaperInputData(url));
    }
}
