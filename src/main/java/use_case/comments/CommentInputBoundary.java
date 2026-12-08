package use_case.comments;

/**
 * Input boundary shared by comment use cases (view, add, edit, and delete).
 */
public interface CommentInputBoundary {
    /**
     * Executes the comment action represented by the given request data.
     *
     * @param input comment request parameters
     */
    void execute(CommentInputData input);
}
