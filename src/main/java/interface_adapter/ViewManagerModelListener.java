package interface_adapter;

/**
 * Listener notified when the active view in {@link ViewManagerModel} changes.
 */
public interface ViewManagerModelListener {

    /**
     * Update which view is currently being displayed.
     */
    void viewChanged();
}
