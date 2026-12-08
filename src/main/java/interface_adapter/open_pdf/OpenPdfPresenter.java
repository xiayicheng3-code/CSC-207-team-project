package interface_adapter.open_pdf;

import use_case.open_pdf.OpenPdfOutputBoundary;
import use_case.open_pdf.OpenPdfOutputData;

/**
 * Presenter for the open-PDF use case.
 */
public class OpenPdfPresenter implements OpenPdfOutputBoundary {
    private final OpenPdfViewModel viewModel;

    /**
     * Creates a presenter that updates the given open-PDF view model.
     *
     * @param viewModel the view model updated with open-PDF outcomes
     */
    public OpenPdfPresenter(OpenPdfViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(OpenPdfOutputData outputData) {
        viewModel.getState().setFileName(outputData.getFileName());
        viewModel.getState().setFilePath(outputData.getFilePath());
        viewModel.getState().setMessage("");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setFileName("");
        viewModel.getState().setFilePath("");
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}