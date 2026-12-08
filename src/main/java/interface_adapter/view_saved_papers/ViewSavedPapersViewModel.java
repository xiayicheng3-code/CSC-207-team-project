package interface_adapter.view_saved_papers;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for the saved papers library view.
 */
public class ViewSavedPapersViewModel {
    public static final String VIEW_NAME = "My Library";
    private final List<ViewSavedPapersViewModelListener> listeners = new ArrayList<>();
    private ViewSavedPapersState state = new ViewSavedPapersState();

    public ViewSavedPapersState getState() {
        return state;
    }

    public void setState(ViewSavedPapersState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the view model state changes.
     *
     * @param listener the listener to register
     */
    public void addListener(ViewSavedPapersViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (ViewSavedPapersViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
