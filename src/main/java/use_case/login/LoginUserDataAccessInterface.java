package use_case.login;

import entity.User;

/**
 * DAO interface for the Login Use Case.
 */
public interface LoginUserDataAccessInterface {

    /**
     * Returns the user with the given username.
     *
     * @param username the username to look up
     * @return the matching user, or null when the username is null or unknown
     */
    User get(String username);

    /**
     * Sets the currently authenticated username for the active session.
     *
     * @param name the authenticated username, or null to clear the session
     */
    void setCurrentUsername(String name);
}
