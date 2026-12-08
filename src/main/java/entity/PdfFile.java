package entity;

import java.time.LocalDateTime;

/**
 * Represents a PDF file uploaded by a user, including its name, size, owner, and upload timestamp.
 *
 * <p>Used by UploadPdf, AssociatePdfToPaper, OpenPdf, and DeletePdf use cases.
 */
public class PdfFile {
    public static final long MAX_SIZE_BYTES = 50L * 1024 * 1024; // 50 MB Max Size

    private final String id;
    private final String ownerId;
    private final String fileName;
    private final long sizeBytes;
    private final LocalDateTime uploadedAt;

    /**
     * Creates a validated PDF file entity.
     *
     * @param id the unique PDF identifier
     * @param ownerId the identifier of the owning user
     * @param fileName the name of the uploaded PDF file
     * @param sizeBytes the file size in bytes
     * @param uploadedAt the timestamp when the PDF was uploaded
     * @throws IllegalArgumentException if the file is not a PDF or exceeds the allowed size limit
     */
    public PdfFile(String id, String ownerId, String fileName, long sizeBytes, LocalDateTime uploadedAt) {
        // Check Business Rules
        if (!isPdf(fileName)) {
            throw new IllegalArgumentException("Only PDF files are supported.");
        }
        if (!isWithinSizeLimit(sizeBytes)) {
            throw new IllegalArgumentException("File must be under 50 MB.");
        }
        this.id = id;
        this.ownerId = ownerId;
        this.fileName = fileName;
        this.sizeBytes = sizeBytes;
        this.uploadedAt = uploadedAt;
    }

    /**
     * Checks whether the given file name has a {@code .pdf} extension.
     *
     * @param fileName the file name to check
     * @return {@code true} if the file name ends with {@code .pdf}, case-insensitively
     */
    public static boolean isPdf(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(".pdf");
    }

    /**
     * Checks whether the given file size is positive and within the maximum allowed limit.
     *
     * @param sizeBytes the file size in bytes
     * @return {@code true} if {@code sizeBytes} is greater than zero and at most {@link #MAX_SIZE_BYTES}
     */
    public static boolean isWithinSizeLimit(long sizeBytes) {
        return sizeBytes > 0 && sizeBytes <= MAX_SIZE_BYTES;
    }

    /**
     * Checks whether this PDF file is owned by the specified user.
     *
     * @param userId the user identifier to compare against the file owner
     * @return {@code true} if this PDF belongs to {@code userId}, {@code false} otherwise
     */
    public boolean belongsTo(String userId) {
        return ownerId.equals(userId);
    }

    // Getter methods
    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getFileName() {
        return fileName;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}