package interface_adapter.save_paper;

import use_case.save_paper.SavePaperInputBoundary;
import use_case.save_paper.SavePaperInputData;

/**
 * Controller for the save paper use case.
 */
public class SavePaperController {
    private final SavePaperInputBoundary savePaperUseCaseInteractor;

    /**
     * Constructs a {@code SavePaperController} with the given interactor.
     *
     * @param savePaperUseCaseInteractor the interactor that executes saving a paper
     */
    public SavePaperController(SavePaperInputBoundary savePaperUseCaseInteractor) {
        this.savePaperUseCaseInteractor = savePaperUseCaseInteractor;
    }

    /**
     * Executes the save paper use case for the specified paper URL.
     *
     * @param url the URL of the paper to save
     */
    public void execute(String url) {
        final SavePaperInputData inputData = new SavePaperInputData(url);
        savePaperUseCaseInteractor.execute(inputData);
    }
}
