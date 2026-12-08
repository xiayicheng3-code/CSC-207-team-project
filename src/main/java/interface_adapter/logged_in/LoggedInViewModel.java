package interface_adapter.logged_in;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for the logged-in view.
 */
public class LoggedInViewModel {
    public static final String VIEW_NAME = "logged in";
    private final List<LoggedInViewModelListener> listeners = new ArrayList<>();
    private LoggedInState state = new LoggedInState();

    public LoggedInState getState() {
        return state;
    }

    public void setState(LoggedInState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the logged-in state changes.
     *
     * @param listener the listener to register
     */
    public void addListener(LoggedInViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the logged-in state has changed.
     */
    public void notifyStateChanged() {
        for (LoggedInViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
