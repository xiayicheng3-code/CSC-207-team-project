package use_case.associate_pdf_to_paper;

/**
 * Output boundary for presenting the result of associating a PDF with a paper.
 */
public interface AssociatePdfToPaperOutputBoundary {
    /**
     * Prepares the view after the PDF has been successfully associated with the paper.
     */
    void prepareSuccessView();

    /**
     * Prepares the view when the association fails.
     *
     * @param errorMessage human-readable explanation of the failure
     */
    void prepareFailView(String errorMessage);
}