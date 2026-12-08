package interface_adapter.delete_pdf;

import use_case.delete_pdf.DeletePdfInputBoundary;
import use_case.delete_pdf.DeletePdfInputData;

/**
 * Controller for deleting a stored PDF file.
 */
public class DeletePdfController {
    private final DeletePdfInputBoundary deletePdfUseCaseInteractor;

    /**
     * Creates a controller backed by the given delete-PDF interactor.
     *
     * @param deletePdfUseCaseInteractor the interactor handling PDF deletion
     */
    public DeletePdfController(DeletePdfInputBoundary deletePdfUseCaseInteractor) {
        this.deletePdfUseCaseInteractor = deletePdfUseCaseInteractor;
    }

    /**
     * Deletes the PDF identified by the given ID.
     *
     * @param pdfId the identifier of the PDF to delete
     */
    public void execute(String pdfId) {
        final DeletePdfInputData inputData = new DeletePdfInputData(pdfId);
        deletePdfUseCaseInteractor.execute(inputData);
    }

    /**
     * Checks whether the PDF identified by the given ID can be deleted.
     *
     * @param pdfId the identifier of the PDF to check
     * @return {@code true} if the PDF can be deleted, {@code false} otherwise
     */
    public boolean canDelete(String pdfId) {
        return deletePdfUseCaseInteractor.canDelete(new DeletePdfInputData(pdfId));
    }
}