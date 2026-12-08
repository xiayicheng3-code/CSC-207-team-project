package interface_adapter.gene;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * View model holding gene interaction state and notifying property change listeners.
 */
public class GeneInteractionViewModel {

    public static final String STATE_PROPERTY = "state";

    public static final String INTERACTION_DATA_CHANGED =
            "interactionDataChanged";

    private GeneInteractionState state =
            new GeneInteractionState();

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public GeneInteractionState getState() {
        return state;
    }

    public void setState(GeneInteractionState state) {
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
     * Fires a property change event indicating underlying interaction data changed.
     */
    public void fireInteractionDataChanged() {

        support.firePropertyChange(
                INTERACTION_DATA_CHANGED, null, state);
    }
}