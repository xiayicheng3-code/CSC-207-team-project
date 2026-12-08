package interface_adapter.open_pdf;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the OpenPdf View.
 */
public class OpenPdfViewModel {
    public static final String VIEW_NAME = "open pdf";
    private final List<OpenPdfViewModelListener> listeners = new ArrayList<>();
    private OpenPdfState state = new OpenPdfState();

    public OpenPdfState getState() {
        return state;
    }

    public void setState(OpenPdfState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the view model state changes.
     *
     * @param listener the listener to register
     */
    public void addListener(OpenPdfViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the view model state has changed.
     */
    public void notifyStateChanged() {
        for (OpenPdfViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}