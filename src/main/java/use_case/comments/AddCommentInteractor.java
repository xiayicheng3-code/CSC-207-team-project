package use_case.comments;

import entity.Comment;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/**
 * Interactor that creates and persists a new comment for the currently signed-in user.
 */
public final class AddCommentInteractor extends AbstractCommentInteractor {
    private final Clock clock;

    /**
     * Creates an interactor for adding comments.
     *
     * @param comments data access gateway for comment persistence
     * @param session provider supplying the current authenticated username
     * @param presenter output boundary for presenting comment results or errors
     * @param clock clock used to timestamp newly created comments
     */
    public AddCommentInteractor(CommentDataAccessInterface comments, CurrentUserProvider session,
                                CommentOutputBoundary presenter, Clock clock) {
        super(comments, session, presenter);
        this.clock = clock;
    }

    @Override
    protected Result perform(CommentInputData input, String viewer) {
        String text = validatedText(input.getText());
        Instant now = clock.instant();
        Comment comment = new Comment(UUID.randomUUID().toString(), input.getPaperId(), viewer,
                text, input.getVisibility(), now, now);
        return new Result(comments.add(comment), comment.getId(), "Comment added.");
    }
}
