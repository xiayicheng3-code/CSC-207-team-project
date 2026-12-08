package use_case.associate_pdf_to_paper;

/**
 * Input data specifying which PDF to associate with which paper.
 */
public class AssociatePdfToPaperInputData {
    private final String paperUrl;
    private final String pdfId;

    /**
     * Creates input data for associating a PDF with a paper.
     *
     * @param paperUrl URL identifying the target paper
     * @param pdfId identifier of the PDF to attach
     */
    public AssociatePdfToPaperInputData(String paperUrl, String pdfId) {
        this.paperUrl = paperUrl;
        this.pdfId = pdfId;
    }

    public String getPaperUrl() {
        return this.paperUrl;
    }

    public String getPdfId() {
        return this.pdfId;
    }
}