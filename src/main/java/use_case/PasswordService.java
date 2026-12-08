package use_case;

/**
 * Keeps the use cases independent of a particular password-encoding algorithm.
 */
public interface PasswordService {
    /**
     * Hashes a plaintext password using the configured encoding algorithm.
     *
     * @param password plaintext password to hash
     * @return encoded password hash
     */
    String hash(String password);

    /**
     * Checks whether a plaintext password matches a previously encoded hash.
     *
     * @param password plaintext password to verify
     * @param encodedHash stored encoded hash to compare against
     * @return {@code true} if the password matches the hash, {@code false} otherwise
     */
    boolean matches(String password, String encodedHash);
}
