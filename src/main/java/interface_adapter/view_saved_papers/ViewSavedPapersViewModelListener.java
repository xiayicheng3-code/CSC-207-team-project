package interface_adapter.view_saved_papers;

/**
 * Listener interface for receiving state change notifications from {@link ViewSavedPapersViewModel}.
 */
public interface ViewSavedPapersViewModelListener {

    /**
     * Invoked when the view saved papers view model state has changed.
     */
    void stateChanged();
}
