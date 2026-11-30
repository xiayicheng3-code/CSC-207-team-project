package interface_adapter.comments;

import use_case.comments.CommentOutputBoundary;
import use_case.comments.CommentOutputData;
import use_case.comments.CurrentUserProvider;

public final class CommentsPresenter implements CommentOutputBoundary {
    private final CommentsViewModel model;
    private final CurrentUserProvider session;

    public CommentsPresenter(CommentsViewModel model, CurrentUserProvider session) {
        this.model = model;
        this.session = session;
    }

    @Override
    public void prepareSuccessView(CommentOutputData output) {
        if (output.getViewer().equals(session.getCurrentUsername())) {
            model.show(output);
        }
        else { model.clear(); }
    }

    @Override
    public void prepareFailView(String message) {
        if (session.getCurrentUsername() == null) { model.clear(); }
        model.fail(message);
    }
}
