package use_case.comments;

/**
 * Interactor that loads comments for a paper visible to the current viewer.
 */
public final class ViewCommentsInteractor extends AbstractCommentInteractor {
    /**
     * Creates an interactor for viewing comments on a paper.
     *
     * @param comments data access gateway for comment retrieval
     * @param session provider supplying the current authenticated username
     * @param presenter output boundary for presenting comment snapshots or errors
     */
    public ViewCommentsInteractor(CommentDataAccessInterface comments, CurrentUserProvider session,
                                  CommentOutputBoundary presenter) {
        super(comments, session, presenter);
    }

    @Override
    protected Result perform(CommentInputData input, String viewer) {
        return new Result(comments.findByPaper(input.getPaperId()), null, "");
    }
}
