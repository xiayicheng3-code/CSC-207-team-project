package interface_adapter.organize_paper;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the OrganizePaper View.
 */
public class OrganizePaperViewModel {
    public static final String VIEW_NAME = "Organize papers";
    private final List<OrganizePaperViewModelListener> listeners = new ArrayList<>();
    private OrganizePaperState state = new OrganizePaperState();

    public OrganizePaperState getState() {
        return state;
    }

    public void setState(OrganizePaperState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the view model state changes.
     *
     * @param listener the listener to register
     */
    public void addListener(OrganizePaperViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (OrganizePaperViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
