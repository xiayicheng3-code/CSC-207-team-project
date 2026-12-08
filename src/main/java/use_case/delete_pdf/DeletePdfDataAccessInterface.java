package use_case.delete_pdf;

import entity.PdfLibrary;

/**
 * Data access gateway for removing a PDF from a user's library and deleting its stored file.
 */
public interface DeletePdfDataAccessInterface {
    /**
     * Loads the PDF library belonging to the given user.
     *
     * @param userId identifier of the user
     * @return the user's PDF library
     */
    PdfLibrary loadPdfLibrary(String userId);

    /**
     * Persists the updated PDF library for the given user.
     *
     * @param userId identifier of the user
     * @param library updated PDF library to save
     */
    void savePdfLibrary(String userId, PdfLibrary library);

    /**
     * Deletes the underlying stored PDF file identified by the given PDF ID.
     *
     * @param pdfId identifier of the PDF file to delete
     */
    void deleteFile(String pdfId);
}
