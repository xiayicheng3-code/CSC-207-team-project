package interface_adapter.login;

/**
 * Listener notified when {@link LoginViewModel} state changes.
 */
public interface LoginViewModelListener {

    /**
     * The login state was updated.
     */
    void stateChanged();

}
