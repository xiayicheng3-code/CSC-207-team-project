package use_case.save_paper;

/**
 * Output boundary for presenting the result of the Save Paper use case.
 */
public interface SavePaperOutputBoundary {
    /**
     * Presents the success view after a paper is saved.
     */
    void prepareSuccessView();

    /**
     * Presents the failure view when saving a paper fails.
     *
     * @param errorMessage explanation of why saving failed
     */
    void prepareFailView(String errorMessage);
}
