package interface_adapter.associate_pdf_to_paper;

import use_case.associate_pdf_to_paper.AssociatePdfToPaperOutputBoundary;

/**
 * Presenter for the associate-PDF-to-paper use case.
 */
public class AssociatePdfToPaperPresenter implements AssociatePdfToPaperOutputBoundary {
    private final AssociatePdfToPaperViewModel viewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param viewModel the view model updated with association outcomes
     */
    public AssociatePdfToPaperPresenter(AssociatePdfToPaperViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.getState().setMessage("PDF attached to the paper.");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}