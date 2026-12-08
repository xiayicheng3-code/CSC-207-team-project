package interface_adapter.open_pdf;

import use_case.open_pdf.OpenPdfInputBoundary;
import use_case.open_pdf.OpenPdfInputData;

/**
 * Controller for opening a stored PDF file.
 */
public class OpenPdfController {
    private final OpenPdfInputBoundary openPdfUseCaseInteractor;

    /**
     * Creates a controller backed by the given open-PDF interactor.
     *
     * @param openPdfUseCaseInteractor the interactor handling opening PDFs
     */
    public OpenPdfController(OpenPdfInputBoundary openPdfUseCaseInteractor) {
        this.openPdfUseCaseInteractor = openPdfUseCaseInteractor;
    }

    /**
     * Opens the PDF identified by the given ID.
     *
     * @param pdfId the identifier of the PDF to open
     */
    public void execute(String pdfId) {
        final OpenPdfInputData inputData = new OpenPdfInputData(pdfId);
        openPdfUseCaseInteractor.execute(inputData);
    }
}