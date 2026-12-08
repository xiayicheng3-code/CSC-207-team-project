package interface_adapter.remove_paper;

import use_case.remove_paper.RemovePaperOutputBoundary;

/**
 * Presenter for the remove paper use case.
 */
public class RemovePaperPresenter implements RemovePaperOutputBoundary {
    private final RemovePaperViewModel viewModel;

    /**
     * Constructs a {@code RemovePaperPresenter} with the given view model.
     *
     * @param viewModel the view model to update with removal results
     */
    public RemovePaperPresenter(RemovePaperViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.getState().setMessage("Paper removed successfully.");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
