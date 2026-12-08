package interface_adapter.organize_paper;

/**
 * Listener interface for receiving state change notifications from {@link OrganizePaperViewModel}.
 */
public interface OrganizePaperViewModelListener {

    /**
     * Invoked when the organize paper view model state has changed.
     */
    void stateChanged();
}
