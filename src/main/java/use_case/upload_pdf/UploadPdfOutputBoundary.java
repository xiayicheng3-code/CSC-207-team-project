package use_case.upload_pdf;

/**
 * Output boundary for presenting the result of the Upload PDF use case.
 */
public interface UploadPdfOutputBoundary {
    /**
     * Presents the success view after a PDF is uploaded and added to the library.
     */
    void prepareSuccessView();

    /**
     * Presents the failure view when a PDF upload is rejected or fails.
     *
     * @param errorMessage explanation of why the upload failed
     */
    void prepareFailView(String errorMessage);
}
