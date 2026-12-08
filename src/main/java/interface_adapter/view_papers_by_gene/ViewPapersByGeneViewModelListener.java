package interface_adapter.view_papers_by_gene;

/**
 * Listener interface for receiving state change notifications from {@link ViewPapersByGeneViewModel}.
 */
public interface ViewPapersByGeneViewModelListener {

    /**
     * Invoked when the view papers by gene view model state has changed.
     */
    void stateChanged();
}
