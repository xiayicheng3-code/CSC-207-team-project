package interface_adapter.remove_paper;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the RemovePaper View.
 */
public class RemovePaperViewModel {
    public static final String VIEW_NAME = "remove paper";
    private final List<RemovePaperViewModelListener> listeners = new ArrayList<>();
    private RemovePaperState state = new RemovePaperState();

    public RemovePaperState getState() {
        return state;
    }

    public void setState(RemovePaperState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the view model state changes.
     *
     * @param listener the listener to register
     */
    public void addListener(RemovePaperViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (RemovePaperViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    // Retained for the existing console demos.
    public String getMessage() {
        return state.getMessage();
    }

    /**
     * Sets the status message on the underlying state.
     *
     * @param message the status message to set
     */
    public void setMessage(String message) {
        state.setMessage(message);
    }
}
