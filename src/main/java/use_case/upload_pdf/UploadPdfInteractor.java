package use_case.upload_pdf;

import entity.PdfFile;
import entity.PdfLibrary;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Interactor for the Upload PDF use case that validates, stores, and registers PDFs in a user's library.
 */
public class UploadPdfInteractor implements UploadPdfInputBoundary {
    private final UploadPdfDataAccessInterface dataAccess;
    private final UploadPdfOutputBoundary outputBoundary;
    private final String userId;

    /**
     * Creates an upload PDF interactor for a specific user.
     *
     * @param dataAccess the data access gateway for storing files and PDF libraries
     * @param outputBoundary the presenter for upload outcomes
     * @param userId the identifier of the user uploading PDFs
     */
    public UploadPdfInteractor(UploadPdfDataAccessInterface dataAccess,
                               UploadPdfOutputBoundary outputBoundary,
                               String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute(UploadPdfInputData inputData) {
        String fileName = inputData.getFileName();
        if (fileName == null || fileName.isBlank()) {
            outputBoundary.prepareFailView("No file was selected.");
            return;
        }
        if (!PdfFile.isPdf(fileName)) {
            outputBoundary.prepareFailView("Only PDF files are supported.");
            return;
        }
        if (!PdfFile.isWithinSizeLimit(inputData.getSizeBytes())) {
            outputBoundary.prepareFailView("File must be under 50 MB.");
            return;
        }

        PdfFile pdf = new PdfFile(UUID.randomUUID().toString(), userId, fileName,
                inputData.getSizeBytes(), LocalDateTime.now());
        try {
            dataAccess.storeFile(pdf.getId(), inputData.getSourcePath());
        } catch (IOException e) {
            outputBoundary.prepareFailView("Upload failed. Please try again.");
            return;
        }

        PdfLibrary library = dataAccess.loadPdfLibrary(userId);
        library.addPdf(pdf);
        dataAccess.savePdfLibrary(userId, library);
        outputBoundary.prepareSuccessView();
    }
}