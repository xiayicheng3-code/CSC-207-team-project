package use_case.visualize_genes;

/**
 * Unchecked exception thrown when loading or caching a gene graph snapshot fails.
 */
public class GeneGraphStorageException extends RuntimeException {
    /**
     * Creates a storage exception with a detail message and underlying cause.
     *
     * @param message description of the storage failure
     * @param cause the underlying exception, or null if none
     */
    public GeneGraphStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
