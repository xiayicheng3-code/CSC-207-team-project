package use_case.comments;

/**
 * Runtime exception indicating a persistence failure while reading or writing comments.
 */
public class CommentStorageException extends RuntimeException {
    /**
     * Creates a comment storage exception with a detail message and underlying cause.
     *
     * @param message detail message describing the storage failure
     * @param cause underlying exception that triggered the failure
     */
    public CommentStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
