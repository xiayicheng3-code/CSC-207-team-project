package use_case.comments;

import entity.Comment;
import java.time.Clock;

/**
 * Interactor that verifies ownership and updates the text of an existing comment.
 */
public final class EditCommentInteractor extends AbstractCommentInteractor {
    private final Clock clock;

    /**
     * Creates an interactor for editing comments.
     *
     * @param comments data access gateway for comment persistence
     * @param session provider supplying the current authenticated username
     * @param presenter output boundary for presenting comment results or errors
     * @param clock clock used to timestamp comment edits
     */
    public EditCommentInteractor(CommentDataAccessInterface comments, CurrentUserProvider session,
                                 CommentOutputBoundary presenter, Clock clock) {
        super(comments, session, presenter);
        this.clock = clock;
    }

    @Override
    protected Result perform(CommentInputData input, String viewer) {
        Comment existing = ownedComment(input, viewer);
        return new Result(comments.update(existing, validatedText(input.getText()), clock.instant()), existing.getId(),
                "Changes saved.");
    }
}
