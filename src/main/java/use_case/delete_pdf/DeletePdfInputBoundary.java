package use_case.delete_pdf;

/**
 * Input boundary for the delete-PDF use case.
 */
public interface DeletePdfInputBoundary {
    /**
     * Deletes the specified PDF from the user's library and underlying file storage.
     *
     * @param inputData input containing the identifier of the PDF to delete
     */
    void execute(DeletePdfInputData inputData);

    /**
     * Checks whether the specified PDF exists in the user's library and can be deleted.
     *
     * @param inputData input containing the identifier of the PDF to check
     * @return {@code true} if the PDF is non-blank and present in the user's library, {@code false} otherwise
     */
    boolean canDelete(DeletePdfInputData inputData);
}