package support;

import entity.User;
import java.util.HashMap;
import java.util.Map;
import use_case.AccountStorageException;
import use_case.PasswordService;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

/**
 * Isolates interactor tests from real storage, cryptography, and Swing.
 */
public final class AccountTestData {
    private AccountTestData() {
    }

    public static final PasswordService PASSWORDS = new PasswordService() {
        public String hash(String password) {
            return "test:" + password;
        }

        public boolean matches(String password, String encoded) {
            return hash(password).equals(encoded);
        }
    };

    /**
     * In-memory user data access double for account interactor tests with injectable storage failures.
     */
    public static class Users implements LoginUserDataAccessInterface,
            SignupUserDataAccessInterface, LogoutUserDataAccessInterface {
        public final Map<String, User> records = new HashMap<>();
        public boolean failSave;
        public boolean failRead;
        private String current;

        /**
         * Checks whether a user record with the given username exists in the in-memory map.
         *
         * @param name the username to check
         * @return {@code true} if a matching user record exists, {@code false} otherwise
         */
        public boolean existsByName(String name) {
            return records.containsKey(name);
        }

        /**
         * Stores the given user record unless {@link #failSave} is set to simulate a storage error.
         *
         * @param user the user record to save
         * @throws AccountStorageException if {@link #failSave} is {@code true}
         */
        public void save(User user) {
            if (failSave) {
                throw new AccountStorageException("Test failure", null);
            }
            records.put(user.getName(), user);
        }

        /**
         * Retrieves the user record for the given username unless {@link #failRead} is set.
         *
         * @param name the username to look up
         * @return the matching user record, or {@code null} if not found
         * @throws AccountStorageException if {@link #failRead} is {@code true}
         */
        public User get(String name) {
            if (failRead) {
                throw new AccountStorageException("Test failure", null);
            }
            return records.get(name);
        }

        public String getCurrentUsername() {
            return current;
        }

        public void setCurrentUsername(String name) {
            current = name;
        }
    }
}
