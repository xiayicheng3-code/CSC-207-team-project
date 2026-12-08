package interface_adapter.signup;

/**
 * Listener interface for receiving state change notifications from {@link SignupViewModel}.
 */
public interface SignupViewModelListener {

    /**
     * The signup state was updated.
     */
    void stateChanged();

}
