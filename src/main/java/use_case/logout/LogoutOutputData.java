package use_case.logout;

/**
 * Output Data for the Logout Use Case.
 */
public class LogoutOutputData {

    private final String username;

    /**
     * Creates logout output data for the signed-out user.
     *
     * @param username the username of the user who logged out
     */
    public LogoutOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
