package use_case.associate_pdf_to_paper;

/**
 * Input boundary for the associate-PDF-to-paper use case.
 */
public interface AssociatePdfToPaperInputBoundary {
    /**
     * Associates the requested PDF with the specified paper in the user's library.
     *
     * @param inputData input containing the target paper URL and PDF identifier
     */
    void execute(AssociatePdfToPaperInputData inputData);

    /**
     * Checks whether associating the requested PDF will replace a different PDF already attached to the paper.
     *
     * @param inputData input containing the target paper URL and PDF identifier
     * @return {@code true} if the paper already has a different PDF attached, {@code false} otherwise
     */
    boolean willReplacePdf(AssociatePdfToPaperInputData inputData);
}