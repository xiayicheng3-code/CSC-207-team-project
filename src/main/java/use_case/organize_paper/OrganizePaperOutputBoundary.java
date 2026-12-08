package use_case.organize_paper;

/**
 * Output boundary for the organize paper use case.
 */
public interface OrganizePaperOutputBoundary {

    /**
     * Prepares the view displaying the loaded paper library and available genes.
     *
     * @param data the output data representing the current library state
     */
    void prepareLibraryView(OrganizePaperOutputData data);

    /**
     * Prepares the success view after gene tags have been added to a paper.
     *
     * @param data the updated library output data
     */
    void prepareSuccessView(OrganizePaperOutputData data);

    /**
     * Prepares the failure view with an error message.
     *
     * @param message the explanation of why organizing the paper failed
     */
    void prepareFailView(String message);
}
