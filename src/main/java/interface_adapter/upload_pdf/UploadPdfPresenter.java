package interface_adapter.upload_pdf;

import use_case.upload_pdf.UploadPdfOutputBoundary;

/**
 * Presenter for the upload PDF use case.
 */
public class UploadPdfPresenter implements UploadPdfOutputBoundary {
    private final UploadPdfViewModel viewModel;

    /**
     * Constructs an {@code UploadPdfPresenter} with the given view model.
     *
     * @param viewModel the view model to update with upload results
     */
    public UploadPdfPresenter(UploadPdfViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.getState().setMessage("PDF uploaded.");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}