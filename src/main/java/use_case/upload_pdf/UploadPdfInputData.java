package use_case.upload_pdf;

/**
 * Input data for the Upload PDF use case containing file metadata and source path.
 */
public class UploadPdfInputData {
    private final String fileName;
    private final long sizeBytes;
    private final String sourcePath;

    /**
     * Creates upload input data for a selected PDF file.
     *
     * @param fileName the name of the file being uploaded
     * @param sizeBytes the file size in bytes
     * @param sourcePath the local source path of the file
     */
    public UploadPdfInputData(String fileName, long sizeBytes, String sourcePath) {
        this.fileName = fileName;
        this.sizeBytes = sizeBytes;
        this.sourcePath = sourcePath;
    }

    public String getFileName() {
        return this.fileName;
    }

    public long getSizeBytes() {
        return this.sizeBytes;
    }

    public String getSourcePath() {
        return this.sourcePath;
    }
}