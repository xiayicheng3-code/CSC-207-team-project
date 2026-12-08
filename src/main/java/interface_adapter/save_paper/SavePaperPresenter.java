package interface_adapter.save_paper;

import use_case.save_paper.SavePaperOutputBoundary;

/**
 * Presenter for the save paper use case.
 */
public class SavePaperPresenter implements SavePaperOutputBoundary {
    private final SavePaperViewModel viewModel;

    /**
     * Constructs a {@code SavePaperPresenter} with the given view model.
     *
     * @param viewModel the view model to update with save results
     */
    public SavePaperPresenter(SavePaperViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.getState().setMessage("Paper saved to your library.");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
