package use_case.comments;

import entity.Comment;

/**
 * Interactor that verifies ownership and deletes an existing comment.
 */
public final class DeleteCommentInteractor extends AbstractCommentInteractor {
    /**
     * Creates an interactor for deleting comments.
     *
     * @param comments data access gateway for comment persistence
     * @param session provider supplying the current authenticated username
     * @param presenter output boundary for presenting comment results or errors
     */
    public DeleteCommentInteractor(CommentDataAccessInterface comments, CurrentUserProvider session,
                                   CommentOutputBoundary presenter) {
        super(comments, session, presenter);
    }

    @Override
    protected Result perform(CommentInputData input, String viewer) {
        Comment existing = ownedComment(input, viewer);
        return new Result(comments.delete(existing), null, "Comment deleted.");
    }
}
