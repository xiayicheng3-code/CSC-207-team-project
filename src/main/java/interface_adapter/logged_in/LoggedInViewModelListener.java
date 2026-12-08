package interface_adapter.logged_in;

/**
 * Listener notified when {@link LoggedInViewModel} state changes.
 */
public interface LoggedInViewModelListener {
    /**
     * Invoked when the logged-in view model state changes.
     */
    void stateChanged();
}
