package use_case.signup;

import use_case.AccountStorageException;

/**
 * The name was registered before this signup could be saved.
 */
public final class DuplicateUsernameException extends AccountStorageException {
    /**
     * Creates an exception indicating that the requested username already exists.
     */
    public DuplicateUsernameException() {
        super("This username already exists.", null);
    }
}
