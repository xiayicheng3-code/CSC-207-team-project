package use_case.logout;

/**
 * Ends the local session and reports the former username to the presenter.
 */
public class LogoutInteractor implements LogoutInputBoundary {
    private final LogoutUserDataAccessInterface users;
    private final LogoutOutputBoundary presenter;

    /**
     * Creates a logout interactor with user session and presenter dependencies.
     *
     * @param users the data access interface managing the current user session
     * @param presenter the output boundary for presenting logout results
     */
    public LogoutInteractor(LogoutUserDataAccessInterface users, LogoutOutputBoundary presenter) {
        this.users = users;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        String username = users.getCurrentUsername();
        users.setCurrentUsername(null);
        presenter.prepareSuccessView(new LogoutOutputData(username == null ? "" : username));
    }
}
