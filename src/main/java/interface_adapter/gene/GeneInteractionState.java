package interface_adapter.gene;

import java.util.List;
import use_case.gene.GeneInteractionOutputData.InteractionInfo;

/**
 * Immutable state holding gene interactions, status messages, and error messages for the view.
 */
public class GeneInteractionState {

    private final List<InteractionInfo> interactions;
    private final String message;
    private final String errorMessage;

    /**
     * Creates an empty gene interaction state with no interactions or messages.
     */
    public GeneInteractionState() {
        this(List.of(), "", "");
    }

    /**
     * Creates a gene interaction state with the given interactions and messages.
     *
     * @param interactions the list of gene interaction summaries
     * @param message the status message to display
     * @param errorMessage the error message to display
     */
    public GeneInteractionState(
            List<InteractionInfo> interactions,
            String message,
            String errorMessage) {

        this.interactions = List.copyOf(interactions);
        this.message = message;
        this.errorMessage = errorMessage;
    }

    public List<InteractionInfo> getInteractions() {
        return interactions;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}