package use_case.delete_pdf;

/**
 * Input data identifying the PDF to delete from the user's library.
 */
public class DeletePdfInputData {
    private final String pdfId;

    /**
     * Creates input data for deleting a PDF.
     *
     * @param pdfId identifier of the PDF to delete
     */
    public DeletePdfInputData(String pdfId) {
        this.pdfId = pdfId;
    }

    public String getPdfId() {
        return this.pdfId;
    }
}