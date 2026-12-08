package interface_adapter.view_papers_by_gene;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for the view papers by gene screen.
 */
public class ViewPapersByGeneViewModel {
    private final ViewPapersByGeneState state = new ViewPapersByGeneState();
    private final List<ViewPapersByGeneViewModelListener> listeners = new ArrayList<>();

    public ViewPapersByGeneState getState() {
        return state;
    }

    /**
     * Registers a listener to be notified when the view model state changes.
     *
     * @param listener the listener to register
     */
    public void addListener(ViewPapersByGeneViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        listeners.forEach(ViewPapersByGeneViewModelListener::stateChanged);
    }
}
