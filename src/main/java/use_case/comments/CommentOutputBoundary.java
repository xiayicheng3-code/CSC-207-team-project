package use_case.comments;

/**
 * Output boundary for presenting comment thread snapshots or error messages.
 */
public interface CommentOutputBoundary {
    /**
     * Prepares the view with the resulting comment thread snapshot.
     *
     * @param output authorized comment display snapshot
     */
    void prepareSuccessView(CommentOutputData output);

    /**
     * Prepares the view when a comment action fails.
     *
     * @param message human-readable error message
     */
    void prepareFailView(String message);
}
