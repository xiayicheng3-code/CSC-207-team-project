package use_case.comments;

import entity.Comment;
import java.time.Instant;
import java.util.List;

/**
 * Data access gateway for querying and mutating paper comments.
 */
public interface CommentDataAccessInterface {
    /**
     * Retrieves all comments associated with the given paper.
     *
     * @param paperId identifier of the paper
     * @return list of comments on the paper
     */
    List<Comment> findByPaper(String paperId);

    /**
     * Retrieves a single comment by its unique identifier.
     *
     * @param id unique comment identifier
     * @return matching comment, or {@code null} if not found
     */
    Comment findById(String id);

    /**
     * Persists a new comment and returns the updated paper thread from the same write.
     *
     * @param comment new comment to add
     * @return updated list of comments for the paper
     */
    List<Comment> add(Comment comment);

    /**
     * Updates the text and edit timestamp of an existing comment and returns the updated thread.
     *
     * @param original existing comment to update
     * @param text validated replacement comment text
     * @param editedAt timestamp of the edit
     * @return updated list of comments for the paper
     */
    List<Comment> update(Comment original, String text, Instant editedAt);

    /**
     * Deletes an existing comment and returns the remaining paper thread.
     *
     * @param original existing comment to delete
     * @return updated list of comments for the paper
     */
    List<Comment> delete(Comment original);
}
