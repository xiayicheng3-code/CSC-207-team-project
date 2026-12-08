package interface_adapter.remove_paper;

/**
 * Listener interface for receiving state change notifications from {@link RemovePaperViewModel}.
 */
public interface RemovePaperViewModelListener {

    /**
     * Invoked when the remove paper view model state has changed.
     */
    void stateChanged();
}
