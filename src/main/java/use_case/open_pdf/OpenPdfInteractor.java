package use_case.open_pdf;

import entity.PdfFile;

/**
 * Interactor for validating ownership and opening a PDF from a user's library.
 */
public class OpenPdfInteractor implements OpenPdfInputBoundary {
    private final OpenPdfDataAccessInterface dataAccess;
    private final OpenPdfOutputBoundary outputBoundary;
    private final String userId;

    /**
     * Creates an open PDF interactor for the specified user.
     *
     * @param dataAccess the data access interface for PDF libraries and file paths
     * @param outputBoundary the output boundary for presenting open PDF results
     * @param userId the identifier of the current user
     */
    public OpenPdfInteractor(OpenPdfDataAccessInterface dataAccess,
                             OpenPdfOutputBoundary outputBoundary,
                             String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute(OpenPdfInputData inputData) {
        String pdfId = inputData.getPdfId();
        if (pdfId == null || pdfId.isBlank()) {
            outputBoundary.prepareFailView("Select a PDF to open.");
            return;
        }

        PdfFile pdf = dataAccess.loadPdfLibrary(userId).getPdf(pdfId);
        if (pdf == null || !pdf.belongsTo(userId)) {
            outputBoundary.prepareFailView("This PDF is not in your library.");
            return;
        }

        String filePath = dataAccess.getFilePath(pdfId);
        if (filePath == null) {
            outputBoundary.prepareFailView("The file could not be loaded.");
            return;
        }
        outputBoundary.prepareSuccessView(new OpenPdfOutputData(pdf.getFileName(), filePath));
    }
}