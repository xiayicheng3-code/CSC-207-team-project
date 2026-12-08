package interface_adapter.save_paper;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the SavePaper View.
 */
public class SavePaperViewModel {
    public static final String VIEW_NAME = "save paper";
    private final List<SavePaperViewModelListener> listeners = new ArrayList<>();
    private SavePaperState state = new SavePaperState();

    /**
     * Receives the papers returned by user story 1. Call on the Swing event thread.
     */
    public void setSearchResults(java.util.List<entity.Paper> papers) {
        state.setPapers(papers);
        state.setMessage("");
        notifyStateChanged();
    }

    public SavePaperState getState() {
        return state;
    }

    public void setState(SavePaperState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the view model state changes.
     *
     * @param listener the listener to register
     */
    public void addListener(SavePaperViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (SavePaperViewModelListener listener : listeners) {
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
