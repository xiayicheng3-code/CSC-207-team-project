package interface_adapter.save_paper;

/**
 * Listener interface for receiving state change notifications from {@link SavePaperViewModel}.
 */
public interface SavePaperViewModelListener {

    /**
     * Invoked when the save paper view model state has changed.
     */
    void stateChanged();
}
