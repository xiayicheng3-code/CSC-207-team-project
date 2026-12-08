package use_case;

/**
 * A storage failure which account use cases can translate into a user-facing error.
 */
public class AccountStorageException extends RuntimeException {
    /**
     * Creates a storage exception with a descriptive message and underlying cause.
     *
     * @param message detail message describing the storage failure
     * @param cause underlying exception that caused the failure
     */
    public AccountStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
