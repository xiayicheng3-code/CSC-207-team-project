package app;

import interface_adapter.comments.*;
import use_case.comments.*;
import view.CommentsView;
import java.time.Clock;
import java.util.List;
import java.util.function.Predicate;

/** Assembles comments without taking ownership of the team's paper search/library implementation. */
public final class CommentsModule {
    private CommentsModule() { }

    public static CommentsView create(CommentDataAccessInterface comments, CurrentUserProvider session,
                                      List<PaperDetails> papers, Predicate<String> confirmation) {
        CommentsViewModel model = new CommentsViewModel();
        CommentsPresenter presenter = new CommentsPresenter(model, session);
        CommentsController controller = new CommentsController(
                new AddCommentInteractor(comments, session, presenter, Clock.systemUTC()),
                new EditCommentInteractor(comments, session, presenter, Clock.systemUTC()),
                new DeleteCommentInteractor(comments, session, presenter),
                new ViewCommentsInteractor(comments, session, presenter));
        return new CommentsView(model, controller, papers, confirmation);
    }

    public static List<PaperDetails> demoPapers() {
        return List.of(
                new PaperDetails("demo:brca1", "Demo paper: BRCA1 research",
                        "Sample paper record for trying comments. This is not a retrieved research paper. "
                                + "Notes saved here belong to this example paper."),
                new PaperDetails("demo:tp53", "Demo paper: TP53 research",
                        "A second sample paper for checking that comments stay attached to the right paper. "
                                + "These example records do not make scientific claims.")
        );
    }
}
