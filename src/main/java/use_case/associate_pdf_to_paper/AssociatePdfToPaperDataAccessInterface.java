package use_case.associate_pdf_to_paper;

import entity.PaperLibrary;
import entity.PdfLibrary;

/**
 * Data access gateway for associating a stored PDF with a paper in a user's library.
 */
public interface AssociatePdfToPaperDataAccessInterface {
    /**
     * Loads the paper library belonging to the given user.
     *
     * @param userId identifier of the user
     * @return the user's paper library
     */
    PaperLibrary loadLibrary(String userId);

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
}