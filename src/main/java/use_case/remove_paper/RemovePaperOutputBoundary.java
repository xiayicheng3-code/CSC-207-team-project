package use_case.remove_paper;

/**
 * Output boundary for the remove paper use case.
 */
public interface RemovePaperOutputBoundary {

    /**
     * Prepares the success view after a paper has been removed.
     */
    void prepareSuccessView();

    /**
     * Prepares the failure view with an error message.
     *
     * @param errorMessage the explanation of why removing the paper failed
     */
    void prepareFailView(String errorMessage);
}
