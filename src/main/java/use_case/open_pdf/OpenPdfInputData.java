package use_case.open_pdf;

/**
 * Input data for the open PDF use case.
 */
public class OpenPdfInputData {
    private final String pdfId;

    /**
     * Creates input data specifying which PDF to open.
     *
     * @param pdfId the identifier of the PDF to open
     */
    public OpenPdfInputData(String pdfId) {
        this.pdfId = pdfId;
    }

    public String getPdfId() {
        return this.pdfId;
    }
}