package entity;

/**
 * Creates accounts after the signup use case has encoded the password.
 */
public class UserFactory {
    /**
     * Creates a new {@link User} instance with the given username and password hash.
     *
     * @param name the username of the new user
     * @param passwordHash the encoded password hash
     * @return the newly constructed {@link User}
     */
    public User create(String name, String passwordHash) {
        return new User(name, passwordHash);
    }
}
