package interface_adapter.delete_pdf;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the DeletePdf View.
 */
public class DeletePdfViewModel {
    public static final String VIEW_NAME = "delete pdf";
    private final List<DeletePdfViewModelListener> listeners = new ArrayList<>();
    private DeletePdfState state = new DeletePdfState();

    public DeletePdfState getState() {
        return state;
    }

    public void setState(DeletePdfState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the view model state changes.
     *
     * @param listener the listener to register
     */
    public void addListener(DeletePdfViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the view model state has changed.
     */
    public void notifyStateChanged() {
        for (DeletePdfViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}