package interface_adapter.gene;

import java.util.List;
import use_case.gene.GeneOutputData.GeneInfo;

/**
 * Immutable state holding genes, status messages, and error messages for the gene view.
 */
public class GeneState {

    private final List<GeneInfo> genes;
    private final String message;
    private final String errorMessage;

    /**
     * Creates an empty gene state with no genes or messages.
     */
    public GeneState() {
        this(List.of(), "", "");
    }

    /**
     * Creates a gene state with the given genes and messages.
     *
     * @param genes the list of gene summaries
     * @param message the status message to display
     * @param errorMessage the error message to display
     */
    public GeneState(List<GeneInfo> genes,
                     String message,
                     String errorMessage) {

        this.genes = List.copyOf(genes);
        this.message = message;
        this.errorMessage = errorMessage;
    }

    public List<GeneInfo> getGenes() {
        return genes;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}