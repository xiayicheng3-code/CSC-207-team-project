package interface_adapter.comments;

import java.util.ArrayList;
import java.util.List;

/**
 * View model holding the current comments presentation state, error message, and change listeners.
 */
public final class CommentsViewModel {
    private final List<Runnable> listeners = new ArrayList<>();
    private CommentsState state;
    private String error;

    public CommentsState getState() {
        return state;
    }

    public String getError() {
        return error;
    }

    /**
     * Registers a listener to be invoked whenever the view model changes.
     *
     * @param listener the callback to invoke on updates
     */
    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    /**
     * Updates the comments state, clears any error, and notifies listeners.
     *
     * @param state the new comments presentation state
     */
    public void show(CommentsState state) {
        this.state = state;
        this.error = null;
        notifyListeners();
    }

    /**
     * Records an error message and notifies listeners.
     *
     * @param error the error message to display
     */
    public void fail(String error) {
        this.error = error;
        notifyListeners();
    }

    /**
     * Clears the current state and error message, then notifies listeners.
     */
    public void clear() {
        state = null;
        error = null;
        notifyListeners();
    }

    private void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
