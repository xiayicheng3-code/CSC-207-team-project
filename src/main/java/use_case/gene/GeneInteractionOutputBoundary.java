package use_case.gene;

/**
 * Output boundary for the gene interaction use case.
 */
public interface GeneInteractionOutputBoundary {

    /**
     * Prepares the success view with the updated interaction output data.
     *
     * @param outputData the output data containing interactions and status details
     */
    void prepareSuccessView(
            GeneInteractionOutputData outputData);

    /**
     * Prepares the failure view with an error message.
     *
     * @param errorMessage the explanation of why the operation failed
     */
    void prepareFailView(String errorMessage);
}