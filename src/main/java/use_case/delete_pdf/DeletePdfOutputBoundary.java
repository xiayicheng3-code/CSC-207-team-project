package use_case.delete_pdf;

/**
 * Output boundary for presenting the result of deleting a PDF.
 */
public interface DeletePdfOutputBoundary {
    /**
     * Prepares the view after the PDF has been successfully deleted.
     */
    void prepareSuccessView();

    /**
     * Prepares the view when deleting the PDF fails.
     *
     * @param errorMessage human-readable explanation of the failure
     */
    void prepareFailView(String errorMessage);
}