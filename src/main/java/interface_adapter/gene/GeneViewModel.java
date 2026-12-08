package interface_adapter.gene;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * View model holding gene state and notifying property change listeners.
 */
public class GeneViewModel {

    public static final String STATE_PROPERTY = "state";
    public static final String GENE_DATA_CHANGED = "geneDataChanged";

    private GeneState state = new GeneState();

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public GeneState getState() {
        return state;
    }

    public void setState(GeneState state) {
        this.state = state;
    }

    /**
     * Registers a property change listener on this view model.
     *
     * @param listener the listener to register
     */
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(listener);
    }

    /**
     * Unregisters a previously registered property change listener.
     *
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(
            PropertyChangeListener listener) {

        support.removePropertyChangeListener(listener);
    }

    /**
     * Fires a property change event indicating the view model state changed.
     */
    public void firePropertyChanged() {
        support.firePropertyChange(
                STATE_PROPERTY, null, state);
    }

    /**
     * Fires a property change event indicating underlying gene data changed.
     */
    public void fireGeneDataChanged() {
        support.firePropertyChange(
                GENE_DATA_CHANGED, null, state);
    }
}