package use_case.upload_pdf;

import entity.PdfLibrary;
import java.io.IOException;

/**
 * Data access interface for storing uploaded PDF files and persisting a user's PDF library.
 */
public interface UploadPdfDataAccessInterface {
    /**
     * Loads the PDF library for the specified user.
     *
     * @param userId the identifier of the user
     * @return the user's PDF library
     */
    PdfLibrary loadPdfLibrary(String userId);

    /**
     * Saves the updated PDF library for the specified user.
     *
     * @param userId the identifier of the user
     * @param library the PDF library to persist
     */
    void savePdfLibrary(String userId, PdfLibrary library);

    /**
     * Copies and stores the uploaded PDF file from its source path under the given PDF identifier.
     *
     * @param pdfId the unique identifier assigned to the PDF file
     * @param sourcePath the local file system path of the PDF to upload
     * @throws IOException if the file cannot be read or stored
     */
    void storeFile(String pdfId, String sourcePath) throws IOException;
}