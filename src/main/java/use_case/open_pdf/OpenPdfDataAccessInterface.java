package use_case.open_pdf;

import entity.PdfLibrary;

/**
 * Data access interface for loading user PDF libraries and resolving PDF file paths.
 */
public interface OpenPdfDataAccessInterface {

    /**
     * Loads the PDF library owned by the given user.
     *
     * @param userId the identifier of the user whose PDF library should be loaded
     * @return the user's PDF library
     */
    PdfLibrary loadPdfLibrary(String userId);

    /**
     * Resolves the local file path for the specified PDF identifier.
     *
     * @param pdfId the identifier of the PDF to locate
     * @return the file path for the PDF, or null if unavailable
     */
    String getFilePath(String pdfId);
}
