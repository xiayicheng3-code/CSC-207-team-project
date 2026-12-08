package use_case.comments;

import entity.CommentVisibility;

/**
 * Shared request shape for the four comment actions; author is deliberately absent.
 */
public final class CommentInputData {
    private final String paperId;
    private final CommentVisibility visibility;
    private final String commentId;
    private final String text;
    private final String previousText;

    /**
     * Creates comment input data without tracking previous comment text.
     *
     * @param paperId identifier of the paper the comment belongs to
     * @param visibility visibility scope for viewing or creating comments
     * @param commentId identifier of the target comment, if editing or deleting
     * @param text comment text content, if adding or editing
     */
    public CommentInputData(String paperId, CommentVisibility visibility, String commentId, String text) {
        this(paperId, visibility, commentId, text, null);
    }

    /**
     * Creates comment input data including the previous text of a comment being edited.
     *
     * @param paperId identifier of the paper the comment belongs to
     * @param visibility visibility scope for viewing or creating comments
     * @param commentId identifier of the target comment, if editing or deleting
     * @param text comment text content, if adding or editing
     * @param previousText prior text before an edit, or {@code null} if not applicable
     */
    public CommentInputData(String paperId, CommentVisibility visibility, String commentId,
                            String text, String previousText) {
        this.previousText = previousText;
        this.paperId = paperId;
        this.visibility = visibility;
        this.commentId = commentId;
        this.text = text;
    }

    public String getPaperId() {
        return paperId;
    }

    public CommentVisibility getVisibility() {
        return visibility;
    }

    public String getCommentId() {
        return commentId;
    }

    public String getPreviousText() {
        return previousText;
    }

    public String getText() {
        return text;
    }
}
