package interface_adapter.delete_pdf;

import use_case.delete_pdf.DeletePdfOutputBoundary;

/**
 * Presenter for the delete-PDF use case.
 */
public class DeletePdfPresenter implements DeletePdfOutputBoundary {
    private final DeletePdfViewModel viewModel;

    /**
     * Creates a presenter that updates the given delete-PDF view model.
     *
     * @param viewModel the view model updated with deletion outcomes
     */
    public DeletePdfPresenter(DeletePdfViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.getState().setMessage("PDF deleted.");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}