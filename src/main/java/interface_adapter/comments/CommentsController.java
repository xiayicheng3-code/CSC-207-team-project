package interface_adapter.comments;

import entity.CommentVisibility;
import use_case.comments.CommentInputBoundary;
import use_case.comments.CommentInputData;

/**
 * Creates requests for the four independent comment use cases.
 */
public final class CommentsController {
    private final CommentInputBoundary add;
    private final CommentInputBoundary edit;
    private final CommentInputBoundary delete;
    private final CommentInputBoundary view;

    /**
     * Creates a controller dispatching to the add, edit, delete, and view comment use cases.
     *
     * @param add the interactor for adding comments
     * @param edit the interactor for editing comments
     * @param delete the interactor for deleting comments
     * @param view the interactor for viewing comments
     */
    public CommentsController(CommentInputBoundary add, CommentInputBoundary edit,
                              CommentInputBoundary delete, CommentInputBoundary view) {
        this.add = add;
        this.edit = edit;
        this.delete = delete;
        this.view = view;
    }

    /**
     * Adds a new comment to the given paper with the specified visibility and text.
     *
     * @param paperId the identifier of the paper
     * @param visibility the visibility scope of the comment
     * @param text the comment body text
     */
    public void add(String paperId, CommentVisibility visibility, String text) {
        add.execute(new CommentInputData(paperId, visibility, null, text));
    }

    /**
     * Edits an existing comment on the given paper.
     *
     * @param paperId the identifier of the paper
     * @param visibility the visibility scope of the comment
     * @param id the identifier of the comment to edit
     * @param previousText the previous text of the comment
     * @param text the updated comment text
     */
    public void edit(String paperId, CommentVisibility visibility, String id, String previousText, String text) {
        edit.execute(new CommentInputData(paperId, visibility, id, text, previousText));
    }

    /**
     * Deletes an existing comment from the given paper.
     *
     * @param paperId the identifier of the paper
     * @param visibility the visibility scope of the comment
     * @param id the identifier of the comment to delete
     * @param previousText the existing text of the comment being deleted
     */
    public void delete(String paperId, CommentVisibility visibility, String id, String previousText) {
        delete.execute(new CommentInputData(paperId, visibility, id, null, previousText));
    }

    /**
     * Loads comments for the given paper and visibility scope.
     *
     * @param paperId the identifier of the paper
     * @param visibility the visibility scope to load
     */
    public void view(String paperId, CommentVisibility visibility) {
        view.execute(new CommentInputData(paperId, visibility, null, null));
    }
}
