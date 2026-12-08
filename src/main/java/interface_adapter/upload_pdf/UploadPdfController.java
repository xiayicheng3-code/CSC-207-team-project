package interface_adapter.upload_pdf;

import use_case.upload_pdf.UploadPdfInputBoundary;
import use_case.upload_pdf.UploadPdfInputData;

/**
 * Controller for the upload PDF use case.
 */
public class UploadPdfController {
    private final UploadPdfInputBoundary uploadPdfUseCaseInteractor;

    /**
     * Constructs an {@code UploadPdfController} with the given interactor.
     *
     * @param uploadPdfUseCaseInteractor the interactor that executes PDF uploads
     */
    public UploadPdfController(UploadPdfInputBoundary uploadPdfUseCaseInteractor) {
        this.uploadPdfUseCaseInteractor = uploadPdfUseCaseInteractor;
    }

    /**
     * Executes the upload PDF use case for the specified file metadata.
     *
     * @param fileName the name of the PDF file to upload
     * @param sizeBytes the size of the PDF file in bytes
     * @param sourcePath the local path of the source PDF file
     */
    public void execute(String fileName, long sizeBytes, String sourcePath) {
        final UploadPdfInputData inputData = new UploadPdfInputData(fileName, sizeBytes, sourcePath);
        uploadPdfUseCaseInteractor.execute(inputData);
    }
}