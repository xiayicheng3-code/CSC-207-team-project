package interface_adapter.view_saved_papers;

import use_case.view_saved_papers.ViewSavedPapersOutputBoundary;
import use_case.view_saved_papers.ViewSavedPapersOutputData;

/**
 * Presenter for the view saved papers use case.
 */
public class ViewSavedPapersPresenter implements ViewSavedPapersOutputBoundary {
    private final ViewSavedPapersViewModel viewModel;

    /**
     * Constructs a {@code ViewSavedPapersPresenter} with the given view model.
     *
     * @param viewModel the view model to update with saved paper URLs
     */
    public ViewSavedPapersPresenter(ViewSavedPapersViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewSavedPapersOutputData outputData) {
        final ViewSavedPapersState state = viewModel.getState();
        state.setSavedUrls(outputData.getSavedUrls());
        state.setMessage(outputData.getSavedUrls().isEmpty() ? "No saved papers yet." : "");
        viewModel.notifyStateChanged();
    }
}
