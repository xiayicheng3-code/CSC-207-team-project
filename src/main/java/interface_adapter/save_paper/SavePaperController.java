package interface_adapter.save_paper;

import use_case.save_paper.SavePaperInputBoundary;
import use_case.save_paper.SavePaperInputData;

public class SavePaperController {
    private final SavePaperInputBoundary savePaperUseCaseInteractor;

    public SavePaperController(SavePaperInputBoundary savePaperUseCaseInteractor) {
        this.savePaperUseCaseInteractor = savePaperUseCaseInteractor;
    }

    public void execute(String url) {
        execute(url, null);
    }

    public void execute(String url, String title) {
        final SavePaperInputData inputData = new SavePaperInputData(url, title);
        savePaperUseCaseInteractor.execute(inputData);
    }
}
