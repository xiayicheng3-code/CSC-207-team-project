package use_case.upload_pdf;

/**
 * Input boundary for executing the Upload PDF use case.
 */
public interface UploadPdfInputBoundary {
    /**
     * Validates and uploads a PDF file using the provided input data.
     *
     * @param inputData the metadata and source path of the file to upload
     */
    void execute(UploadPdfInputData inputData);
}