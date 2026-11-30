package use_case.comments;

import entity.Comment;

public final class DeleteCommentInteractor extends AbstractCommentInteractor {
    public DeleteCommentInteractor(CommentDataAccessInterface comments, CurrentUserProvider session,
                                   CommentOutputBoundary presenter) {
        super(comments, session, presenter);
    }

    @Override
    protected Result perform(CommentInputData input, String viewer) {
        Comment existing = ownedComment(input, viewer);
        comments.delete(existing.getId());
        return new Result(null, "Comment deleted.");
    }
}
