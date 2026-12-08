package interface_adapter.logout;

import use_case.logout.LogoutInputBoundary;

/**
 * Starts logout when the user presses the button.
 */
public class LogoutController {
    private final LogoutInputBoundary interactor;

    /**
     * Creates a controller backed by the given logout use-case interactor.
     *
     * @param interactor the interactor handling logout requests
     */
    public LogoutController(LogoutInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Executes the logout use case for the current user.
     */
    public void execute() {
        interactor.execute();
    }
}
