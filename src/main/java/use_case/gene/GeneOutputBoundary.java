package use_case.gene;

/**
 * Output boundary for the gene management use case.
 */
public interface GeneOutputBoundary {

    /**
     * Prepares the success view with the gene output data.
     *
     * @param outputData the output data containing genes and status details
     */
    void prepareSuccessView(GeneOutputData outputData);

    /**
     * Prepares the failure view with an error message.
     *
     * @param errorMessage the explanation of why the operation failed
     */
    void prepareFailView(String errorMessage);
}